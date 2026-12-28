package usa.reticula.blocks.custom.termites;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * The shape a colony builds, as column heights over the 5x5 area centred on its nest. The shape and its turn come from
 * the nest's position, so worldgen and a living colony agree on it without a block entity.
 */
public final class TermiteBlueprint {
	public static final int RADIUS = 2;
	public static final int HEIGHT = 7;
	private static final int MAX_DROP = 2;

	private static final String[][] SHAPES = {
			{
					"00100",
					"02410",
					"13731",
					"01452",
					"00110",
			},
			{
					"01000",
					"14210",
					"13650",
					"02321",
					"00140",
			},
			{
					"00210",
					"03520",
					"12631",
					"24310",
					"01100",
			},
			{
					"00000",
					"01310",
					"15641",
					"12720",
					"00210",
			},
	};

	private TermiteBlueprint() {
	}

	/** How tall the column {@code dx}, {@code dz} away from {@code nest} should stand above the nest block. */
	private static int height(final BlockPos nest, final int dx, final int dz) {
		final int seed = (int) Math.floorMod(Mth.getSeed(nest), (long) SHAPES.length * 4);
		int x = dx;
		int z = dz;
		for (int turn = 0; turn < seed % 4; turn++) {
			final int swap = x;
			x = z;
			z = -swap;
		}
		return SHAPES[seed / 4][z + RADIUS].charAt(x + RADIUS) - '0';
	}

	/**
	 * The next block each unfinished column wants, lowest first and then closest to the middle. A column starts on
	 * whatever ground is under it, down to two below the nest, and stops at anything it can't build through.
	 */
	public static List<BlockPos> missing(final LevelReader level, final BlockPos nest) {
		final List<BlockPos> missing = new ArrayList<>();
		for (int dx = -RADIUS; dx <= RADIUS; dx++) {
			for (int dz = -RADIUS; dz <= RADIUS; dz++) {
				final int height = height(nest, dx, dz);
				if (height == 0) {
					continue;
				}
				BlockPos pos = nest.offset(dx, -MAX_DROP, dz);
				while (pos.getY() <= nest.getY() + height) {
					if (isOpen(level, pos)) {
						if (isSupport(level, pos.below())) {
							missing.add(pos);
							break;
						}
					} else if (pos.getY() > nest.getY() && !level.getBlockState(pos).is(ReticulaBlocks.TERMITE_MOUND)) {
						break;
					}
					pos = pos.above();
				}
			}
		}
		missing.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY)
				.thenComparingInt(pos -> Math.abs(pos.getX() - nest.getX()) + Math.abs(pos.getZ() - nest.getZ())));
		return missing;
	}

	private static boolean isOpen(final LevelReader level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.canBeReplaced() && state.getFluidState().isEmpty();
	}

	private static boolean isSupport(final LevelReader level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.is(ReticulaBlocks.TERMITE_MOUND) || state.isFaceSturdy(level, pos, Direction.UP);
	}
}
