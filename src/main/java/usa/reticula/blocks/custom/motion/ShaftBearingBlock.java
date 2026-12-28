package usa.reticula.blocks.custom.motion;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Takes a shaft into a large machine, which works with what it gets here. See {@link ShaftNets#load}. */
public final class ShaftBearingBlock extends MotionMachineBlock {
	public ShaftBearingBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public double inertia() {
		return 15.0;
	}

	@Override
	public double drag() {
		return 0.05;
	}

	@Override
	public boolean takesWork() {
		return true;
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		return Turning.work(ShaftNets.of(level).read(pos), "uses");
	}
}
