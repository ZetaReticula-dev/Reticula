package usa.reticula.blocks.custom.blast_furnace;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Makes a finished electric blast furnace look like one machine: its casing joins up and its coils glow while it works. It's all block states, so
 * it's drawn on a flying ship too. Hatches and the controller keep their own faces.
 */
final class FurnaceLook {
	/** The neighbours don't care what a furnace looks like. */
	private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	private FurnaceLook() {
	}

	/**
	 * Two furnaces can share a wall. Then its casing stays with the one it joined first, and coils are only darkened when {@code darken} says so,
	 * so that the two don't undo each other's work every second.
	 */
	static void join(final Level level, final FurnaceTier tier, final BlockPos controller, final Direction facing, final boolean lit, final boolean darken) {
		dress(level, tier, controller, facing, true, lit, lit || darken);
	}

	/** Turns whatever is left of a furnace back into loose blocks. */
	static void separate(final Level level, final FurnaceTier tier, final BlockPos controller, final Direction facing) {
		dress(level, tier, controller, facing, false, false, true);
	}

	private static void dress(final Level level, final FurnaceTier tier, final BlockPos controller, final Direction facing, final boolean joined, final boolean lit,
			final boolean coils) {
		final BlockPos corner = controller.relative(facing.getOpposite()).offset(-1, 0, -1);
		for (final BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(2, ElectricBlastFurnaceStructure.HEIGHT - 1, 2))) {
			if (!level.isLoaded(pos)) {
				continue;
			}
			final BlockState state = level.getBlockState(pos);
			BlockState wanted = state;
			if (state.is(tier.casing())) {
				final int spot = FurnaceCasingBlock.spot(pos.getY() > controller.getY(), pos.getX() - corner.getX(), pos.getZ() - corner.getZ());
				final int now = state.getValue(FurnaceCasingBlock.SPOT);
				if (now == spot || now == 0 && joined) {
					wanted = state.setValue(FurnaceCasingBlock.SPOT, joined ? spot : 0).setValue(FurnaceCasingBlock.LIT, lit);
				}
			} else if (coils && state.is(tier.coil())) {
				wanted = state.setValue(HeatingCoilBlock.LIT, lit);
			}
			if (wanted != state) {
				level.setBlock(pos, wanted, FLAGS);
			}
		}
	}
}
