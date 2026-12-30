package usa.reticula.entities.custom;

import java.util.EnumSet;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.InteractionResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.entities.ReticulaEntities;
import usa.reticula.items.ReticulaItems;
import usa.reticula.sounds.ReticulaSounds;

/**
 * A beach and mangrove fiddler crab, after the one from the Minecraft Live 2023 mob vote. It minds its own business and
 * now and then waves its big claw at a player or another crab, but pinches back when hurt; the anger handling is vanilla's
 * {@code PolarBear}. The sideways scuttle is only visual: the renderer turns the model by {@link #getSidewaysAmount}
 * while the crab pathfinds normally.
 *
 * <p>It also sneaks up and snatches whatever a player holds, running off with it until hit. Pinching someone in armor
 * breaks its big claw off (the only source of the claw item); the claw grows back. Fed seagrass, two crabs breed and
 * one lays {@code crab_eggs} on a beach, like vanilla's turtles.
 *
 * <p>Gold and gems tempt it most. Seagrass buys it back, and
 * speeds up a regrowing claw. Adults shed {@code crab_shell}s now and then, can be carried in a water bucket, and dance to
 * jukeboxes.
 */
public class Crab extends Animal implements NeutralMob, Bucketable {
	public static final TagKey<Item> SHINIES = TagKey.create(Registries.ITEM, Reticula.id("crab_shinies"));
	private static final EntityDataAccessor<Boolean> DATA_WAVING = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_CLAWLESS = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
	/** One Minecraft day. */
	private static final int CLAW_REGROW_TIME = 24000;
	private static final int STEAL_COOLDOWN = 1200;
	private static final EntityDataAccessor<Boolean> DATA_RAVING = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
	/** Ticks a seagrass takes off a regrowing claw. */
	private static final int CLAW_FEED_BOOST = CLAW_REGROW_TIME / 4;
	private static final UniformInt SHED_INTERVAL = UniformInt.of(24000, 72000);
	private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(10, 20);
	/** Blocks walked between step sounds; vanilla's 1 is too slow for six pattering legs. */
	private static final float STEP_SOUND_DISTANCE = 0.35F;
	/** Ticks from picking a target to the warning rattle, so it follows the hurt sound instead of covering it. */
	private static final int ANGER_SOUND_DELAY = 6;

	private long persistentAngerEndTime;
	private @Nullable EntityReference<LivingEntity> persistentAngerTarget;
	private int angerSoundIn;
	private int clawRegrowIn;
	private int stealCooldown;
	private boolean hasEgg;
	private boolean fromBucket;
	private int shedIn;
	private float sidewaysO;
	private float sideways;
	private float waveO;
	private float wave;

	public Crab(final EntityType<? extends Crab> type, final Level level) {
		super(type, level);
	}

	@Override
	public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
		return 0.0F; // Animal prefers grass, which would walk crabs off the beach.
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes()
				.add(Attributes.MAX_HEALTH, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.ATTACK_DAMAGE, 2.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
		this.goalSelector.addGoal(1, new FleeWithLootGoal());
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.5, true));
		this.goalSelector.addGoal(3, new CrabBreedGoal());
		this.goalSelector.addGoal(3, new LayEggsGoal());
		this.goalSelector.addGoal(4, new RaveGoal());
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, this::isFood, false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new SnatchGoal());
		this.goalSelector.addGoal(6, new WaveGoal());
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
		this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, false));
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_WAVING, false);
		entityData.define(DATA_CLAWLESS, false);
		entityData.define(DATA_RAVING, false);
	}

	public boolean isWaving() {
		return this.entityData.get(DATA_WAVING);
	}

	public boolean isClawless() {
		return this.entityData.get(DATA_CLAWLESS);
	}

	public boolean isRaving() {
		return this.entityData.get(DATA_RAVING);
	}

	/** Sand, gravel or mud: what crabs live and lay on. */
	public static boolean isCrabGround(final BlockState state) {
		return state.is(BlockTags.SAND) || state.is(Blocks.GRAVEL) || state.is(Blocks.MUD);
	}

	/** Seagrass buys stolen things back or hurries a claw along; a water bucket picks the crab up. */
	@Override
	public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		final ItemStack stack = player.getItemInHand(hand);
		if (!this.getMainHandItem().isEmpty()) {
			if (!this.isFood(stack)) {
				return super.mobInteract(player, hand);
			}
			if (this.level() instanceof final ServerLevel level) {
				stack.consume(1, player);
				this.dropLoot(level);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isClawless() && this.isFood(stack)) {
			if (this.level() instanceof final ServerLevel level) {
				stack.consume(1, player);
				this.clawRegrowIn = Math.max(this.clawRegrowIn - CLAW_FEED_BOOST, 0);
				this.entityData.set(DATA_CLAWLESS, this.clawRegrowIn > 0);
				level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 0.5, this.getZ(), 5, 0.3, 0.2, 0.3, 0.0);
			}
			return InteractionResult.SUCCESS;
		}
		return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
	}

	private void dropLoot(final ServerLevel level) {
		this.spawnAtLocation(level, this.getMainHandItem().copy());
		this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		this.stealCooldown = STEAL_COOLDOWN;
	}

	@Override
	public boolean fromBucket() {
		return this.fromBucket;
	}

	@Override
	public void setFromBucket(final boolean fromBucket) {
		this.fromBucket = fromBucket;
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(ReticulaItems.CRAB_BUCKET);
	}

	@Override
	public SoundEvent getPickupSound() {
		return SoundEvents.BUCKET_FILL_FISH;
	}

	@Override
	public void saveToBucketTag(final ItemStack bucket) {
		Bucketable.saveDefaultDataToBucketTag(this, bucket);
		CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
			tag.putInt("Age", this.getAge());
			tag.putInt("ClawRegrowIn", this.clawRegrowIn);
			tag.putBoolean("HasEgg", this.hasEgg);
		});
	}

	@Override
	public void loadFromBucketTag(final CompoundTag tag) {
		Bucketable.loadDefaultDataFromBucketTag(this, tag);
		this.setAge(tag.getIntOr("Age", 0));
		this.clawRegrowIn = tag.getIntOr("ClawRegrowIn", 0);
		this.hasEgg = tag.getBooleanOr("HasEgg", false);
		this.entityData.set(DATA_CLAWLESS, this.clawRegrowIn > 0);
	}

	@Override
	public boolean isFood(final ItemStack stack) {
		return stack.is(Items.SEAGRASS);
	}

	@Override
	public boolean canFallInLove() {
		return super.canFallInLove() && !this.hasEgg;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return ReticulaEntities.CRAB.create(level, EntitySpawnReason.BREEDING);
	}

	/** A pinch against armor snaps the big claw off, and the crab thinks better of the fight. */
	@Override
	public boolean doHurtTarget(final ServerLevel level, final Entity target) {
		final boolean hurt = super.doHurtTarget(level, target);
		if (hurt && !this.isBaby() && !this.isClawless() && target instanceof final Player player && player.getArmorValue() > 0) {
			this.spawnAtLocation(level, new ItemStack(ReticulaItems.CRAB_CLAW));
			this.clawRegrowIn = CLAW_REGROW_TIME;
			this.entityData.set(DATA_CLAWLESS, true);
			this.playSound(SoundEvents.TURTLE_EGG_BREAK, 0.8F, 1.4F);
			this.stopBeingAngry();
			this.setTarget(null);
		}
		return hurt;
	}

	/** Any hit that lands makes it let go of what it stole. */
	@Override
	public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
		final boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && this.isAlive() && !this.getMainHandItem().isEmpty()) {
			this.dropLoot(level);
		}
		return hurt;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof final ServerLevel serverLevel) {
			this.updatePersistentAnger(serverLevel, true);
		} else {
			this.sidewaysO = this.sideways;
			this.waveO = this.wave;
			final boolean scuttling = this.walkAnimation.speed() > 0.1F && !this.isSwinging();
			this.sideways = Mth.approach(this.sideways, scuttling ? 1.0F : 0.0F, 0.2F);
			this.wave = Mth.approach(this.wave, this.isWaving() || this.isRaving() ? 1.0F : 0.0F, 0.15F);
		}
	}

	/** 0 when standing still or pinching (faces where it looks), 1 when walking (side first). */
	public float getSidewaysAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.sidewaysO, this.sideways);
	}

	/** 0 with the big claw at rest, 1 with it raised. */
	public float getWaveAmount(final float partialTicks) {
		return Mth.lerp(partialTicks, this.waveO, this.wave);
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		this.addPersistentAngerSaveData(output);
		output.putInt("ClawRegrowIn", this.clawRegrowIn);
		output.putBoolean("HasEgg", this.hasEgg);
		output.putBoolean("FromBucket", this.fromBucket);
		output.putInt("ShedIn", this.shedIn);
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.readPersistentAngerSaveData(this.level(), input);
		this.clawRegrowIn = input.getIntOr("ClawRegrowIn", 0);
		this.hasEgg = input.getBooleanOr("HasEgg", false);
		this.fromBucket = input.getBooleanOr("FromBucket", false);
		this.shedIn = input.getIntOr("ShedIn", 0);
		this.entityData.set(DATA_CLAWLESS, this.clawRegrowIn > 0);
	}

	@Override
	public void startPersistentAngerTimer() {
		this.setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
	}

	@Override
	public void setPersistentAngerEndTime(final long endTime) {
		this.persistentAngerEndTime = endTime;
	}

	@Override
	public long getPersistentAngerEndTime() {
		return this.persistentAngerEndTime;
	}

	@Override
	public void setPersistentAngerTarget(final @Nullable EntityReference<LivingEntity> target) {
		this.persistentAngerTarget = target;
	}

	@Override
	public @Nullable EntityReference<LivingEntity> getPersistentAngerTarget() {
		return this.persistentAngerTarget;
	}

	/** The delayed first anger sound is vanilla's {@code ZombifiedPiglin}. */
	@Override
	public void setTarget(final @Nullable LivingEntity target) {
		if (this.getTarget() == null && target != null) {
			this.angerSoundIn = ANGER_SOUND_DELAY;
		}
		super.setTarget(target);
	}

	@Override
	protected void customServerAiStep(final ServerLevel level) {
		super.customServerAiStep(level);
		if (this.clawRegrowIn > 0 && --this.clawRegrowIn == 0) {
			this.entityData.set(DATA_CLAWLESS, false);
		}
		if (this.stealCooldown > 0) {
			this.stealCooldown--;
		}
		if (!this.isBaby()) {
			if (this.shedIn <= 0) {
				this.shedIn = SHED_INTERVAL.sample(this.random);
			} else if (--this.shedIn == 0) {
				this.spawnAtLocation(level, new ItemStack(ReticulaItems.CRAB_SHELL));
				this.playSound(SoundEvents.TURTLE_EGG_CRACK, 0.5F, 1.5F);
			}
		}
		if (this.angerSoundIn > 0 && --this.angerSoundIn == 0 && this.getTarget() != null) {
			this.makeSound(ReticulaSounds.CRAB_ANGRY);
		}
	}

	/** Mostly claw ticks, now and then the bubbling real crabs do at the mouth. */
	@Override
	protected SoundEvent getAmbientSound() {
		return this.random.nextInt(4) == 0 ? ReticulaSounds.CRAB_BUBBLE : ReticulaSounds.CRAB_AMBIENT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 160;
	}

	@Override
	protected SoundEvent getHurtSound(final DamageSource source) {
		return ReticulaSounds.CRAB_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ReticulaSounds.CRAB_DEATH;
	}

	@Override
	protected void playAttackSound() {
		this.makeSound(ReticulaSounds.CRAB_PINCH);
	}

	@Override
	protected void playStepSound(final BlockPos pos, final BlockState state) {
		this.playSound(ReticulaSounds.CRAB_SCUTTLE, 0.25F, 0.9F + this.random.nextFloat() * 0.3F);
	}

	@Override
	protected float nextStep() {
		return this.moveDist + STEP_SOUND_DISTANCE;
	}

	/** Sand, gravel or mud underfoot, like the beaches and mangrove flats it lives on. */
	public static boolean checkCrabSpawnRules(final EntityType<Crab> type, final LevelAccessor level, final EntitySpawnReason spawnReason,
			final BlockPos pos, final RandomSource random) {
		final BlockState below = level.getBlockState(pos.below());
		return isCrabGround(below)
				&& level.getRawBrightness(pos, 0) > 8
				&& checkMobSpawnRules(type, level, spawnReason, pos, random);
	}

	/** Stops, faces a nearby player or crab and waves the big claw for a couple of seconds. */
	private class WaveGoal extends Goal {
		private static final double RANGE = 8.0;
		private static final int CHANCE = 200;
		private static final int DURATION = 50;

		private @Nullable LivingEntity friend;
		private int ticksLeft;

		private WaveGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (Crab.this.getTarget() != null || Crab.this.getRandom().nextInt(reducedTickDelay(CHANCE)) != 0) {
				return false;
			}
			this.friend = null;
			double closest = RANGE * RANGE;
			for (final LivingEntity candidate : Crab.this.level().getEntitiesOfClass(LivingEntity.class, Crab.this.getBoundingBox().inflate(RANGE, 3.0, RANGE),
					entity -> entity != Crab.this && (entity instanceof Player || entity instanceof Crab) && EntitySelector.NO_SPECTATORS.test(entity))) {
				final double distance = Crab.this.distanceToSqr(candidate);
				if (distance < closest && Crab.this.getSensing().hasLineOfSight(candidate)) {
					closest = distance;
					this.friend = candidate;
				}
			}
			return this.friend != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticksLeft > 0 && this.friend != null && this.friend.isAlive() && Crab.this.getTarget() == null;
		}

		@Override
		public void start() {
			this.ticksLeft = this.adjustedTickDelay(DURATION);
			Crab.this.getNavigation().stop();
			Crab.this.entityData.set(DATA_WAVING, true);
			Crab.this.makeSound(ReticulaSounds.CRAB_WAVE);
		}

		@Override
		public void tick() {
			this.ticksLeft--;
			if (this.friend != null) {
				Crab.this.getLookControl().setLookAt(this.friend);
			}
		}

		@Override
		public void stop() {
			this.friend = null;
			Crab.this.entityData.set(DATA_WAVING, false);
		}
	}

	/** Sidles up to a player and takes the whole stack out of their main hand. */
	private class SnatchGoal extends Goal {
		private static final double RANGE = 8.0;
		private static final int CHANCE = 100;
		/** Gold and gems are much harder to resist. */
		private static final int SHINY_CHANCE = 20;

		private @Nullable Player victim;
		private int ticksLeft;

		private SnatchGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (Crab.this.stealCooldown > 0 || !this.ableToSteal()) {
				return false;
			}
			if (Crab.this.getRandom().nextInt(reducedTickDelay(SHINY_CHANCE)) == 0) {
				this.victim = this.nearest(entity -> this.worthRobbing(entity) && ((Player) entity).getMainHandItem().is(SHINIES));
				if (this.victim != null && Crab.this.getSensing().hasLineOfSight(this.victim)) {
					return true;
				}
			}
			if (Crab.this.getRandom().nextInt(reducedTickDelay(CHANCE)) != 0) {
				return false;
			}
			this.victim = this.nearest(this::worthRobbing);
			return this.victim != null && Crab.this.getSensing().hasLineOfSight(this.victim);
		}

		private @Nullable Player nearest(final Predicate<Entity> wanted) {
			return Crab.this.level().getNearestPlayer(Crab.this.getX(), Crab.this.getY(), Crab.this.getZ(), RANGE, wanted);
		}

		private boolean ableToSteal() {
			return !Crab.this.isBaby() && !Crab.this.isClawless() && !Crab.this.isInLove() && Crab.this.getTarget() == null
					&& Crab.this.getMainHandItem().isEmpty();
		}

		/** Creative and spectator players are left alone. */
		private boolean worthRobbing(final Entity entity) {
			return entity instanceof final Player player && !player.isSpectator() && !player.getAbilities().instabuild
					&& !player.getMainHandItem().isEmpty() && !Crab.this.isFood(player.getMainHandItem());
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticksLeft > 0 && this.victim != null && this.victim.isAlive() && this.ableToSteal() && this.worthRobbing(this.victim)
					&& Crab.this.distanceToSqr(this.victim) < RANGE * RANGE * 2.0;
		}

		@Override
		public void start() {
			this.ticksLeft = this.adjustedTickDelay(200);
		}

		@Override
		public void tick() {
			this.ticksLeft--;
			if (this.victim == null) {
				return;
			}
			Crab.this.getLookControl().setLookAt(this.victim);
			Crab.this.getNavigation().moveTo(this.victim, 1.4);
			if (Crab.this.distanceToSqr(this.victim) < 2.0) {
				Crab.this.setItemSlot(EquipmentSlot.MAINHAND, this.victim.getMainHandItem().copy());
				Crab.this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
				this.victim.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				Crab.this.makeSound(ReticulaSounds.CRAB_PINCH);
			}
		}

		@Override
		public void stop() {
			this.victim = null;
			this.ticksLeft = 0;
			Crab.this.stealCooldown = Math.max(Crab.this.stealCooldown, 200);
		}
	}

	/** Keeps away from players while it has their things. */
	private class FleeWithLootGoal extends Goal {
		private FleeWithLootGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return !Crab.this.getMainHandItem().isEmpty() && Crab.this.getTarget() == null
					&& Crab.this.level().getNearestPlayer(Crab.this, 8.0) != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.canUse();
		}

		@Override
		public void tick() {
			final Player player = Crab.this.level().getNearestPlayer(Crab.this, 8.0);
			if (player != null && Crab.this.getNavigation().isDone()) {
				final Vec3 away = DefaultRandomPos.getPosAway(Crab.this, 10, 4, player.position());
				if (away != null) {
					Crab.this.getNavigation().moveTo(away.x, away.y, away.z, 1.4);
				}
			}
		}
	}

	/** As vanilla's turtles: no baby on the spot, one parent goes off to lay eggs. */
	private class CrabBreedGoal extends BreedGoal {
		private CrabBreedGoal() {
			super(Crab.this, 1.0);
		}

		@Override
		protected void breed() {
			final ServerPlayer cause = this.animal.getLoveCause() != null ? this.animal.getLoveCause() : this.partner.getLoveCause();
			if (cause != null) {
				cause.awardStat(Stats.ANIMALS_BRED);
				CriteriaTriggers.BRED_ANIMALS.trigger(cause, this.animal, this.partner, null);
			}
			Crab.this.hasEgg = true;
			this.animal.setAge(6000);
			this.partner.setAge(6000);
			this.animal.resetLove();
			this.partner.resetLove();
			if (this.level.getGameRules().get(GameRules.MOB_DROPS)) {
				this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(), this.animal.getZ(),
						this.animal.getRandom().nextInt(7) + 1));
			}
		}
	}

	/** Finds open sand, gravel or mud nearby, digs for a few seconds and leaves one to three eggs. */
	private class LayEggsGoal extends MoveToBlockGoal {
		private static final int DIG_TIME = 60;

		private int digging;

		private LayEggsGoal() {
			super(Crab.this, 1.0, 16);
		}

		@Override
		public boolean canUse() {
			return Crab.this.hasEgg && super.canUse();
		}

		@Override
		public boolean canContinueToUse() {
			return Crab.this.hasEgg && super.canContinueToUse();
		}

		@Override
		public void start() {
			super.start();
			this.digging = 0;
		}

		@Override
		protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
			final BlockState ground = level.getBlockState(pos);
			return isCrabGround(ground) && level.isEmptyBlock(pos.above());
		}

		@Override
		public void tick() {
			super.tick();
			if (!this.isReachedTarget()) {
				this.digging = 0;
				return;
			}
			if (++this.digging % 5 == 0) {
				Crab.this.playSound(ReticulaSounds.CRAB_SCUTTLE, 0.5F, 0.7F);
			}
			if (this.digging > this.adjustedTickDelay(DIG_TIME)) {
				final Level level = Crab.this.level();
				level.playSound(null, this.blockPos, SoundEvents.TURTLE_LAY_EGG, SoundSource.BLOCKS, 0.3F, 1.2F);
				level.setBlockAndUpdate(this.blockPos.above(), ReticulaBlocks.CRAB_EGGS.defaultBlockState()
						.setValue(TurtleEggBlock.EGGS, Crab.this.getRandom().nextInt(3) + 1));
				Crab.this.hasEgg = false;
			}
		}
	}

	/** Stops whatever it is doing to dance while a jukebox plays nearby. */
	private class RaveGoal extends Goal {
		private static final int RANGE = 8;

		private @Nullable BlockPos jukebox;

		private RaveGoal() {
			this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			if (Crab.this.getTarget() != null || !Crab.this.getMainHandItem().isEmpty() || Crab.this.getRandom().nextInt(reducedTickDelay(40)) != 0) {
				return false;
			}
			this.jukebox = null;
			for (final BlockPos pos : BlockPos.betweenClosed(Crab.this.blockPosition().offset(-RANGE, -2, -RANGE),
					Crab.this.blockPosition().offset(RANGE, 2, RANGE))) {
				if (this.playing(pos)) {
					this.jukebox = pos.immutable();
					break;
				}
			}
			return this.jukebox != null;
		}

		private boolean playing(final BlockPos pos) {
			return Crab.this.level().getBlockState(pos).is(Blocks.JUKEBOX)
					&& Crab.this.level().getBlockEntity(pos) instanceof final JukeboxBlockEntity box && box.getSongPlayer().isPlaying();
		}

		@Override
		public boolean canContinueToUse() {
			return this.jukebox != null && Crab.this.getTarget() == null && this.playing(this.jukebox)
					&& this.jukebox.closerToCenterThan(Crab.this.position(), RANGE * 1.5);
		}

		@Override
		public void start() {
			Crab.this.getNavigation().stop();
			Crab.this.entityData.set(DATA_RAVING, true);
		}

		@Override
		public void stop() {
			this.jukebox = null;
			Crab.this.entityData.set(DATA_RAVING, false);
		}
	}
}
