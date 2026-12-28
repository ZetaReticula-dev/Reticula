package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;

/**
 * A desert oasis: a small irregular pond sunk into the sand, a ring of grass with short grass and sugar cane at the
 * water's edge, and one or two palms (a leaning jungle-log trunk with a drooping cross of jungle leaves). Placed only
 * on a flat, dry sand patch so it never cuts into dunes. Palm leaves are persistent because worldgen writes them without
 * the leaf-distance update a tree feature does, so plain leaves would decay the moment the chunk ticked.
 */
public record OasisFeature() implements Feature {
	public static final OasisFeature INSTANCE = new OasisFeature();
	public static final MapCodec<OasisFeature> CODEC = MapCodec.unit(INSTANCE);
	private static final int RADIUS = 4;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("oasis"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<OasisFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		if (!level.getBlockState(origin.below()).is(Blocks.SAND) || !LandmarkPlacement.flatEnough(level, origin, RADIUS + 1)) {
			return false;
		}
		final BlockPos ground = origin.below();
		// Squashed circle so ponds aren't all perfect discs.
		final float stretchX = 0.8F + random.nextFloat() * 0.4F;
		final float stretchZ = 0.8F + random.nextFloat() * 0.4F;
		for (int dx = -RADIUS - 1; dx <= RADIUS + 1; dx++) {
			for (int dz = -RADIUS - 1; dz <= RADIUS + 1; dz++) {
				final float d = (dx * dx) / (stretchX * stretchX) + (dz * dz) / (stretchZ * stretchZ);
				final BlockPos top = ground.offset(dx, 0, dz);
				if (d <= (RADIUS - 1.5F) * (RADIUS - 1.5F)) {
					LandmarkPlacement.set(level, top, Blocks.WATER.defaultBlockState(), false);
					LandmarkPlacement.set(level, top.below(), d < 2.0F ? Blocks.WATER.defaultBlockState() : Blocks.SAND.defaultBlockState(), false);
					LandmarkPlacement.set(level, top.below(d < 2.0F ? 2 : 1), Blocks.SAND.defaultBlockState(), false);
					LandmarkPlacement.set(level, top.above(), Blocks.AIR.defaultBlockState(), false);
				} else if (d <= RADIUS * RADIUS && random.nextFloat() < 0.85F) {
					LandmarkPlacement.set(level, top, Blocks.GRASS_BLOCK.defaultBlockState(), false);
					LandmarkPlacement.set(level, top.below(), Blocks.DIRT.defaultBlockState(), false);
				}
			}
		}
		// Plants on the grass ring once the water is in, so sugar cane can see it.
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				final BlockPos pos = ground.offset(dx, 1, dz);
				if (!level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) || !level.getBlockState(pos).isAir()) {
					continue;
				}
				final BlockState cane = Blocks.SUGAR_CANE.defaultBlockState();
				if (random.nextFloat() < 0.35F && cane.canSurvive(level, pos)) {
					final int height = 1 + random.nextInt(3);
					for (int y = 0; y < height; y++) {
						LandmarkPlacement.set(level, pos.above(y), cane, false);
					}
				} else if (random.nextFloat() < 0.4F) {
					LandmarkPlacement.set(level, pos, Blocks.SHORT_GRASS.defaultBlockState(), false);
				}
			}
		}
		final int palms = 1 + random.nextInt(2);
		for (int i = 0; i < palms; i++) {
			final Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			this.placePalm(level, random, ground.relative(side, RADIUS).above(), side);
		}
		return true;
	}

	/** Trunk leans one block outward halfway up; the crown is a cross of leaves drooping one block at each tip. */
	private void placePalm(final WorldGenLevel level, final RandomSource random, final BlockPos base, final Direction lean) {
		if (!level.getBlockState(base.below()).is(Blocks.GRASS_BLOCK) && !level.getBlockState(base.below()).is(Blocks.SAND)) {
			return;
		}
		final BlockState log = Blocks.JUNGLE_LOG.defaultBlockState();
		final BlockState leaves = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		final int height = 5 + random.nextInt(3);
		BlockPos pos = base;
		for (int y = 0; y < height; y++) {
			if (y == height / 2) {
				pos = pos.relative(lean);
			}
			LandmarkPlacement.set(level, pos, log, false);
			pos = pos.above();
		}
		final BlockPos crown = pos;
		LandmarkPlacement.set(level, crown, leaves, false);
		for (final Direction dir : Direction.Plane.HORIZONTAL) {
			LandmarkPlacement.set(level, crown.relative(dir), leaves, false);
			LandmarkPlacement.set(level, crown.relative(dir, 2).below(), leaves, false);
			LandmarkPlacement.set(level, crown.relative(dir, 3).below(2), leaves, false);
			LandmarkPlacement.set(level, crown.below().relative(dir).relative(dir.getClockWise()), leaves, false);
		}
	}
}
