package usa.reticula.blocks.custom.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.pipes.FluidPart;

/** One pipe fits on its front. Machines take liquids in or pour them out through it, depending on which block it is. */
public final class PipeHatchBlock extends SidedBlock implements FluidPart {
	public PipeHatchBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public boolean passesFluid(final BlockState state) {
		return false;
	}

	@Override
	public boolean joinsPipe(final BlockState state, final Direction side) {
		return side == state.getValue(FACING);
	}
}
