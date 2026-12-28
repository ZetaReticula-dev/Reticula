package usa.reticula.entities.custom;

import java.util.function.BiFunction;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.IceBall;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Vanilla's {@link SnowGolem} (goals, snow trail, melting, sounds) with 8 health, ice balls instead of snowballs and
 * no pumpkin - always pumpkinless, so there's nothing to shear and the head layer never renders - plus iron golem
 * style repair, either by hand or by another snowman throwing an ice ball at it (see {@link SnowmanHealGoal}). Every
 * snowman has one of {@link #VARIANT_COUNT} faces (0 is the default face), equally likely.
 */
public class Snowman extends SnowGolem {
	public static final int VARIANT_COUNT = 18;
	private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Snowman.class, EntityDataSerializers.INT);

	private static final float ICE_BALL_HEAL_FRACTION = 0.25F;
	private static final float SNOWBALL_HEAL_FRACTION = 0.10F;

	public Snowman(final EntityType<? extends Snowman> type, final Level level) {
		super(type, level);
		this.setPumpkin(false);
		if (!level.isClientSide()) {
			this.setVariant(this.random.nextInt(VARIANT_COUNT));
		}
	}

	public static AttributeSupplier.Builder createAttributes() {
		return SnowGolem.createAttributes().add(Attributes.MAX_HEALTH, 8.0);
	}

	/**
	 * Same attack speed, interval and range as vanilla's {@code RangedAttackGoal} for the snow golem, at a higher
	 * priority so healing a badly hurt ally interrupts the attack.
	 */
	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(0, new SnowmanHealGoal(this, 1.25, 20, 10.0F));
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_VARIANT, 0);
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Variant", this.getVariant());
	}

	/**
	 * Vanilla defaults a missing "Pumpkin" tag to true, so it's cleared again after loading. A missing "Variant" keeps
	 * the constructor's roll, since {@code /summon} creates the snowman by loading a tag that only has its id.
	 */
	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setPumpkin(false);
		input.getInt("Variant").ifPresent(this::setVariant);
	}

	/**
	 * Ice balls from anyone - players, dispensers, other snowmen - still collide and shatter on a snowman, the way a
	 * snowball breaks on a player, but deal no damage or knockback. Checked here rather than in the projectile so it
	 * covers vanilla's own {@link IceBall}, not just the ones snowmen throw.
	 */
	@Override
	public boolean isInvulnerableTo(final ServerLevel level, final DamageSource source) {
		return source.getDirectEntity() instanceof IceBall || super.isInvulnerableTo(level, source);
	}

	public int getVariant() {
		return this.entityData.get(DATA_VARIANT);
	}

	/**
	 * Rolled in the constructor rather than {@code finalizeSpawn}, since snowmen built from a snowman head are created
	 * with {@code EntityType.create} and never get {@code finalizeSpawn}. Loading overwrites it with the saved value.
	 */
	private void setVariant(final int variant) {
		this.entityData.set(DATA_VARIANT, variant >= 0 && variant < VARIANT_COUNT ? variant : 0);
	}

	/**
	 * Copied from {@code IronGolem.mobInteract}, passing at full health so the item isn't wasted. Anything else falls
	 * through to vanilla, which only handles shears and never fires without a pumpkin.
	 */
	@Override
	protected InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		final ItemStack itemStack = player.getItemInHand(hand);
		if (!this.canBeRepairedWith(itemStack)) {
			return super.mobInteract(player, hand);
		}

		if (!this.repair(itemStack)) {
			return InteractionResult.PASS;
		}

		itemStack.consume(1, player);
		return InteractionResult.SUCCESS;
	}

	public boolean canBeRepairedWith(final ItemStack itemStack) {
		return itemStack.is(Items.ICE_BALL) || itemStack.is(Items.SNOWBALL);
	}

	/**
	 * Ice balls heal a quarter of max health - the iron golem's 25 of 100 per ingot - and snowballs a tenth, with
	 * {@code IronGolem}'s repair pitch. Returns false (and plays nothing) when already at full health.
	 */
	public boolean repair(final ItemStack itemStack) {
		final boolean iceBall = itemStack.is(Items.ICE_BALL);
		final float healthBefore = this.getHealth();
		this.healNaturally(this.getMaxHealth() * (iceBall ? ICE_BALL_HEAL_FRACTION : SNOWBALL_HEAL_FRACTION));
		if (this.getHealth() == healthBefore) {
			return false;
		}

		final float pitch = 1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F;
		this.playSound(iceBall ? this.getIceRepairSound() : SoundEvents.SNOW.placeSound().orElseThrow().value(), 1.0F, pitch);
		return true;
	}

	/**
	 * Vanilla ice uses the glass sound set.
	 */
	protected SoundEvent getIceRepairSound() {
		return SoundEvents.GLASS.placeSound().orElseThrow().value();
	}

	public boolean canHeal(final Snowman ally) {
		return ally != this;
	}

	@Override
	public void performRangedAttack(final LivingEntity target, final float power) {
		this.throwAt(target, this::createAttackBall);
	}

	public void performHealingThrow(final Snowman ally) {
		this.throwAt(ally, (level, itemStack) -> new SnowmanIceBall(level, this, itemStack, true));
	}

	/**
	 * Copied from {@link SnowGolem#performRangedAttack} - same aim, velocity and inaccuracy - with an ice ball in
	 * place of the snowball, plus the ice ball item's own throw sound alongside the golem's shoot sound.
	 */
	private void throwAt(final LivingEntity target, final BiFunction<ServerLevel, ItemStack, Projectile> projectileFactory) {
		final double xd = target.getX() - this.getX();
		final double yd = target.getEyeY() - 1.1F;
		final double zd = target.getZ() - this.getZ();
		final double yo = Math.sqrt(xd * xd + zd * zd) * 0.2F;
		if (this.level() instanceof final ServerLevel serverLevel) {
			final ItemStack itemStack = new ItemStack(Items.ICE_BALL);
			Projectile.spawnProjectile(
					projectileFactory.apply(serverLevel, itemStack),
					serverLevel,
					itemStack,
					projectile -> projectile.shoot(xd, yd + yo - projectile.getY(), zd, 1.6F, this.rangedAttackUncertainty(serverLevel)));
		}

		final float pitch = 0.4F / (this.getRandom().nextFloat() * 0.4F + 0.8F);
		this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, pitch);
		this.playSound(SoundEvents.ICE_BALL_THROW, 0.5F, pitch);
	}

	protected Projectile createAttackBall(final ServerLevel level, final ItemStack itemStack) {
		return new SnowmanIceBall(level, this, itemStack, false);
	}

	/**
	 * A vanilla {@link IceBall} that passes through vanilla snow golems - they're on the same side but not immune to ice
	 * balls - and breaks harmlessly on snowmen (see {@link #isInvulnerableTo}), or, when thrown to heal, heals the
	 * snowman it hits instead. It keeps vanilla's
	 * {@code ICE_BALL} entity type, so the client renders it as a normal ice ball - the overrides only matter on the
	 * server. One still in flight when the chunk saves reloads as a plain ice ball. Not final so the blue ice
	 * snowman's harder-hitting ice ball keeps all of this.
	 */
	protected static class SnowmanIceBall extends IceBall {
		private final boolean healing;

		protected SnowmanIceBall(final Level level, final LivingEntity mob, final ItemStack itemStack, final boolean healing) {
			super(level, mob, itemStack);
			this.healing = healing;
		}

		@Override
		protected boolean canHitEntity(final Entity entity) {
			return super.canHitEntity(entity) && (entity instanceof Snowman || !(entity instanceof SnowGolem));
		}

		@Override
		protected void onHitEntity(final EntityHitResult hitResult) {
			if (this.healing && hitResult.getEntity() instanceof final Snowman ally && ally.canBeRepairedWith(this.getItem())) {
				if (!this.level().isClientSide()) {
					ally.repair(this.getItem());
				}
				return;
			}
			super.onHitEntity(hitResult);
		}
	}
}
