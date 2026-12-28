package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.end.BlinkpodBlock;

/**
 * The vesh of the Vesh Coils, in three shapes: two strands twisting around nothing up to a knot of pods, a strand that arches
 * over and dives back into the ground, and a strand that curls up on itself like a watch spring around one clutch of
 * pods. They open up the ground instead of roofing it, so the giants stay in sight.
 */
public record VeshTreeFeature() implements Feature {
	public static final VeshTreeFeature INSTANCE = new VeshTreeFeature();
	public static final MapCodec<VeshTreeFeature> CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("vesh_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<VeshTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int shape = random.nextInt(10);
		final int height = shape < 4 ? 10 + random.nextInt(6) : 7 + random.nextInt(5);
		if (!AlienTrees.onGround(level, origin) || !AlienTrees.hasRoom(level, origin, 3) || !AlienTrees.columnFree(level, origin, height + 2)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, origin);
		final BlockState stem = ReticulaBlocks.VESH_STEM.defaultBlockState();
		final double heading = random.nextDouble() * Math.PI * 2.0;
		final double cos = Math.cos(heading);
		final double sin = Math.sin(heading);
		if (shape < 4) {
			for (int strand = 0; strand < 2; strand++) {
				final double start = heading + strand * Math.PI;
				final TreeBrush.Path helix = t -> {
					final double reach = 1.7 * Math.min(1.0, (1.0 - t) * 3.0);
					return new double[]{Math.cos(start + t * height * 0.5) * reach, t * height, Math.sin(start + t * height * 0.5) * reach};
				};
				brush.tube(helix, 0.5, 0.5, stem);
				final double[] foot = helix.at(0.0);
				brush.rootDown(brush.at(foot[0], -1.0, foot[2]), 4, stem);
			}
			podBall(brush, random, 0.0, height + 1.0, 0.0, 1.9);
		} else if (shape < 7) {
			final double span = 6.0 + random.nextInt(4);
			final TreeBrush.Path arch = t -> new double[]{cos * span * t, height * Math.sin(t * Math.PI), sin * span * t};
			brush.tube(arch, 0.9, 0.5, stem);
			brush.rootDown(brush.at(cos * span, -1.0, sin * span), 8, stem);
			podBall(brush, random, cos * span * 0.5, height - 1.5, sin * span * 0.5, 1.2);
		} else {
			final TreeBrush.Path spring = t -> {
				final double radius = 3.4 * (1.0 - t * 0.75);
				final double angle = Math.PI - t * Math.PI * 2.6;
				return new double[]{cos * (3.4 + Math.cos(angle) * radius), height + Math.sin(angle) * radius, sin * (3.4 + Math.cos(angle) * radius)};
			};
			brush.tube(t -> new double[]{0.0, t * height, 0.0}, 0.9, 0.5, stem);
			brush.tube(spring, 0.5, 0.5, stem);
			podBall(brush, random, cos * 3.4, height, sin * 3.4, 1.0);
		}
		return true;
	}

	private static void podBall(final TreeBrush brush, final RandomSource random, final double x, final double y, final double z, final double radius) {
		final BlockState pod = ReticulaBlocks.BLINKPOD.defaultBlockState();
		brush.ball(x, y, z, radius, pos -> brush.crown(pos, pod.setValue(BlinkpodBlock.OPEN, random.nextInt(3) == 0)));
	}
}
