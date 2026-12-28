package usa.reticula.worldgen;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

import net.minecraft.util.Mth;

/**
 * Picks which outer-End biome owns a spot, for {@code TheEndBiomeSourceCellsMixin}. The outer End is cut into Voronoi
 * cells about 190 blocks across (one jittered point per 48-quart grid square, nearest point wins), with the lookup
 * position warped by a smooth noise so the borders wander instead of running straight. Each cell independently rolls a
 * biome from the world seed and its grid position: nine chances in twelve vanilla, one in twelve for each new biome. So
 * any biome can border any other, unlike Fabric's single-noise picker, which can only lay them out as nested bands.
 *
 * <p>The seed is read when a server starts, before any level is created, so every chunk of a world sees the same seed.
 * Biome sources only run on the server, and only one server runs at a time.
 */
public final class EndBiomeCells {
	/** Returned by {@link #pick} when the cell keeps vanilla's biome. */
	public static final int VANILLA = -1;
	private static final int CELL = 48;
	private static final int WARP_SCALE = 12;
	private static final double WARP = 7.0;
	private static final long WARP_X_SALT = 0x51ED2701L;
	private static final long WARP_Z_SALT = 0x7A3C1F95L;
	private static final long POINT_SALT = 0x2545F491L;
	private static final int VANILLA_SHARES = 9;
	private static final int TOTAL_SHARES = 12;
	/** Quarts from a cell's border to where its terrain is fully its own. */
	private static final double BLEND = 6.0;
	/** Blocks from the centre where the outer End, and so our terrain, begins and reaches full strength. */
	private static final double OUTER_START = 1056.0;
	private static final double OUTER_FULL = 1120.0;
	private static volatile long seed;

	private EndBiomeCells() {
	}

	public static void bootstrap() {
		ServerLifecycleEvents.SERVER_STARTING.register(server -> seed = server.getWorldGenSettings().options().seed());
	}

	/** Returns {@link #VANILLA} or the index (0 Quellmire, 1 Halo Expanse, 2 Vesh Coils) of the biome owning this quart column. */
	public static int pick(final int quartX, final int quartZ) {
		final double x = quartX + warp(quartX, quartZ, WARP_X_SALT) * WARP;
		final double z = quartZ + warp(quartX, quartZ, WARP_Z_SALT) * WARP;
		final int cellX = Mth.floor(x / CELL);
		final int cellZ = Mth.floor(z / CELL);
		long best = 0L;
		double bestDistance = Double.MAX_VALUE;
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				final long hash = hash(cellX + dx, cellZ + dz, POINT_SALT);
				final double distance = Mth.square(pointX(cellX + dx, hash) - x) + Mth.square(pointZ(cellZ + dz, hash) - z);
				if (distance < bestDistance) {
					bestDistance = distance;
					best = hash;
				}
			}
		}
		return roll(best);
	}

	/**
	 * How far inside the given biome a block column is, from 0 (outside or on the border) to 1. The distance to the border is
	 * the distance to the line halfway between the owning cell's point and the nearest point that rolled another biome.
	 */
	public static float weight(final int blockX, final int blockZ, final int cell) {
		final double outer = (Math.sqrt((double) blockX * blockX + (double) blockZ * blockZ) - OUTER_START) / (OUTER_FULL - OUTER_START);
		if (outer <= 0.0) {
			return 0.0F;
		}
		final double quartX = blockX / 4.0;
		final double quartZ = blockZ / 4.0;
		final double x = quartX + warp(quartX, quartZ, WARP_X_SALT) * WARP;
		final double z = quartZ + warp(quartX, quartZ, WARP_Z_SALT) * WARP;
		final int cellX = Mth.floor(x / CELL);
		final int cellZ = Mth.floor(z / CELL);
		double inside = Double.MAX_VALUE;
		double insideX = 0.0;
		double insideZ = 0.0;
		double border = Double.MAX_VALUE;
		for (int pass = 0; pass < 2; pass++) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					final long hash = hash(cellX + dx, cellZ + dz, POINT_SALT);
					final boolean own = roll(hash) == cell;
					if (own != (pass == 0)) {
						continue;
					}
					final double pointX = pointX(cellX + dx, hash);
					final double pointZ = pointZ(cellZ + dz, hash);
					final double distance = Mth.square(pointX - x) + Mth.square(pointZ - z);
					if (own) {
						if (distance < inside) {
							inside = distance;
							insideX = pointX;
							insideZ = pointZ;
						}
					} else {
						final double apart = Math.sqrt(Mth.square(pointX - insideX) + Mth.square(pointZ - insideZ));
						border = Math.min(border, (distance - inside) / (2.0 * apart));
					}
				}
			}
			if (inside == Double.MAX_VALUE) {
				return 0.0F;
			}
		}
		return (float) (smooth(Math.clamp(border / BLEND, 0.0, 1.0)) * smooth(Math.min(outer, 1.0)));
	}

	private static int roll(final long pointHash) {
		final int roll = (int) Long.remainderUnsigned(pointHash >>> 42, TOTAL_SHARES);
		return roll < VANILLA_SHARES ? VANILLA : roll - VANILLA_SHARES;
	}

	private static double pointX(final int cellX, final long pointHash) {
		return (cellX + 0.15 + 0.7 * unit(pointHash)) * CELL;
	}

	private static double pointZ(final int cellZ, final long pointHash) {
		return (cellZ + 0.15 + 0.7 * unit(pointHash >>> 21)) * CELL;
	}

	/** Smooth value noise in [-1, 1]: hashed lattice values every {@link #WARP_SCALE} quarts, blended with smoothstep. */
	private static double warp(final double quartX, final double quartZ, final long salt) {
		final int gx = Mth.floor(quartX / WARP_SCALE);
		final int gz = Mth.floor(quartZ / WARP_SCALE);
		final double fx = smooth((quartX - gx * WARP_SCALE) / WARP_SCALE);
		final double fz = smooth((quartZ - gz * WARP_SCALE) / WARP_SCALE);
		final double top = Mth.lerp(fx, lattice(gx, gz, salt), lattice(gx + 1, gz, salt));
		final double bottom = Mth.lerp(fx, lattice(gx, gz + 1, salt), lattice(gx + 1, gz + 1, salt));
		return Mth.lerp(fz, top, bottom);
	}

	private static double smooth(final double t) {
		return t * t * (3.0 - 2.0 * t);
	}

	private static double lattice(final int x, final int z, final long salt) {
		return unit(hash(x, z, salt)) * 2.0 - 1.0;
	}

	/** The low 21 bits of {@code hash} as a fraction in [0, 1). */
	private static double unit(final long hash) {
		return (hash & 0x1FFFFFL) / (double) 0x200000L;
	}

	/** SplitMix64 finaliser over the seed, salt and grid position. */
	private static long hash(final int x, final int z, final long salt) {
		long h = seed ^ salt ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
		h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
		return h ^ (h >>> 31);
	}
}
