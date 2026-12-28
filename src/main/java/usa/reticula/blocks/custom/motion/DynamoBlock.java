package usa.reticula.blocks.custom.motion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.power.PowerPart;
import usa.reticula.blocks.custom.power.Drive;

/** Makes electricity from a shaft. Its voltage follows its speed, so a slow one makes nothing at all. */
public final class DynamoBlock extends MotionMachineBlock implements PowerPart {
	/** In kW, at most. */
	public static final double POWER = 20.0;

	public DynamoBlock(final Properties properties) {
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
		return true;
	}

	@Override
	public boolean makesPower() {
		return true;
	}

	@Override
	public boolean joinsCable(final BlockState state, final Direction side) {
		return !this.joinsShaft(state, side);
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		final ShaftNets.Reading reading = ShaftNets.of(level).read(pos);
		return Turning.work(reading, Drive.dynamo(reading.speed()) > 0.0 ? "makes" : "too_slow");
	}
}
