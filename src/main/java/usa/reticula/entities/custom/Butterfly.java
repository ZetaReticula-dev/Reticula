package usa.reticula.entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.sounds.ReticulaSounds;

/**
 * A butterfly fluttering over grassland and flowers by day, mostly well off the ground with dips down to the flowers. Six wing patterns (see {@code CritterRenderers}), picked at
 * spawn and saved, the way vanilla's tropical fish keeps its pattern in synched data. Spawned around players by
 * {@code ButterflySpawner} on sunlit grass during the day; it despawns like bats do, so the meadow keeps refilling
 * instead of filling up. Its category is {@code MISC} so it doesn't use up the bats' ambient mob cap.
 */
public class Butterfly extends FlyingCritter {
	public static final int VARIANTS = 6;
	private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Butterfly.class, EntityDataSerializers.INT);
	private boolean dipping;

	public Butterfly(final EntityType<? extends Butterfly> type, final Level level) {
		super(type, level);
	}

	@Override
	protected int hopRange() {
		return 7;
	}

	@Override
	protected double flySpeed() {
		return 0.25;
	}

	@Override
	protected int maxHeightAboveGround() {
		return 7;
	}

	/** Without this it can only sink: vanilla's gravity outweighs the lift of anything steering slower than a bat. */
	@Override
	protected double getDefaultGravity() {
		return 0.0;
	}

	/** Long enough for a dip to get all the way down before it wanders off again. */
	@Override
	protected int retargetInterval() {
		return this.dipping ? 120 : 30;
	}

	/**
	 * Aims for a height above the ground instead of the base class's drift around the current one: usually 3 to 7
	 * blocks up, one time in five down among the flowers. Under a roof it falls back to the plain wander.
	 */
	@Override
	protected BlockPos pickTarget(final ServerLevel level) {
		final BlockPos next = super.pickTarget(level);
		final int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, next.getX(), next.getZ());
		if (this.getY() < ground - 2) {
			this.dipping = false;
			return next;
		}
		// No dipping over water: the surface counts as ground to the heightmap.
		final boolean overWater = level.getFluidState(new BlockPos(next.getX(), ground - 1, next.getZ())).is(FluidTags.WATER);
		this.dipping = !overWater && this.random.nextInt(5) == 0;
		final int height = this.dipping ? this.random.nextInt(2) : Mth.nextInt(this.random, 3, this.maxHeightAboveGround());
		return new BlockPos(next.getX(), ground + height, next.getZ());
	}

	/**
	 * Water kills it. Anything within two blocks under it makes it climb, so it crosses ponds instead of dipping into
	 * them; rain is left alone.
	 */
	@Override
	protected void customServerAiStep(final ServerLevel level) {
		super.customServerAiStep(level);
		if (this.isInWater()) {
			this.hurtServer(level, this.damageSources().drown(), 1.0F);
		}
		for (int down = 0; down <= 2; down++) {
			if (level.getFluidState(this.blockPosition().below(down)).is(FluidTags.WATER)) {
				final Vec3 movement = this.getDeltaMovement();
				this.setDeltaMovement(movement.x, Math.max(movement.y, 0.15), movement.z);
				return;
			}
		}
	}

	/** The base critter is mute; this one has its own quiet sounds. */
	@Override
	protected float getSoundVolume() {
		return 0.5F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ReticulaSounds.BUTTERFLY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(final DamageSource source) {
		return ReticulaSounds.BUTTERFLY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ReticulaSounds.BUTTERFLY_DEATH;
	}

	public int getVariant() {
		return this.entityData.get(DATA_VARIANT);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_VARIANT, 0);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason,
			final @Nullable SpawnGroupData groupData) {
		this.entityData.set(DATA_VARIANT, this.random.nextInt(VARIANTS));
		return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Variant", this.getVariant());
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(DATA_VARIANT, Math.floorMod(input.getIntOr("Variant", 0), VARIANTS));
	}

	/** Daytime, open sky, grass underfoot. */
	public static boolean checkButterflySpawnRules(final EntityType<Butterfly> type, final LevelAccessor level, final EntitySpawnReason spawnReason,
			final BlockPos pos, final RandomSource random) {
		return level.getSkyDarken() < 4
				&& pos.getY() >= level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos).getY()
				&& level.getBlockState(pos.below()).is(BlockTags.SUBSTRATE_OVERWORLD)
				&& checkMobSpawnRules(type, level, spawnReason, pos, random);
	}
}
