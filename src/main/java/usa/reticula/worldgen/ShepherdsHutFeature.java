package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;

/**
 * A meadow shepherd's hut: a 5x5 one-room spruce cabin on a cobblestone footing, slab roof with a one-block overhang,
 * an open doorway and two glass-pane windows. Inside are a bedroll (two white carpets), a barrel of wool, shears and
 * food, and a lantern; hay bales and a short length of fence stand outside the door. The footing fills down to the
 * ground under every wall column (up to {@link LandmarkPlacement#MAX_STEP} blocks), so it sits level on a gentle slope.
 */
public record ShepherdsHutFeature() implements Feature {
	public static final ShepherdsHutFeature INSTANCE = new ShepherdsHutFeature();
	public static final MapCodec<ShepherdsHutFeature> CODEC = MapCodec.unit(INSTANCE);
	public static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("chests/shepherds_hut"));
	private static final int HALF = 2;
	private static final int WALL_HEIGHT = 3;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("shepherds_hut"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<ShepherdsHutFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos chunkOrigin) {
		final BlockPos origin = LandmarkPlacement.findFlat(level, chunkOrigin, HALF + 2);
		if (origin == null) {
			return false;
		}
		final Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		final BlockState planks = Blocks.SPRUCE_PLANKS.defaultBlockState();
		final BlockState corner = Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
		final BlockState roof = Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);

		for (int dx = -HALF; dx <= HALF; dx++) {
			for (int dz = -HALF; dz <= HALF; dz++) {
				final BlockPos column = origin.offset(dx, 0, dz);
				for (int y = 1; y <= LandmarkPlacement.MAX_STEP + 1; y++) {
					final BlockPos fill = column.below(y);
					if (level.getBlockState(fill).isFaceSturdy(level, fill, Direction.UP) && y > 1) {
						break;
					}
					LandmarkPlacement.set(level, fill, y == 1 ? planks : Blocks.COBBLESTONE.defaultBlockState(), false);
				}
				final boolean wallX = Math.abs(dx) == HALF;
				final boolean wallZ = Math.abs(dz) == HALF;
				for (int y = 0; y < WALL_HEIGHT; y++) {
					final BlockPos pos = column.above(y);
					final BlockState state;
					if (wallX && wallZ) {
						state = corner;
					} else if (wallX || wallZ) {
						state = planks;
					} else {
						state = Blocks.AIR.defaultBlockState();
					}
					LandmarkPlacement.set(level, pos, state, false);
				}
			}
		}
		for (int dx = -HALF - 1; dx <= HALF + 1; dx++) {
			for (int dz = -HALF - 1; dz <= HALF + 1; dz++) {
				LandmarkPlacement.set(level, origin.offset(dx, WALL_HEIGHT, dz), roof, false);
			}
		}

		// Doorway in the middle of the front wall, windows in the middle of both side walls.
		final BlockPos door = origin.relative(front, HALF);
		LandmarkPlacement.set(level, door, Blocks.AIR.defaultBlockState(), false);
		LandmarkPlacement.set(level, door.above(), Blocks.AIR.defaultBlockState(), false);
		for (final Direction side : new Direction[]{front.getClockWise(), front.getCounterClockWise()}) {
			LandmarkPlacement.set(level, origin.relative(side, HALF).above(), Blocks.GLASS_PANE.defaultBlockState(), true);
		}

		final Direction left = front.getCounterClockWise();
		final BlockPos back = origin.relative(front.getOpposite(), HALF - 1);
		LandmarkPlacement.set(level, back.relative(left), Blocks.CARPET.white().defaultBlockState(), false);
		LandmarkPlacement.set(level, back.relative(left).relative(front), Blocks.CARPET.white().defaultBlockState(), false);
		final BlockPos barrel = back.relative(left.getOpposite());
		LandmarkPlacement.set(level, barrel, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, front), false);
		LandmarkPlacement.loot(level, random, barrel, LOOT);
		LandmarkPlacement.set(level, back, Blocks.LANTERN.defaultBlockState(), false);

		final BlockPos outside = door.relative(front);
		for (final Direction side : new Direction[]{front.getClockWise(), front.getCounterClockWise()}) {
			final BlockPos hay = LandmarkPlacement.surface(level, outside.relative(side, 2).getX(), outside.relative(side, 2).getZ());
			if (LandmarkPlacement.canStand(level, hay)) {
				LandmarkPlacement.set(level, hay, Blocks.HAY_BLOCK.defaultBlockState(), false);
			}
		}
		for (int i = -1; i <= 1; i++) {
			final BlockPos column = outside.relative(front, 2).relative(front.getClockWise(), i);
			final BlockPos fence = LandmarkPlacement.surface(level, column.getX(), column.getZ());
			if (LandmarkPlacement.canStand(level, fence)) {
				LandmarkPlacement.set(level, fence, Blocks.SPRUCE_FENCE.defaultBlockState(), true);
			}
		}
		return true;
	}
}
