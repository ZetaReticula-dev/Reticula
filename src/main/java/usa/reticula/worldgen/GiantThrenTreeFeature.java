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

/**
 * The giant thren, the Halo Expanse's landmark: a fluted chitin spire about 100 blocks tall that is broken into
 * pieces which never fell down. Only the lowest piece touches the ground; the others hang above it, tip over tip, with a
 * lit halo around each gap. Near the top three huge rings circle one point at three different tilts, the widest 42 blocks
 * across, around a floating core. Splinters of the same chitin hang in a rising spiral around it all.
 */
public record GiantThrenTreeFeature() implements Feature {
	public static final GiantThrenTreeFeature INSTANCE = new GiantThrenTreeFeature();
	public static final MapCodec<GiantThrenTreeFeature> CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("giant_thren_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<GiantThrenTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int height = 84 + random.nextInt(23);
		final BlockPos foot = AlienTrees.giantFoot(level, origin);
		if (foot == null || foot.getY() + height + 26 > level.getMaxY() || !AlienTrees.hasRoom(level, foot, 5)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, foot);
		final BlockState stalk = ReticulaBlocks.THREN_STALK.defaultBlockState();
		final BlockState wood = ReticulaBlocks.THREN_WOOD.defaultBlockState();
		final BlockState lattice = ReticulaBlocks.THREN_LATTICE.defaultBlockState();
		final double heading = random.nextDouble() * Math.PI * 2.0;
		final int pieces = 4;
		final double[] starts = {-3.0, 0.36, 0.56, 0.72};
		final double[] ends = {0.31, 0.50, 0.66, 0.80};
		final double[] widths = {4.6, 3.6, 2.9, 2.2};
		for (int piece = 0; piece < pieces; piece++) {
			final int from = piece == 0 ? -3 : (int) (height * starts[piece]);
			final int to = (int) (height * ends[piece]);
			placePiece(brush, from, to, widths[piece], heading, piece == 0, stalk);
			if (piece < pieces - 1) {
				final double gap = (to + height * starts[piece + 1]) / 2.0;
				brush.ring(0.0, gap, 0.0, 8.5 + piece * 1.5, 0.12 + random.nextDouble() * 0.2, random.nextDouble() * Math.PI * 2.0, 0.9, lattice);
				brush.crown(brush.at(0.0, gap, 0.0), lattice);
			}
		}
		final int blades = 5;
		for (int blade = 0; blade < blades; blade++) {
			final double angle = heading + blade * Math.PI * 2.0 / blades;
			final double reach = 11.0 + random.nextInt(4);
			final double rise = height * 0.2 + random.nextInt(6);
			final TreeBrush.Path curve = t -> new double[]{Math.cos(angle) * (2.0 + reach * t), rise * Mth.square(1.0 - t) + 1.0,
					Math.sin(angle) * (2.0 + reach * t)};
			brush.tube(curve, 1.5, 0.9, wood);
			final double[] end = curve.at(1.0);
			brush.rootDown(brush.at(end[0], end[1], end[2]), 12, wood);
		}
		final double core = height + 1.0;
		brush.ring(0.0, core, 0.0, 21.0, 1.05 + random.nextDouble() * 0.25, heading, 1.35, lattice);
		brush.ring(0.0, core, 0.0, 16.0, -0.75, heading + 1.2, 1.1, lattice);
		brush.ring(0.0, core, 0.0, 11.0, 0.35, heading + 2.6, 0.9, lattice);
		placePiece(brush, (int) core - 6, (int) core + 6, 2.6, heading, false, ReticulaBlocks.STRIPPED_THREN_STALK.defaultBlockState());
		final int splinters = 13;
		for (int i = 0; i < splinters; i++) {
			final double angle = heading + i * 1.15;
			final double out = 9.0 + random.nextInt(8);
			final int middle = 16 + (int) (height * 0.62 * i / splinters);
			final int half = 2 + random.nextInt(3);
			final BlockPos center = brush.at(Math.cos(angle) * out, middle, Math.sin(angle) * out);
			for (int dy = -half; dy <= half; dy++) {
				brush.crown(center.above(dy), wood);
				if (Math.abs(dy) < half - 1) {
					brush.crown(center.above(dy).relative(Direction.from2DDataValue(i)), wood);
				}
			}
			brush.crown(center.above(half + 2), ReticulaBlocks.WISP_BULB.defaultBlockState());
		}
		return true;
	}

	/** One length of the spire: four flutes that twist as they rise, drawn to a point at each free end. */
	private static void placePiece(final TreeBrush brush, final int from, final int to, final double width, final double heading, final boolean rooted, final BlockState stalk) {
		for (int y = from; y <= to; y++) {
			final double along = (double) (y - from) / Math.max(1, to - from);
			final double taper = rooted ? Math.pow(1.0 - along, 0.55) : Math.pow(Math.sin(along * Math.PI), 0.7);
			final double radius = Math.max(0.5, width * taper);
			final int reach = Mth.ceil(radius);
			for (int dx = -reach; dx <= reach; dx++) {
				for (int dz = -reach; dz <= reach; dz++) {
					final double flute = 0.72 + 0.28 * Math.cos(4.0 * (Math.atan2(dz, dx) - heading - y * 0.05));
					if (dx == 0 && dz == 0 || Math.sqrt(dx * dx + dz * dz) <= radius * flute) {
						brush.trunk(brush.at(dx, y, dz), stalk);
					}
				}
			}
		}
	}
}
