package usa.reticula.blocks.custom.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.power.PowerPart;

/** Where a machine's cable goes in. */
public final class PowerHatchBlock extends SidedBlock implements PowerPart {
	public PowerHatchBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public boolean passesPower() {
		return false;
	}

	@Override
	public boolean joinsCable(final BlockState state, final Direction side) {
		return side == state.getValue(FACING);
	}
}
