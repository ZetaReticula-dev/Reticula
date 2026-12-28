package usa.reticula.entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.entities.ReticulaEntities;

/**
 * A primed {@code core_burner}. Structured like vanilla's {@code PrimedTnt}, but it never moves: it arms for
 * {@link #ARMING_TICKS}, then ignites (a fiery explosion and a dazzling flash that staggers and scorches anything looking at
 * it), then vaporises a column {@link #RADIUS} blocks round from the bedrock floor to the build limit, layer by layer
 * outward from its own height, glazing the column's wall with obsidian, magma and basalt. Unbreakable blocks (bedrock,
 * barriers, portal frames) are left standing. The client draws a blue ball and a beam through the full height
 * ({@code CoreBurnerRenderer}) for as long as it burns, then fades both out over {@link #FADE_TICKS}.
 */
public class CoreBurner extends Entity implements TraceableEntity {
	public static final int ARMING_TICKS = 100;
	public static final int FLASH_TICKS = 100;
	public static final int FADE_TICKS = 60;
	public static final int RADIUS = 70;
	/** The blue ball's outer shell, a little wider than the column it digs. */
	public static final float BALL_RADIUS = RADIUS + 6.0F;
	private static final int RIM = 2;
	/** Blocks looked at per tick: ~6 million in the whole column, so a full burn takes about a minute. */
	private static final int BLOCKS_PER_TICK = 6000;
	private static final double FLASH_RANGE = 192.0;
	private static final float IGNITION_POWER = 6.0F;
	/** The shock wave: a sphere racing out from the core at {@link #SHOCK_SPEED} blocks a tick to {@link #SHOCK_RADIUS}. */
	public static final float SHOCK_SPEED = 3.0F;
	public static final float SHOCK_RADIUS = 200.0F;
	/** Inside this the wave kills outright; beyond it, it takes a share of max health falling to nothing at {@link #SHOCK_RADIUS}. */
	public static final float SHOCK_KILL_RADIUS = 100.0F;
	private static final float SHOCK_KILL_DAMAGE = 1.0E6F;
	/** The scorched ring of ground round the column. */
	private static final int SCORCH_WIDTH = 50;
	private static final int SCORCH_COLUMNS_PER_TICK = 500;
	/** Random points tested per tick in the shell the wave front swept; enough to strip trees and smash glass, not flatten. */
	private static final int SHOCK_SAMPLES = 5000;
	private static final int TICKET_RADIUS = (RADIUS + RIM) / 16 + 2;
	/**
	 * Skips neighbour and shape updates: the column is millions of blocks and the inside ends up all air anyway. Drops
	 * are suppressed so containers in the column don't spill their contents.
	 */
	private static final int BURN_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
	private static final int[] OFFSETS_X;
	private static final int[] OFFSETS_Z;
	private static final boolean[] OFFSETS_CORE;
	private static final int[] SCORCH_X;
	private static final int[] SCORCH_Z;
	private static final float[] SCORCH_OUT;
	private static final EntityDataAccessor<Integer> DATA_TIMER = SynchedEntityData.defineId(CoreBurner.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_FADE = SynchedEntityData.defineId(CoreBurner.class, EntityDataSerializers.INT);

	static {
		final int reach = RADIUS + RIM;
		int count = 0;
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				if (Math.sqrt(dx * dx + dz * dz) <= reach + 0.3) {
					count++;
				}
			}
		}
		OFFSETS_X = new int[count];
		OFFSETS_Z = new int[count];
		OFFSETS_CORE = new boolean[count];
		int i = 0;
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				final double d = Math.sqrt(dx * dx + dz * dz);
				if (d <= reach + 0.3) {
					OFFSETS_X[i] = dx;
					OFFSETS_Z[i] = dz;
					OFFSETS_CORE[i] = d <= RADIUS + 0.5;
					i++;
				}
			}
		}
		final int scorchInner = RADIUS + RIM;
		final int scorchOuter = scorchInner + SCORCH_WIDTH;
		final java.util.List<int[]> ring = new java.util.ArrayList<>();
		for (int dx = -scorchOuter; dx <= scorchOuter; dx++) {
			for (int dz = -scorchOuter; dz <= scorchOuter; dz++) {
				final double d = Math.sqrt(dx * dx + dz * dz);
				if (d > scorchInner + 0.3 && d <= scorchOuter + 0.3) {
					ring.add(new int[] {dx, dz});
				}
			}
		}
		// Nearest first, so the scorching visibly spreads outward from the hole.
		ring.sort(java.util.Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
		SCORCH_X = new int[ring.size()];
		SCORCH_Z = new int[ring.size()];
		SCORCH_OUT = new float[ring.size()];
		for (int n = 0; n < ring.size(); n++) {
			final int[] o = ring.get(n);
			SCORCH_X[n] = o[0];
			SCORCH_Z[n] = o[1];
			SCORCH_OUT[n] = Math.clamp(((float) Math.sqrt(o[0] * o[0] + o[1] * o[1]) - scorchInner) / SCORCH_WIDTH, 0.0F, 1.0F);
		}
	}

	private @Nullable EntityReference<LivingEntity> owner;
	/** Index into the layer order (own height, one up, one down, two up, ...), and how far through that layer. */
	private int layer;
	private int offset;
	/** How far through the scorched ring's columns. */
	private int scorched;
	private @Nullable BlockPos lightPos;
	/** Entities the wave front has already hit, so each is hit once. Not saved: a reload mid-wave can hit twice. */
	private final Set<Integer> shockHit = new HashSet<>();

	public CoreBurner(final EntityType<? extends CoreBurner> type, final Level level) {
		super(type, level);
		this.blocksBuilding = true;
		this.setNoGravity(true);
	}

	public CoreBurner(final Level level, final double x, final double y, final double z, final @Nullable LivingEntity owner) {
		this(ReticulaEntities.CORE_BURNER, level);
		this.setPos(x, y, z);
		this.xo = x;
		this.yo = y;
		this.zo = z;
		this.owner = EntityReference.of(owner);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		entityData.define(DATA_TIMER, 0);
		entityData.define(DATA_FADE, 0);
	}

	public int getTimer() {
		return this.entityData.get(DATA_TIMER);
	}

	public void setTimer(final int timer) {
		this.entityData.set(DATA_TIMER, timer);
	}

	/** 0 while burning, then counts up to {@link #FADE_TICKS} once the column is done. */
	public int getFade() {
		return this.entityData.get(DATA_FADE);
	}

	public boolean isBurning() {
		return this.getTimer() >= ARMING_TICKS;
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.NONE;
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved() && !this.isBurning();
	}

	/** The beam spans the whole world height, so it must draw from anywhere the entity is tracked. */
	@Override
	public boolean shouldRenderAtSqrDistance(final double distance) {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		final int timer = this.getTimer() + 1;
		this.setTimer(timer);
		if (this.level() instanceof ServerLevel level) {
			this.serverTick(level, timer);
		} else {
			this.clientTick(timer);
		}
	}

	private void serverTick(final ServerLevel level, final int timer) {
		if (timer < ARMING_TICKS) {
			final int interval = timer > ARMING_TICKS - 30 ? 5 : 20;
			if (timer % interval == 0) {
				level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS,
						2.0F, 0.5F + 1.5F * timer / ARMING_TICKS);
			}
			return;
		}
		if (timer == ARMING_TICKS) {
			this.ignite(level);
		}
		this.shockWave(level, timer - ARMING_TICKS);
		final int fade = this.getFade();
		if (fade > 0) {
			if (fade >= FADE_TICKS) {
				this.discard();
			} else {
				this.entityData.set(DATA_FADE, fade + 1);
			}
			return;
		}
		final int burnTicks = timer - ARMING_TICKS;
		if (burnTicks % 100 == 0) {
			// Keeps the whole column loaded while it burns; portal tickets expire on their own after 300 ticks.
			level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(this.blockPosition()), TICKET_RADIUS);
		}
		if (burnTicks < FLASH_TICKS && burnTicks % 5 == 0) {
			this.flash(level);
		}
		if (burnTicks % 20 == 0) {
			level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 8.0F, 0.5F);
			level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 6.0F, 0.6F);
		}
		if (burnTicks % 10 == 0) {
			this.scorchColumn(level);
		}
		final boolean burning = this.burn(level);
		final boolean scorching = this.scorchGround(level);
		if (!burning && !scorching) {
			this.finish(level);
		}
	}

	/** How far the wave front has got this many ticks after ignition, or a negative number before/after the wave. */
	public static float shockRadius(final float burnTicks) {
		final float radius = burnTicks * SHOCK_SPEED;
		return burnTicks < 0.0F || radius > SHOCK_RADIUS ? -1.0F : radius;
	}

	/**
	 * Advances the wave front one tick: everything it passes is killed outright within {@link #SHOCK_KILL_RADIUS}, and
	 * beyond that loses a share of its max health that falls to nothing at {@link #SHOCK_RADIUS}; all of it is thrown
	 * outward and up,
	 * whether or not it can see the core, and weak blocks in the swept shell are knocked out at random, more of them
	 * and tougher ones close in.
	 */
	private void shockWave(final ServerLevel level, final int burnTicks) {
		final float outer = shockRadius(burnTicks);
		if (outer < 0.0F) {
			return;
		}
		final float inner = Math.max(0.0F, outer - SHOCK_SPEED);
		final Vec3 core = this.position().add(0.0, 0.5, 0.0);
		final DamageSource blast = Explosion.getDefaultDamageSource(level, this);
		for (final Entity entity : level.getEntities(this, this.getBoundingBox().inflate(outer), Entity::isAlive)) {
			if (entity instanceof CoreBurner || this.shockHit.contains(entity.getId())) {
				continue;
			}
			final Vec3 away = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0).subtract(core);
			final double distance = away.length();
			if (distance > outer) {
				continue;
			}
			this.shockHit.add(entity.getId());
			final float falloff = 1.0F - (float) (distance / SHOCK_RADIUS);
			if (entity instanceof LivingEntity living) {
				final float share = 1.0F - (float) ((distance - SHOCK_KILL_RADIUS) / (SHOCK_RADIUS - SHOCK_KILL_RADIUS));
				living.hurtServer(level, blast, distance <= SHOCK_KILL_RADIUS ? SHOCK_KILL_DAMAGE : living.getMaxHealth() * share);
			}
			final Vec3 push = (distance < 0.01 ? new Vec3(0.0, 1.0, 0.0) : away.normalize()).scale(0.6 + 3.4 * falloff);
			entity.push(push.x, Math.max(push.y, 0.0) + 0.3 + 0.6 * falloff, push.z);
			if (entity instanceof Player) {
				level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
						4.0F, 0.4F + 0.3F * falloff);
			}
		}
		if (outer >= SHOCK_RADIUS - SHOCK_SPEED) {
			this.shockHit.clear();
		}
		final RandomSource random = level.getRandom();
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < SHOCK_SAMPLES; i++) {
			final Vec3 dir = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
			final double distance = inner + random.nextDouble() * (outer - inner);
			pos.set(core.x + dir.x * distance, core.y + dir.y * distance, core.z + dir.z * distance);
			if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
				continue;
			}
			final BlockState state = level.getBlockState(pos);
			if (state.isAir() || state.hasBlockEntity() || !state.getFluidState().isEmpty()) {
				continue;
			}
			// Glass, leaves, plants, wool and snow break all the way out; dirt and planks only close in.
			final float strength = 0.9F + 1.4F * (1.0F - (float) (distance / SHOCK_RADIUS));
			final float hardness = state.getDestroySpeed(level, pos);
			if (hardness < 0.0F || hardness > strength) {
				continue;
			}
			if (random.nextInt(24) == 0) {
				level.destroyBlock(pos, false, this);
			} else {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}

	private void ignite(final ServerLevel level) {
		if (level.getGameRules().get(GameRules.TNT_EXPLODES)) {
			level.explode(this, Explosion.getDefaultDamageSource(level, this), null, this.getX(), this.getY(0.0625), this.getZ(),
					IGNITION_POWER, true, Level.ExplosionInteraction.TNT);
		}
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 16.0F, 0.5F);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.BLOCKS, 20.0F, 0.5F);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 16.0F, 0.5F);
		final BlockPos core = this.blockPosition();
		if (level.getBlockState(core).isAir()) {
			level.setBlock(core, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, LightBlock.MAX_LEVEL), Block.UPDATE_ALL);
			this.lightPos = core;
		}
	}

	/**
	 * Anything with its eyes on the ball, within range and with nothing solid in between, is staggered (nausea);
	 * inside or near the column it also catches fire. It never blinds. Looking away, or wearing a carved pumpkin,
	 * saves you.
	 */
	private void flash(final ServerLevel level) {
		final Vec3 core = this.position().add(0.0, 0.5, 0.0);
		final AABB area = this.getBoundingBox().inflate(FLASH_RANGE);
		for (final LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
			final Vec3 eyes = living.getEyePosition();
			final double distance = eyes.distanceTo(core);
			if (distance > FLASH_RANGE || living.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN)) {
				continue;
			}
			final boolean facing = distance < 6.0 || living.getViewVector(1.0F).dot(core.subtract(eyes).normalize()) > 0.3;
			if (!facing) {
				continue;
			}
			// The column is cleared outward from the core, so the first blocks in the way are already gone.
			if (level.clip(new ClipContext(eyes, core, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, living)).getType() != HitResult.Type.MISS) {
				continue;
			}
			living.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 200), this);
			if (distance < RADIUS + 16) {
				living.igniteForSeconds(8.0F);
			}
		}
	}

	/** Everything inside the column burns; dropped items and experience are vaporised. */
	private void scorchColumn(final ServerLevel level) {
		final AABB column = new AABB(this.getX() - RADIUS, level.getMinY(), this.getZ() - RADIUS,
				this.getX() + RADIUS, level.getMaxY() + 1, this.getZ() + RADIUS);
		final DamageSource lava = level.damageSources().lava();
		final double radiusSqr = (double) RADIUS * RADIUS;
		for (final Entity entity : level.getEntities(this, column, Entity::isAlive)) {
			final double dx = entity.getX() - this.getX();
			final double dz = entity.getZ() - this.getZ();
			if (dx * dx + dz * dz > radiusSqr || entity instanceof CoreBurner) {
				continue;
			}
			if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
				entity.discard();
				continue;
			}
			entity.igniteForSeconds(15.0F);
			entity.hurtServer(level, lava, 10.0F);
		}
	}

	/** Works through up to {@link #BLOCKS_PER_TICK} blocks of the column. @return false once the column is finished. */
	private boolean burn(final ServerLevel level) {
		final int startY = this.blockPosition().getY();
		final int minY = level.getMinY();
		final int maxY = level.getMaxY();
		final int lastLayer = 2 * Math.max(startY - minY, maxY - startY) + 1;
		final int cx = this.blockPosition().getX();
		final int cz = this.blockPosition().getZ();
		final RandomSource random = level.getRandom();
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int budget = BLOCKS_PER_TICK;
		while (budget > 0) {
			if (this.layer > lastLayer) {
				return false;
			}
			final int step = (this.layer + 1) / 2;
			final int y = this.layer % 2 == 1 ? startY + step : startY - step;
			if (y < minY || y > maxY) {
				this.layer++;
				this.offset = 0;
				continue;
			}
			while (budget > 0 && this.offset < OFFSETS_X.length) {
				final int i = this.offset++;
				budget--;
				pos.set(cx + OFFSETS_X[i], y, cz + OFFSETS_Z[i]);
				if (pos.equals(this.lightPos)) {
					continue;
				}
				final BlockState state = level.getBlockState(pos);
				if (state.isAir() || state.getDestroySpeed(level, pos) < 0.0F) {
					continue;
				}
				if (OFFSETS_CORE[i]) {
					level.setBlock(pos, Blocks.AIR.defaultBlockState(), BURN_FLAGS);
				} else if (!state.hasBlockEntity()) {
					level.setBlock(pos, glaze(state, random), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				}
			}
			if (this.offset >= OFFSETS_X.length) {
				this.layer++;
				this.offset = 0;
			}
		}
		return true;
	}

	private static BlockState glaze(final BlockState state, final RandomSource random) {
		if (state.is(BlockTags.SAND)) {
			return Blocks.GLASS.defaultBlockState();
		}
		if (!state.getFluidState().isEmpty()) {
			return Blocks.SMOOTH_BASALT.defaultBlockState();
		}
		final float roll = random.nextFloat();
		if (roll < 0.25F) {
			return Blocks.MAGMA_BLOCK.defaultBlockState();
		}
		if (roll < 0.55F) {
			return Blocks.SMOOTH_BASALT.defaultBlockState();
		}
		if (roll < 0.75F) {
			return Blocks.BASALT.defaultBlockState();
		}
		return roll < 0.9F ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.TUFF.defaultBlockState();
	}

	/**
	 * Scorches the ground in a ring {@link #SCORCH_WIDTH} blocks wide round the column, nearest first, up to
	 * {@link #SCORCH_COLUMNS_PER_TICK} columns a tick: the top block (two near the column) turns to magma, basalt,
	 * blackstone or coarse dirt, plants on it burn away and fires start. Every column near the hole is hit; toward the
	 * outer edge fewer are, so it frays out. @return false once the whole ring is done.
	 */
	private boolean scorchGround(final ServerLevel level) {
		final RandomSource random = level.getRandom();
		final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		final int cx = this.blockPosition().getX();
		final int cz = this.blockPosition().getZ();
		int budget = SCORCH_COLUMNS_PER_TICK;
		while (budget-- > 0) {
			if (this.scorched >= SCORCH_X.length) {
				return false;
			}
			final int i = this.scorched++;
			final float out = SCORCH_OUT[i];
			if (random.nextFloat() > 1.0F - 0.8F * out) {
				continue;
			}
			final int x = cx + SCORCH_X[i];
			final int z = cz + SCORCH_Z[i];
			final int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
			if (top <= level.getMinY()) {
				continue;
			}
			pos.set(x, top + 1, z);
			final BlockState above = level.getBlockState(pos);
			if (!above.isAir() && above.canBeReplaced() && above.getFluidState().isEmpty()) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
			final int layers = out < 0.4F ? 2 : 1;
			for (int dy = 0; dy < layers; dy++) {
				pos.set(x, top - dy, z);
				final BlockState state = level.getBlockState(pos);
				if (state.isAir() || state.hasBlockEntity() || !state.getFluidState().isEmpty() || state.getDestroySpeed(level, pos) < 0.0F) {
					break;
				}
				level.setBlock(pos, scorch(state, out, random), Block.UPDATE_ALL);
			}
			pos.set(x, top + 1, z);
			if (random.nextFloat() < 0.25F * (1.0F - out) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, BaseFireBlock.getState(level, pos), Block.UPDATE_ALL);
			}
		}
		return true;
	}

	/** @param out 0 at the column's wall, 1 at the outer edge of the scorched ring. */
	private static BlockState scorch(final BlockState state, final float out, final RandomSource random) {
		if (state.is(BlockTags.SAND)) {
			return Blocks.GLASS.defaultBlockState();
		}
		final float roll = random.nextFloat();
		if (out < 0.35F) {
			if (roll < 0.3F) {
				return Blocks.MAGMA_BLOCK.defaultBlockState();
			}
			return roll < 0.7F ? Blocks.SMOOTH_BASALT.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState();
		}
		if (out < 0.7F) {
			if (roll < 0.1F) {
				return Blocks.MAGMA_BLOCK.defaultBlockState();
			}
			if (roll < 0.45F) {
				return Blocks.BLACKSTONE.defaultBlockState();
			}
			return roll < 0.7F ? Blocks.BASALT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
		}
		return roll < 0.2F ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
	}

	private void finish(final ServerLevel level) {
		if (this.lightPos != null && level.getBlockState(this.lightPos).is(Blocks.LIGHT)) {
			level.setBlock(this.lightPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		this.lightPos = null;
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 16.0F, 0.5F);
		level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 8.0F, 0.5F);
		this.entityData.set(DATA_FADE, 1);
	}

	private void clientTick(final int timer) {
		final Level level = this.level();
		final RandomSource random = this.random;
		if (timer < ARMING_TICKS) {
			final int sparks = 1 + timer * 4 / ARMING_TICKS;
			for (int i = 0; i < sparks; i++) {
				level.addParticle(ParticleTypes.ELECTRIC_SPARK, this.getX() + random.nextGaussian() * 0.3, this.getY() + 1.0,
						this.getZ() + random.nextGaussian() * 0.3, random.nextGaussian() * 0.1, 0.15, random.nextGaussian() * 0.1);
			}
			if (timer > ARMING_TICKS - 30) {
				level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY() + 1.1, this.getZ(), 0.0, 0.05, 0.0);
			}
			return;
		}
		final int burnTicks = timer - ARMING_TICKS;
		this.shockRing(level, burnTicks);
		if (this.getFade() > 0) {
			return;
		}
		final double coreY = this.getY() + 0.5;
		if (burnTicks < FLASH_TICKS && burnTicks % 3 == 0) {
			final ColorParticleOption flash = ColorParticleOption.create(ParticleTypes.FLASH, 0xFF8FD8FF);
			for (int i = 0; i < 8; i++) {
				level.addAlwaysVisibleParticle(flash, true, this.getX() + random.nextGaussian() * 8.0, coreY + random.nextGaussian() * 8.0,
						this.getZ() + random.nextGaussian() * 8.0, 0.0, 0.0, 0.0);
			}
		}
		// Blue flames round the core and sparks flickering over the ball's surface.
		final DustParticleOptions blue = new DustParticleOptions(0x2E9BFF, 3.0F);
		for (int i = 0; i < 10; i++) {
			final Vec3 dir = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize();
			level.addAlwaysVisibleParticle(ParticleTypes.SOUL_FIRE_FLAME, true, this.getX() + dir.x * 4.0, coreY + dir.y * 4.0,
					this.getZ() + dir.z * 4.0, dir.x * 0.4, dir.y * 0.4, dir.z * 0.4);
			final double surface = BALL_RADIUS * (0.9 + random.nextDouble() * 0.15);
			level.addAlwaysVisibleParticle(blue, true, this.getX() + dir.x * surface, coreY + dir.y * surface, this.getZ() + dir.z * surface,
					dir.x * 0.2, dir.y * 0.2, dir.z * 0.2);
		}
		// Sparks crawling up and down the beam.
		for (int i = 0; i < 6; i++) {
			level.addAlwaysVisibleParticle(ParticleTypes.ELECTRIC_SPARK, true, this.getX() + random.nextGaussian() * 0.6,
					coreY + random.nextGaussian() * 48.0, this.getZ() + random.nextGaussian() * 0.6,
					random.nextGaussian() * 0.2, random.nextGaussian() * 0.5, random.nextGaussian() * 0.2);
		}
		if (burnTicks % 10 == 0) {
			level.addAlwaysVisibleParticle(ColorParticleOption.create(ParticleTypes.FLASH, 0xFF3FA9FF), true,
					this.getX(), coreY, this.getZ(), 0.0, 0.0, 0.0);
		}
	}

	/** A ring of dust and smoke kicked up where the wave front meets the ground. */
	private void shockRing(final Level level, final int burnTicks) {
		final float radius = shockRadius(burnTicks);
		if (radius < 0.0F) {
			return;
		}
		final RandomSource random = this.random;
		final float falloff = 1.0F - radius / SHOCK_RADIUS;
		final int count = 40 + (int) (radius * 0.8F);
		for (int i = 0; i < count; i++) {
			final double angle = random.nextDouble() * Math.PI * 2.0;
			final double cos = Math.cos(angle);
			final double sin = Math.sin(angle);
			final double x = this.getX() + cos * radius;
			final double z = this.getZ() + sin * radius;
			final int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
			if (ground <= level.getMinY() + 1) {
				continue;
			}
			final double speed = 0.3 + 0.6 * falloff;
			level.addAlwaysVisibleParticle(random.nextInt(3) == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD, true,
					x, ground + 0.2 + random.nextDouble() * 1.5, z, cos * speed, 0.05 + random.nextDouble() * 0.1, sin * speed);
			if (random.nextInt(20) == 0) {
				level.addAlwaysVisibleParticle(ParticleTypes.EXPLOSION, true, x, ground + 1.0, z, 0.0, 0.0, 0.0);
			}
		}
	}

	public BlockState getBlockState() {
		return ReticulaBlocks.CORE_BURNER.defaultBlockState();
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		output.putInt("timer", this.getTimer());
		output.putInt("fade", this.getFade());
		output.putInt("layer", this.layer);
		output.putInt("offset", this.offset);
		output.putInt("scorched", this.scorched);
		if (this.lightPos != null) {
			output.store("light_pos", BlockPos.CODEC, this.lightPos);
		}
		EntityReference.store(this.owner, output, "owner");
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		this.setTimer(input.getIntOr("timer", 0));
		this.entityData.set(DATA_FADE, input.getIntOr("fade", 0));
		this.layer = input.getIntOr("layer", 0);
		this.offset = Math.clamp(input.getIntOr("offset", 0), 0, OFFSETS_X.length);
		this.scorched = Math.clamp(input.getIntOr("scorched", 0), 0, SCORCH_X.length);
		this.lightPos = input.read("light_pos", BlockPos.CODEC).orElse(null);
		this.owner = EntityReference.read(input, "owner");
	}

	@Override
	public @Nullable LivingEntity getOwner() {
		return EntityReference.getLivingEntity(this.owner, this.level());
	}

	@Override
	public final boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
		return false;
	}
}
