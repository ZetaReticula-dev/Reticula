package usa.reticula.blocks.custom.pipes;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** A block that pipes plug into. */
public interface FluidPart {
	/** Whether fluid can go in one side and out of another right now. If not, it only takes some or makes some. */
	boolean passesFluid(BlockState state);

	/** Whether a pipe fits on this side. */
	default boolean joinsPipe(final BlockState state, final Direction side) {
		return true;
	}

	/** Whether these two are joined up, seen from {@code from}. */
	static boolean joined(final BlockState from, final Direction side, final BlockState to) {
		return from.getBlock() instanceof FluidPart first && first.joinsPipe(from, side) && to.getBlock() instanceof FluidPart second
				&& second.joinsPipe(to, side.getOpposite());
	}
}
