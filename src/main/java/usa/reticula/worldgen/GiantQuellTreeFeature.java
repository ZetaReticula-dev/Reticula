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
 * The giant quell, the Quellmire's landmark: a jelly trunk about 90 blocks tall, standing on arched roots you can walk
 * under, that holds up a see-through bowl 40 blocks wide full of glowing void brine. From below the pool shines through
 * the bowl's skin and its dark ribs. Veins of light wind up the trunk, side arms carry small bells, and long drips rain from
 * the rim.
 *
 * <p>The pool can't leak: every brine block that would touch open air beside or under it gets membrane there instead.
 */
public record GiantQuellTreeFeature() implements Feature {
	public static final GiantQuellTreeFeature INSTANCE = new GiantQuellTreeFeature();
	public static final MapCodec<GiantQuellTreeFeature> CODEC = MapCodec.unit(INSTANCE);
	private static final int BOWL_RADIUS = 19;
	private static final int BOWL_DEPTH = 9;
	private static final int POOL_DEPTH = 5;

	static {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Reticula.id("giant_quell_tree"), CODEC);
	}

	/** Loads the class so the feature type is registered before datapacks read the configured features. */
	public static void bootstrap() {
	}

	@Override
	public MapCodec<GiantQuellTreeFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos origin) {
		final int height = 72 + random.nextInt(27);
		final BlockPos foot = AlienTrees.giantFoot(level, origin);
		if (foot == null || foot.getY() + height + 20 > level.getMaxY() || !AlienTrees.hasRoom(level, foot, 5)) {
			return false;
		}
		final TreeBrush brush = new TreeBrush(level, foot);
		final BlockState stem = ReticulaBlocks.QUELL_STEM.defaultBlockState();
		final BlockState bladder = ReticulaBlocks.QUELL_BLADDER.defaultBlockState();
		final double sway = 2.0 + random.nextDouble() * 2.0;
		final double heading = random.nextDouble() * Math.PI * 2.0;
		final TreeBrush.Path trunk = t -> new double[]{
				Math.sin(t * Math.PI * 2.0) * Math.sin(t * Math.PI) * sway * Math.cos(heading), t * height,
				Math.sin(t * Math.PI * 2.0) * Math.sin(t * Math.PI) * sway * Math.sin(heading)};
		for (int y = 6; y < height - 2; y++) {
			final double[] center = trunk.at((double) y / height);
			final double radius = trunkRadius(y, height) + 0.35;
			for (int vein = 0; vein < 2; vein++) {
				if ((y + vein * 4) % 9 < 6) {
					final double angle = heading + vein * Math.PI + y * 0.13;
					brush.crown(brush.at(center[0] + Math.cos(angle) * radius, y, center[2] + Math.sin(angle) * radius), bladder);
				}
			}
		}
		for (int y = -3; y <= height; y++) {
			final double[] center = trunk.at(Math.max(0, y) / (double) height);
			disk(brush, center[0], y, center[2], trunkRadius(y, height), stem);
		}
		final int roots = 6 + random.nextInt(2);
		for (int root = 0; root < roots; root++) {
			final double angle = heading + (root + random.nextDouble() * 0.5) * Math.PI * 2.0 / roots;
			final double reach = 11.0 + random.nextInt(6);
			final double rise = 9.0 + random.nextInt(6);
			final TreeBrush.Path arch = t -> new double[]{Math.cos(angle) * (1.5 + t * reach),
					rise * (1.0 - t * t * t) + Math.sin(t * Math.PI) * 3.0, Math.sin(angle) * (1.5 + t * reach)};
			brush.tube(arch, 1.9, 1.05, stem);
			final double[] end = arch.at(1.0);
			brush.rootDown(brush.at(end[0], end[1] - 1.0, end[2]), 14, stem);
		}
		final int arms = 4 + random.nextInt(2);
		for (int arm = 0; arm < arms; arm++) {
			final double base = height * (0.34 + 0.4 * arm / (arms - 1));
			final double angle = heading + arm * 2.4 + random.nextDouble() * 0.6;
			final double reach = 9.0 + random.nextInt(4);
			final double[] from = trunk.at(base / height);
			final TreeBrush.Path curve = t -> new double[]{from[0] + Math.cos(angle) * reach * Math.sin(t * Math.PI / 2.0), base + 7.0 * t * t,
					from[2] + Math.sin(angle) * reach * Math.sin(t * Math.PI / 2.0)};
			brush.tube(curve, 1.3, 0.7, stem);
			final double[] tip = curve.at(1.0);
			placeBell(brush, random, tip[0], tip[1] + 1.0, tip[2], 4 + random.nextInt(2));
			brush.crownBall(tip[0], tip[1] - 1.5, tip[2], 1.5, bladder);
		}
		placeBowl(brush, random, height, heading, stem, bladder);
		return true;
	}

	private static double trunkRadius(final int y, final int height) {
		return 2.3 + 3.0 * Math.exp(-Math.max(0, y) / 9.0) + 2.2 * Math.exp(-(height - y) / 5.0);
	}

	private static void disk(final TreeBrush brush, final double x, final int y, final double z, final double radius, final BlockState stem) {
		final int reach = Mth.ceil(radius) + 1;
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				final BlockPos pos = brush.at(x + dx, y, z + dz);
				final BlockPos middle = brush.at(x, y, z);
				if (Mth.square(pos.getX() - middle.getX()) + Mth.square(pos.getZ() - middle.getZ()) <= radius * radius) {
					brush.trunk(pos, stem);
				}
			}
		}
	}

	/** The bowl's floor at a distance from its middle; past the rim it rolls over and hangs down like a lip. */
	private static int bowlHeight(final double distance, final double angle, final double heading) {
		final double edge = distance / BOWL_RADIUS;
		final double wave = Math.sin(angle * 5.0 + heading) * 1.3 * edge * edge * edge;
		if (distance <= BOWL_RADIUS) {
			return (int) Math.round(edge * edge * BOWL_DEPTH + wave);
		}
		return (int) Math.round(BOWL_DEPTH + wave - Mth.square(distance - BOWL_RADIUS));
	}

	private static void placeBowl(final TreeBrush brush, final RandomSource random, final int height, final double heading, final BlockState stem, final BlockState bladder) {
		final BlockState membrane = ReticulaBlocks.QUELL_MEMBRANE.defaultBlockState();
		final BlockState brine = ReticulaBlocks.VOID_BRINE.defaultBlockState();
		for (int rib = 0; rib < 11; rib++) {
			final double angle = heading + rib * Math.PI * 2.0 / 11.0;
			for (double out = 1.0; out <= BOWL_RADIUS; out += 0.4) {
				final int floor = bowlHeight(out, angle, heading);
				final BlockPos pos = brush.at(Math.cos(angle) * out, height + floor - 1, Math.sin(angle) * out);
				brush.trunk(pos, stem);
				if (out < BOWL_RADIUS * 0.55) {
					brush.trunk(pos.below(), stem);
				}
			}
			final int rim = height + bowlHeight(BOWL_RADIUS, angle, heading);
			for (int up = 0; up < 3; up++) {
				brush.trunk(brush.at(Math.cos(angle) * BOWL_RADIUS, rim + up, Math.sin(angle) * BOWL_RADIUS), stem);
			}
			brush.crownBall(Math.cos(angle) * BOWL_RADIUS, rim + 3.5, Math.sin(angle) * BOWL_RADIUS, 1.1, bladder);
		}
		brush.tube(t -> new double[]{0.0, height + t * (POOL_DEPTH + 3.0), 0.0}, 2.2, 1.0, stem);
		brush.crownBall(0.0, height + POOL_DEPTH + 5.5, 0.0, 2.9, bladder);
		final int reach = BOWL_RADIUS + 3;
		for (int dx = -reach; dx <= reach; dx++) {
			for (int dz = -reach; dz <= reach; dz++) {
				final double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance > reach + 0.4) {
					continue;
				}
				final double angle = Math.atan2(dz, dx);
				final int floor = bowlHeight(distance, angle, heading);
				brush.crown(brush.at(dx, height + floor, dz), membrane);
				if (distance <= BOWL_RADIUS && floor < POOL_DEPTH) {
					for (int y = floor + 1; y <= POOL_DEPTH; y++) {
						brush.crown(brush.at(dx, height + y, dz), brine);
					}
					for (final Direction side : Direction.Plane.HORIZONTAL) {
						final int nx = dx + side.getStepX();
						final int nz = dz + side.getStepZ();
						final int beside = bowlHeight(Math.sqrt(nx * nx + nz * nz), Math.atan2(nz, nx), heading);
						for (int y = floor + 1; y <= Math.min(POOL_DEPTH, beside); y++) {
							brush.crown(brush.at(nx, height + y, nz), membrane);
						}
					}
				} else if (distance > BOWL_RADIUS - 6.0) {
					brush.crown(brush.at(dx, height + floor - 1, dz), membrane);
				}
				if (distance > reach - 0.7 && random.nextInt(3) == 0) {
					brush.drip(brush.at(dx, height + floor - 2, dz), 6 + random.nextInt(20));
				}
			}
		}
	}

	private static void placeBell(final TreeBrush brush, final RandomSource random, final double x, final double y, final double z, final int radius) {
		final BlockState membrane = ReticulaBlocks.QUELL_MEMBRANE.defaultBlockState();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				final double distance = Math.sqrt(dx * dx + dz * dz);
				if (distance > radius + 0.4) {
					continue;
				}
				final int droop = (int) Math.round(Mth.square(distance / radius) * radius * 0.7);
				final BlockPos pos = brush.at(x + dx, y - droop, z + dz);
				brush.crown(pos, membrane);
				if (distance >= radius - 0.5 && random.nextInt(3) == 0) {
					brush.drip(pos.below(), 3 + random.nextInt(8));
				}
			}
		}
	}
}
