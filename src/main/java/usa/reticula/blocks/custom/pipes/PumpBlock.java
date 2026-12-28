package usa.reticula.blocks.custom.pipes;

import usa.reticula.blocks.custom.power.PowerPart;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Without one, fluid only runs level or down. One that has power lifts it anywhere on its line. */
public final class PumpBlock extends Block implements FluidPart, PowerPart {
	/** Per second, while something draws on it. */
	public static final double POWER_USE = 2.0;

	public PumpBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public boolean passesFluid(final BlockState state) {
		return true;
	}

	@Override
	public boolean passesPower() {
		return false;
	}
}
