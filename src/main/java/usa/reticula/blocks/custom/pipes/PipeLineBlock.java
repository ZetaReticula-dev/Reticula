package usa.reticula.blocks.custom.pipes;

import usa.reticula.blocks.custom.power.LineBlock;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Joins tanks to engines and stills. Holds nothing itself. */
public final class PipeLineBlock extends LineBlock implements FluidPart {
	private static final float WIDTH = 6.0F;

	public PipeLineBlock(final Properties properties) {
		super(WIDTH, properties);
	}

	@Override
	public boolean passesFluid(final BlockState state) {
		return true;
	}

	@Override
	protected boolean plugsInto(final BlockState neighbour, final Direction direction) {
		return FluidPart.joined(this.defaultBlockState(), direction, neighbour);
	}
}
