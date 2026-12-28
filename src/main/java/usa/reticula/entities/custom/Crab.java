package usa.reticula.entities.custom;

import java.util.EnumSet;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.sounds.ReticulaSounds;

/**
 * A beach and mangrove fiddler crab, after the one from the Minecraft Live 2023 mob vote. It minds its own business and
 * now and then waves its big claw at a player or another crab, but pinches back when hurt; the anger handling is vanilla's
 * {@code PolarBear}. It isn't an {@code Animal}, so no food or babies. The sideways scuttle is only visual: the
 * renderer turns the model by {@link #getSidewaysAmount} while the crab pathfinds normally.
 */
public class Crab extends PathfinderMob implements NeutralMob {
	private static final EntityDataAccessor<Boolean> DATA_WAVING = SynchedEntityData.defineId(Crab.class, EntityDataSerializers.BOOLEAN);
	private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(10, 20);
	/** Blocks walked between step sounds; vanilla's 1 is too slow for six pattering legs. */
	private static final float STEP_SOUND_DISTANCE = 0.35F;
	/** Ticks from picking a target to the warning rattle, so it follows the hurt sound instead of covering it. */
	private static final int ANGER_SOUND_DELAY = 6;

	private long persistentAngerEndTime;
	private @Nullable EntityReference<LivingEntity> persistentAngerTarget;
	private int angerSoundIn;
	private float sidewaysO;
	private float sideways;
	private float waveO;
	private float wave;

	public Crab(final EntityType<? extends Crab> type, final Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.2)
				.add(Attributes.ATTACK_DAMAGE, 2.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6, DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.5, true));
		this.goalSelector.addGoal(4, new WaveGoal());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
		this.targetSelector.addGoal(3, new ResetUniversalAngerTargetGoal<>(this, false));
	}

	/** Copied from vanilla's Animal: crabs mostly spawn with new terrain, so despawning would leave beaches empty. */
	@Override
	public boolean removeWhenFarAway(final double distSqr) {
		return false;
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_WAVING, false);
	}

	public boolean isWaving() {
		return this.entityData.get(DATA_WAVING);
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
			this.wave = Mth.approach(this.wave, this.isWaving() ? 1.0F : 0.0F, 0.15F);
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
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.readPersistentAngerSaveData(this.level(), input);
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
		return (below.is(BlockTags.SAND) || below.is(Blocks.GRAVEL) || below.is(Blocks.MUD))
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
}
