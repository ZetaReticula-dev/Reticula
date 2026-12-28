package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;

/**
 * The quell of the Quellmire, in three shapes: a tall jelly stem with one or two small bells near its top, a crook that bends
 * over and hangs a glowing bladder like a lantern, and a squat stump of bladders. The crowns stay narrow so that a
 * grove never closes into a roof and the giants stay in sight.
 */
public record QuellTreeFeature() implements Feature {
	public static final QuellTreeFeature INSTANCE = new QuellTreeFeature();
	public static final MapCodec<QuellTreeFeature> CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("quell_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<QuellTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int shape = random.nextInt(10);
		final int height = shape < 5 ? 10 + random.nextInt(7) : shape < 8 ? 7 + random.nextInt(4) : 2 + random.nextInt(2);
		if (!AlienTrees.onGround(level, origin) || !AlienTrees.hasRoom(level, origin, 3) || !AlienTrees.columnFree(level, origin, height + 1)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, origin);
		final BlockState stem = ReticulaBlocks.QUELL_STEM.defaultBlockState();
		final BlockState bladder = ReticulaBlocks.QUELL_BLADDER.defaultBlockState();
		final double heading = random.nextDouble() * Math.PI * 2.0;
		final double cos = Math.cos(heading);
		final double sin = Math.sin(heading);
		if (shape < 5) {
			final TreeBrush.Path path = t -> new double[]{Math.sin(t * 5.0) * 1.3 * cos, t * height, Math.sin(t * 5.0) * 1.3 * sin};
			brush.tube(path, 0.5, 0.5, stem);
			final double[] top = path.at(1.0);
			brush.crown(brush.at(top[0], height + 1.0, top[2]), bladder);
			placeBell(brush, random, top, 3);
			if (random.nextBoolean()) {
				placeBell(brush, random, path.at(0.68), 2);
			}
			final double[] side = path.at(0.4);
			brush.crown(brush.at(side[0] + 1.0, side[1], side[2]), bladder);
		} else if (shape < 8) {
			final double bend = 3.0 + random.nextInt(2);
			brush.tube(t -> new double[]{0.0, t * height, 0.0}, 0.5, 0.5, stem);
			final TreeBrush.Path crook = t -> new double[]{bend * (1.0 - Math.cos(t * Math.PI)) / 2.0 * cos, height + Math.sin(t * Math.PI) * 3.0,
					bend * (1.0 - Math.cos(t * Math.PI)) / 2.0 * sin};
			brush.tube(crook, 0.5, 0.5, stem);
			brush.crownBall(bend * cos, height - 2.0, bend * sin, 1.5, bladder);
			brush.drip(brush.at(bend * cos, height - 4.0, bend * sin), 2 + random.nextInt(3));
		} else {
			brush.tube(t -> new double[]{0.0, t * height, 0.0}, 0.5, 0.5, stem);
			brush.crownBall(0.0, height + 1.0, 0.0, 1.5, bladder);
			brush.crown(brush.at(cos * 1.4, height - 1.0, sin * 1.4), bladder);
			brush.crown(brush.at(-cos * 1.4, 1.0, -sin * 1.4), bladder);
		}
		return true;
	}

	private static void placeBell(final TreeBrush brush, final RandomSource random, final double[] at, final int radius) {
		final BlockState membrane = ReticulaBlocks.QUELL_MEMBRANE.defaultBlockState();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				final double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance > radius + 0.3) {
					continue;
				}
				final int droop = (int) Math.round(Mth.square(distance / radius) * radius * 0.8);
				final BlockPos pos = brush.at(at[0] + dx, at[1] - droop, at[2] + dz);
				brush.crown(pos, membrane);
				if (distance >= radius - 0.5 && random.nextInt(4) == 0) {
					brush.drip(pos.below(), 1 + random.nextInt(4));
				}
			}
		}
	}
}
