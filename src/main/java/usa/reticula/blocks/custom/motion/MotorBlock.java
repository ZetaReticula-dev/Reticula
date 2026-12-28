package usa.reticula.blocks.custom.motion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.power.PowerPart;

/** Turns a shaft with electricity. A redstone signal stops it. */
public final class MotorBlock extends MotionMachineBlock implements PowerPart {
	/** In kW, at full speed. */
	public static final double POWER_USE = 20.0;

	public MotorBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public double inertia() {
		return 25.0;
	}

	@Override
	public double drag() {
		return 0.05;
	}

	@Override
	public boolean passesPower() {
		return false;
	}

	@Override
	public boolean joinsCable(final BlockState state, final Direction side) {
		return !this.joinsShaft(state, side);
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		return Turning.work(ShaftNets.of(level).read(pos), "uses");
	}
}
