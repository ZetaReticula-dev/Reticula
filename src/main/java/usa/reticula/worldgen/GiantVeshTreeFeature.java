package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import usa.reticula.blocks.custom.end.BlinkpodBlock;

/**
 * The giant vesh, the Vesh Coils' landmark: three thick strands that stand far apart on the ground, wind together,
 * swell into an open cage around a huge glowing heart of pods, close again and then burst apart at the top, each strand
 * splitting into tendrils that curl over and hang a clutch of pods. Thin pale strands wind the other way around the cage.
 * About a hundred blocks tall; you can walk in between the legs and look straight up at the heart.
 */
public record GiantVeshTreeFeature() implements Feature {
	public static final GiantVeshTreeFeature INSTANCE = new GiantVeshTreeFeature();
	public static final MapCodec<GiantVeshTreeFeature> CODEC = MapCodec.unit(INSTANCE);
	private static final int STRANDS = 3;
	private static final double HEART = 0.6;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("giant_vesh_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<GiantVeshTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int height = 72 + random.nextInt(23);
		final BlockPos foot = AlienTrees.giantFoot(level, origin);
		if (foot == null || foot.getY() + height + 24 > level.getMaxY() || !AlienTrees.hasRoom(level, foot, 5)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, foot);
		final BlockState stem = ReticulaBlocks.VESH_STEM.defaultBlockState();
		final BlockState pale = ReticulaBlocks.STRIPPED_VESH_STEM.defaultBlockState();
		final double phase = random.nextDouble() * Math.PI * 2.0;
		for (int strand = 0; strand < STRANDS; strand++) {
			final double start = phase + strand * Math.PI * 2.0 / STRANDS;
			final TreeBrush.Path winding = t -> {
				final double angle = start + t * Math.PI * 2.6;
				final double reach = spread(t);
				return new double[]{Math.cos(angle) * reach, t * height, Math.sin(angle) * reach};
			};
			brush.tube(winding, 1.8, 1.25, stem);
			final double[] foot2 = winding.at(0.0);
			for (final Direction side : Direction.Plane.HORIZONTAL) {
				brush.rootDown(brush.at(foot2[0] + side.getStepX(), 0.0, foot2[2] + side.getStepZ()), 14, stem);
			}
			brush.rootDown(brush.at(foot2[0], -1.0, foot2[2]), 14, stem);
			brush.tube(t -> {
				final double along = 0.36 + t * 0.46;
				final double angle = start + 0.6 - t * Math.PI * 1.7;
				final double reach = spread(along) + 1.0;
				return new double[]{Math.cos(angle) * reach, along * height, Math.sin(angle) * reach};
			}, 0.5, 0.5, pale);
			for (int split = 0; split < 3; split++) {
				final double turn = start + Math.PI * 2.6 + (split - 1) * 0.75;
				final double reach = 14.0 + random.nextInt(5);
				final double rise = 8.0 + random.nextInt(8);
				final TreeBrush.Path curl = t -> {
					final double angle = turn + t * 0.7;
					final double out = spread(1.0) + reach * Math.sin(t * Math.PI * 0.62);
					return new double[]{Math.cos(angle) * out, height + rise * Math.sin(t * Math.PI * 1.25), Math.sin(angle) * out};
				};
				brush.tube(curl, 1.25, 0.6, stem);
				final double[] tip = curl.at(1.0);
				podBall(brush, random, tip[0], tip[1] - 1.5, tip[2], 2.2, 0.6F);
			}
			for (int bud = 0; bud < 3; bud++) {
				final double[] point = winding.at(0.24 + 0.2 * bud + random.nextDouble() * 0.12);
				final double out = 1.0 + 2.6 / Math.max(1.0, Math.hypot(point[0], point[2]));
				podBall(brush, random, point[0] * out, point[1], point[2] * out, 1.6, 0.4F);
			}
		}
		final double heart = height * HEART;
		brush.trunkBall(0.0, heart, 0.0, 2.0, ReticulaBlocks.VESH_WOOD.defaultBlockState());
		podBall(brush, random, 0.0, heart, 0.0, 5.2, 0.85F);
		for (int cord = 0; cord < STRANDS; cord++) {
			final double angle = phase + 1.0 + cord * Math.PI * 2.0 / STRANDS;
			brush.tube(t -> new double[]{Math.cos(angle) * 3.0 * (1.0 - t), heart + 4.0 + t * height * 0.2, Math.sin(angle) * 3.0 * (1.0 - t)}, 0.5, 0.5, pale);
		}
		return true;
	}

	/** How far the strands stand from the middle at each height: wide feet, a waist, the cage, a neck. */
	private static double spread(final double t) {
		final double feet = 13.0 * Math.pow(Math.max(0.0, 1.0 - t / 0.3), 1.8);
		final double cage = 6.8 * Math.exp(-Mth.square((t - HEART) / 0.13));
		return 4.4 + feet + cage;
	}

	private static void podBall(final TreeBrush brush, final RandomSource random, final double x, final double y, final double z, final double radius, final float open) {
		final BlockState pod = ReticulaBlocks.BLINKPOD.defaultBlockState();
		brush.ball(x, y, z, radius, pos -> {
			if (random.nextFloat() < 0.92F) {
				brush.crown(pos, pod.setValue(BlinkpodBlock.OPEN, random.nextFloat() < open));
			}
		});
	}
}
