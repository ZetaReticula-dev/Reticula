package usa.reticula.blocks.custom.termites;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.StumpBlock;
import usa.reticula.gamerules.ReticulaGameRules;

/**
 * The living heart of a termite colony, sitting at ground level under its mound. It ticks once a second: it eats nearby
 * wood and spends what it ate on building its mound or founding a new colony, or swarms when disturbed. No block entity
 * is needed; the food store and the swarm timer are block state.
 */
public class TermiteNestBlock extends Block {
	public static final IntegerProperty FOOD = IntegerProperty.create("food", 0, 3);
	public static final IntegerProperty ANGER = IntegerProperty.create("anger", 0, 5);

	public static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, Reticula.id("termites"));

	private static final int FORAGE_RADIUS = 8;
	private static final int BLOCKS_PER_GROWTH = 3;
	private static final int SPACING = 32;
	private static final int MAX_LOG_RUN = 8;
	private static final int TICK_INTERVAL = 20;
	private static final int BITE_CHANCE = 10;
	private static final int BITES_PER_FOOD = 6;

	public TermiteNestBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FOOD, 0).setValue(ANGER, 0));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FOOD, ANGER);
	}

	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		level.scheduleTick(pos, this, TICK_INTERVAL);
	}

	/** Only repairs, and starts the clock on nests worldgen placed, which never got {@link #onPlace}. */
	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!level.getBlockTicks().hasScheduledTick(pos, this)) {
			level.scheduleTick(pos, this, TICK_INTERVAL);
		}
		if (canBuildAt(level, pos.above()) && random.nextInt(3) == 0) {
			build(level, pos.above());
		}
	}

	/** One bite now and then; a few bites fill one step of the food store, and a full store is spent on building. */
	private static void feed(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!level.hasChunksAt(pos.offset(-FORAGE_RADIUS, 0, -FORAGE_RADIUS), pos.offset(FORAGE_RADIUS, 0, FORAGE_RADIUS))
				|| !forage(level, pos, random) || random.nextInt(BITES_PER_FOOD) != 0) {
			return;
		}
		final int food = state.getValue(FOOD);
		if (food < 3) {
			level.setBlock(pos, state.setValue(FOOD, food + 1), Block.UPDATE_CLIENTS);
		} else {
			level.setBlock(pos, state.setValue(FOOD, 0), Block.UPDATE_CLIENTS);
			grow(level, pos, random);
		}
	}

	private static boolean forage(final ServerLevel level, final BlockPos nest, final RandomSource random) {
		final boolean eatBuilds = level.getGameRules().get(ReticulaGameRules.TERMITES_EAT_BUILDS);
		final List<BlockPos> meals = new ArrayList<>();
		for (final BlockPos pos : BlockPos.betweenClosed(nest.offset(-FORAGE_RADIUS, -2, -FORAGE_RADIUS), nest.offset(FORAGE_RADIUS, 4, FORAGE_RADIUS))) {
			if (isFood(level, pos, level.getBlockState(pos), eatBuilds)) {
				meals.add(pos.immutable());
			}
		}
		if (meals.isEmpty()) {
			return false;
		}
		// Work outwards from the mound, so the damage is easy to see.
		final double closest = meals.stream().mapToDouble(meal -> Math.sqrt(meal.distSqr(nest))).min().orElse(0.0);
		meals.removeIf(meal -> Math.sqrt(meal.distSqr(nest)) > closest + 2.0);
		eat(level, meals.get(random.nextInt(meals.size())));
		return true;
	}

	private static void eat(final ServerLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		level.playSound(null, pos, SoundEvents.SILVERFISH_STEP, SoundSource.BLOCKS, 0.6F, 0.6F);
		if (state.is(BlockTags.LOGS) && state.ignitedByLava() && state.getBlock() instanceof RotatedPillarBlock) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
					12, 0.3, 0.3, 0.3, 0.0);
			level.setBlock(pos, ReticulaBlocks.CHEWED_LOG.defaultBlockState()
					.setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS)), Block.UPDATE_ALL);
		} else {
			level.destroyBlock(pos, false);
		}
	}

	private static boolean isFood(final ServerLevel level, final BlockPos pos, final BlockState state, final boolean eatBuilds) {
		if (state.isAir()) {
			return false;
		}
		if (state.is(ReticulaBlocks.CHEWED_LOG) || state.is(Blocks.DEAD_BUSH) || state.is(ReticulaBlocks.TWIGS)) {
			return true;
		}
		if (eatBuilds && state.is(TermiteTags.BUILD_FOOD) && isOverworldWood(state) && !state.hasBlockEntity()) {
			return true;
		}
		if (state.getBlock() instanceof StumpBlock) {
			return state.getValue(StumpBlock.NATURAL);
		}
		return isFallenLog(level, pos, state);
	}

	/** Overworld wood burns and nether wood doesn't; buttons never burn, so the nether ones are named. */
	private static boolean isOverworldWood(final BlockState state) {
		return state.ignitedByLava() || state.is(BlockTags.WOODEN_BUTTONS) && !state.is(Blocks.CRIMSON_BUTTON) && !state.is(Blocks.WARPED_BUTTON);
	}

	/**
	 * A player's logs and a fallen tree are the same block state, so this goes by shape: a short sideways log run lying
	 * on natural ground with nothing but nature around it. Walls, floors, beams and cabins fail on at least one of
	 * those.
	 */
	private static boolean isFallenLog(final ServerLevel level, final BlockPos pos, final BlockState state) {
		if (!state.is(BlockTags.LOGS) || !state.ignitedByLava() || !(state.getBlock() instanceof RotatedPillarBlock)) {
			return false;
		}
		final Direction.Axis axis = state.getValue(RotatedPillarBlock.AXIS);
		if (axis == Direction.Axis.Y || state.getBlock().getDescriptionId().contains("stripped")) {
			return false;
		}
		final Direction forward = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
		BlockPos start = pos;
		for (int i = 0; i < MAX_LOG_RUN && isRunPart(level.getBlockState(start.relative(forward.getOpposite())), state); i++) {
			start = start.relative(forward.getOpposite());
		}
		int length = 0;
		boolean grounded = false;
		BlockPos part = start;
		while (length <= MAX_LOG_RUN && isRunPart(level.getBlockState(part), state)) {
			final BlockState below = level.getBlockState(part.below());
			if (isSoil(below)) {
				grounded = true;
			} else if (!isWild(below)) {
				return false;
			}
			for (final Direction side : Direction.values()) {
				if (side != Direction.DOWN && side.getAxis() != axis && !isWild(level.getBlockState(part.relative(side)))) {
					return false;
				}
			}
			part = part.relative(forward);
			length++;
		}
		return grounded && length <= MAX_LOG_RUN
				&& isWild(level.getBlockState(start.relative(forward.getOpposite())))
				&& isWild(level.getBlockState(part));
	}

	private static boolean isRunPart(final BlockState state, final BlockState log) {
		return state.is(log.getBlock()) && state.getValue(RotatedPillarBlock.AXIS) == log.getValue(RotatedPillarBlock.AXIS)
				|| state.is(ReticulaBlocks.CHEWED_LOG);
	}

	private static boolean isSoil(final BlockState state) {
		return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.TERRACOTTA);
	}

	private static boolean isWild(final BlockState state) {
		return state.isAir() || state.canBeReplaced() || isSoil(state) || state.is(Blocks.BROWN_MUSHROOM)
				|| state.is(Blocks.RED_MUSHROOM) || state.is(Blocks.MOSS_CARPET) || state.is(Blocks.LEAF_LITTER)
				|| state.is(Blocks.DEAD_BUSH) || state.getBlock() instanceof StumpBlock;
	}

	/** Add the next few blocks of the mound; once nothing more fits, move out. */
	private static void grow(final ServerLevel level, final BlockPos nest, final RandomSource random) {
		int built = 0;
		for (final BlockPos pos : TermiteBlueprint.missing(level, nest)) {
			if (canBuildAt(level, pos)) {
				build(level, pos);
				if (++built == BLOCKS_PER_GROWTH) {
					return;
				}
			}
		}
		if (built == 0) {
			found(level, nest, random);
		}
	}

	private static boolean canBuildAt(final ServerLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.canBeReplaced() && state.getFluidState().isEmpty() && level.getEntitiesOfClass(LivingEntity.class, new AABB(pos)).isEmpty();
	}

	private static void build(final ServerLevel level, final BlockPos pos) {
		level.setBlock(pos, TermiteMoundBlock.on(ReticulaBlocks.TERMITE_MOUND.defaultBlockState().setValue(TermiteMoundBlock.LIVE, true),
				level.getBlockState(pos.below())), Block.UPDATE_ALL);
	}

	private static void found(final ServerLevel level, final BlockPos nest, final RandomSource random) {
		for (int attempt = 0; attempt < 8; attempt++) {
			final int distance = SPACING + 1 + random.nextInt(24);
			final float angle = random.nextFloat() * (float) (Math.PI * 2.0);
			final BlockPos column = nest.offset(Math.round((float) Math.cos(angle) * distance), 0, Math.round((float) Math.sin(angle) * distance));
			if (!level.hasChunksAt(column.offset(-SPACING, 0, -SPACING), column.offset(SPACING, 0, SPACING))) {
				continue;
			}
			final BlockPos above = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
			final BlockState ground = level.getBlockState(above.below());
			if (!(ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT) || ground.is(Blocks.COARSE_DIRT))
					|| !canBuildAt(level, above) || hasNestWithin(level, above.below(), SPACING)) {
				continue;
			}
			level.setBlock(above.below(), ReticulaBlocks.TERMITE_NEST.defaultBlockState(), Block.UPDATE_ALL);
			build(level, above);
			return;
		}
	}

	private static boolean hasNestWithin(final ServerLevel level, final BlockPos center, final int radius) {
		for (final BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -6, -radius), center.offset(radius, 6, radius))) {
			if (level.getBlockState(pos).is(ReticulaBlocks.TERMITE_NEST)) {
				return true;
			}
		}
		return false;
	}

	/** Sets off the colony that built the mound block at {@code pos}, if it is still alive. */
	static void disturbNear(final ServerLevel level, final BlockPos pos) {
		for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-TermiteBlueprint.RADIUS, -TermiteBlueprint.HEIGHT, -TermiteBlueprint.RADIUS),
				pos.offset(TermiteBlueprint.RADIUS, 2, TermiteBlueprint.RADIUS))) {
			final BlockState state = level.getBlockState(near);
			if (state.is(ReticulaBlocks.TERMITE_NEST)) {
				level.setBlock(near, state.setValue(ANGER, 5), Block.UPDATE_CLIENTS);
				return;
			}
		}
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		final int anger = state.getValue(ANGER);
		level.scheduleTick(pos, this, TICK_INTERVAL);
		if (anger == 0) {
			if (random.nextInt(BITE_CHANCE) == 0) {
				feed(state, level, pos, random);
			}
			return;
		}
		final BlockState mound = ReticulaBlocks.TERMITE_MOUND.defaultBlockState();
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, mound), pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5,
				120, 2.0, 1.6, 2.0, 0.0);
		level.playSound(null, pos, SoundEvents.SILVERFISH_AMBIENT, SoundSource.BLOCKS, 0.7F, 1.5F);
		final DamageSource source = level.damageSources().source(DAMAGE);
		for (final LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(4.0, 1.0, 4.0).expandTowards(0.0, TermiteBlueprint.HEIGHT, 0.0))) {
			entity.hurtServer(level, source, 1.0F);
		}
		level.setBlock(pos, state.setValue(ANGER, anger - 1), Block.UPDATE_CLIENTS);
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (level instanceof ServerLevel serverLevel && !player.isCreative()) {
			player.hurtServer(serverLevel, serverLevel.damageSources().source(DAMAGE), 2.0F);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	/** With the nest gone nothing lives in the mound any more, so it stops crawling and can be broken safely. */
	@Override
	protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-TermiteBlueprint.RADIUS, -2, -TermiteBlueprint.RADIUS),
				pos.offset(TermiteBlueprint.RADIUS, TermiteBlueprint.HEIGHT, TermiteBlueprint.RADIUS))) {
			final BlockState mound = level.getBlockState(near);
			if (mound.is(ReticulaBlocks.TERMITE_MOUND) && mound.getValue(TermiteMoundBlock.LIVE)) {
				level.setBlock(near, mound.setValue(TermiteMoundBlock.LIVE, false), Block.UPDATE_CLIENTS);
			}
		}
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		TermiteMoundBlock.crawl(state, level, pos, random);
	}
}
