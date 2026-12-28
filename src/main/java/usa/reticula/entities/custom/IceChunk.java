package usa.reticula.entities.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import usa.reticula.entities.ReticulaEntities;

/**
 * The iceologer's spell, after Minecraft Dungeons' ice chunk: it hovers over its target's head for 1.75 seconds,
 * following them, then drops and shatters on the ground, on a wall, or on whatever it lands on. Dungeons' 2 second stun
 * becomes 2 seconds of Slowness IV plus powder snow's freezing overlay. Owner handling and the 6 damage indirect magic hit
 * are copied from vanilla's {@code EvokerFangs}, so allies of the caster are spared the same way.
 */
public class IceChunk extends Entity implements TraceableEntity {
	public static final BlockState BLOCK = Blocks.PACKED_ICE.defaultBlockState();
	private static final int HOVER_TICKS = 35;
	private static final int MAX_LIFE_TICKS = 200;
	private static final double HOVER_GAP = 2.5;
	private static final double FOLLOW_SPEED = 0.25;
	private static final float DAMAGE = 6.0F;
	private static final int STUN_TICKS = 40;
	private int hoverTicks = HOVER_TICKS;
	private @Nullable EntityReference<LivingEntity> owner;
	private @Nullable EntityReference<LivingEntity> target;

	public IceChunk(final EntityType<? extends IceChunk> type, final Level level) {
		super(type, level);
	}

	public IceChunk(final Level level, final LivingEntity owner, final LivingEntity target) {
		this(ReticulaEntities.ICE_CHUNK, level);
		this.owner = EntityReference.of(owner);
		this.target = EntityReference.of(target);
		this.setPos(this.findSpawnPos(target));
	}

	/**
	 * Steps down from the full hover gap until the chunk fits, so a low ceiling puts it just under the ceiling instead of
	 * inside it.
	 */
	private Vec3 findSpawnPos(final LivingEntity target) {
		for (double gap = HOVER_GAP; gap > 0.0; gap -= 0.5) {
			final Vec3 pos = this.hoverPos(target, gap);
			if (this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(pos))) {
				return pos;
			}
		}
		return this.hoverPos(target, 0.0);
	}

	private Vec3 hoverPos(final LivingEntity target, final double gap) {
		return target.position().add(0.0, target.getBbHeight() + gap, 0.0);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
	}

	@Override
	public @Nullable LivingEntity getOwner() {
		return EntityReference.getLivingEntity(this.owner, this.level());
	}

	@Override
	protected double getDefaultGravity() {
		return 0.04;
	}

	@Override
	protected InterpolationHandler createInterpolationHandler() {
		return LinearInterpolationHandler.create(this);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			if (this.random.nextInt(2) == 0) {
				this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.5), this.getY(), this.getRandomZ(0.5), 0.0, -0.05, 0.0);
			}
			return;
		}

		final boolean hovering = this.hoverTicks > 0;
		if (hovering) {
			this.hoverTicks--;
			final LivingEntity currentTarget = EntityReference.getLivingEntity(this.target, this.level());
			if (currentTarget != null && currentTarget.isAlive()) {
				this.setDeltaMovement(this.hoverPos(currentTarget, HOVER_GAP).subtract(this.position()).scale(FOLLOW_SPEED));
			} else {
				this.hoverTicks = 0;
				this.setDeltaMovement(Vec3.ZERO);
			}
		} else {
			this.applyGravity();
		}

		this.move(MoverType.SELF, this.getDeltaMovement());
		if (!hovering) {
			this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
		}

		if (this.horizontalCollision || (!hovering && (this.onGround() || this.landedOnLivingEntity())) || this.tickCount > MAX_LIFE_TICKS) {
			this.shatter((ServerLevel) this.level());
		}
	}

	private boolean landedOnLivingEntity() {
		final LivingEntity currentOwner = this.getOwner();
		return !this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(),
				entity -> entity != currentOwner && entity.isAlive() && !entity.isSpectator()).isEmpty();
	}

	private void shatter(final ServerLevel level) {
		final LivingEntity currentOwner = this.getOwner();
		final DamageSource damageSource = currentOwner == null ? this.damageSources().magic() : this.damageSources().indirectMagic(this, currentOwner);
		for (final LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.0, 0.5, 1.0))) {
			if (!entity.isAlive() || entity.isInvulnerable() || entity == currentOwner || (currentOwner != null && currentOwner.isAlliedTo(entity))) {
				continue;
			}

			if (entity.hurtServer(level, damageSource, DAMAGE)) {
				EnchantmentHelper.doPostAttackEffects(level, entity, damageSource);
				entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, STUN_TICKS, 3), currentOwner);
				if (entity.canFreeze()) {
					entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze() + STUN_TICKS));
				}
			}
		}

		final double spread = this.getBbWidth() * 0.25;
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, BLOCK), this.getX(), this.getY(0.5), this.getZ(), 60, spread, spread, spread, 0.15);
		level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(0.5), this.getZ(), 30, spread, spread, spread, 0.1);
		SoundEvents.GLASS.breakSound().ifPresent(sound -> this.playSound(sound, 2.0F, 0.6F));
		this.discard();
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		this.hoverTicks = input.getIntOr("HoverTicks", HOVER_TICKS);
		this.owner = EntityReference.read(input, "Owner");
		this.target = EntityReference.read(input, "Target");
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		output.putInt("HoverTicks", this.hoverTicks);
		EntityReference.store(this.owner, output, "Owner");
		EntityReference.store(this.target, output, "Target");
	}

	@Override
	public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
		return false;
	}
}
