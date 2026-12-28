package usa.reticula.worldgen;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * The jellypalm: a trunk that leans further the higher it gets, under a crown of eight drooping arms. The shape is worked
 * out without looking at the world, because {@link SkyLagoonPiece} has to rebuild the same tree once per chunk it spans.
 */
public record JellypalmTreeFeature() implements Feature {
	public static final JellypalmTreeFeature INSTANCE = new JellypalmTreeFeature();
	public static final MapCodec<JellypalmTreeFeature> CODEC = MapCodec.unit(INSTANCE);
	/** Furthest a crown block can be from the root: four of lean plus four of arm. */
	static final int REACH = 8;
	/** Tallest trunk plus the crown's top knot. */
	static final int MAX_HEIGHT = 11;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("jellypalm_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<JellypalmTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final Map<BlockPos, BlockState> shape = shape(random, origin);
		for (final Map.Entry<BlockPos, BlockState> entry : shape.entrySet()) {
			if (entry.getValue().is(ReticulaBlocks.JELLYPALM_LOG) && !isFree(level, entry.getKey())) {
				return false;
			}
		}
		for (final Map.Entry<BlockPos, BlockState> entry : shape.entrySet()) {
			if (isFree(level, entry.getKey())) {
				level.setBlock(entry.getKey(), entry.getValue(), Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE);
			}
		}
		return true;
	}

	private static boolean isFree(final WorldGenLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return !level.isOutsideBuildHeight(pos) && (state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES));
	}

	static Map<BlockPos, BlockState> shape(final RandomSource random, final BlockPos origin) {
		final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
		final BlockState log = ReticulaBlocks.JELLYPALM_LOG.defaultBlockState();
		final Direction lean = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		final int height = 7 + random.nextInt(4);
		final int reach = 2 + random.nextInt(3);
		int shift = 0;
		for (int y = 0; y < height; y++) {
			final double progress = (double) y / (height - 1);
			final int target = (int) Math.round(reach * progress * progress);
			while (shift < target) {
				shift++;
				blocks.put(origin.relative(lean, shift).above(y - 1), log);
			}
			blocks.put(origin.relative(lean, shift).above(y), log);
		}
		final BlockPos crown = origin.relative(lean, shift).above(height - 1);
		frond(blocks, crown.above(), 1);
		for (final Direction arm : Direction.Plane.HORIZONTAL) {
			frond(blocks, crown.relative(arm), 1);
			frond(blocks, crown.relative(arm, 2), 2);
			frond(blocks, crown.relative(arm, 3), 3);
			frond(blocks, crown.relative(arm, 3).below(), 4);
			frond(blocks, crown.relative(arm, 4).below(), 5);
			if (random.nextInt(3) != 0) {
				frond(blocks, crown.relative(arm, 4).below(2), 6);
			}
			final BlockPos corner = crown.relative(arm).relative(arm.getClockWise());
			frond(blocks, corner, 2);
			frond(blocks, corner.relative(arm), 3);
			frond(blocks, corner.relative(arm).relative(arm.getClockWise()), 4);
			frond(blocks, corner.relative(arm).relative(arm.getClockWise()).below(), 5);
		}
		return blocks;
	}

	/** The decay distance is written by hand: worldgen skips the neighbour updates that would normally fill it in. */
	private static void frond(final Map<BlockPos, BlockState> blocks, final BlockPos pos, final int distance) {
		blocks.putIfAbsent(pos, ReticulaBlocks.JELLYPALM_FRONDS.defaultBlockState().setValue(LeavesBlock.DISTANCE, distance));
	}
}
