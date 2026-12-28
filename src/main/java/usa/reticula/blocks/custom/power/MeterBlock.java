package usa.reticula.blocks.custom.power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import usa.reticula.blocks.custom.power.PowerNets;

/** Goes in the middle of a cable and shows what passes through. Cables fit on every side but its face. */
public final class MeterBlock extends InstrumentBlock implements PowerPart {
	public static final IntegerProperty NEEDLE = IntegerProperty.create("needle", 0, 15);
	private static final int MOST = 15;
	private static final double WATTS = 1000.0;

	public MeterBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(NEEDLE, 0));
	}

	@Override
	public boolean passesPower() {
		return true;
	}

	@Override
	public boolean measuresPower() {
		return true;
	}

	@Override
	public boolean joinsCable(final BlockState state, final Direction side) {
		return side != state.getValue(FACING);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(NEEDLE);
	}

	/** The needle is all the way round when copper cable can't carry any more. */
	@Override
	protected BlockState show(final BlockState state, final ServerLevel level, final BlockPos pos) {
		final double amps = PowerNets.of(level).read(pos).amps();
		return state.setValue(NEEDLE, Math.clamp(Math.round(amps / PowerCableBlock.COPPER_AMPS * MOST), 0, MOST));
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		final PowerNets.Reading reading = PowerNets.of(level).read(pos);
		return Component.translatable("message.reticula.meter", String.format("%.0f", reading.volts()), String.format("%.0f", reading.amps()),
				String.format("%.1f", reading.volts() * reading.amps() / WATTS));
	}

	@Override
	protected int signal(final BlockState state, final Level level, final BlockPos pos) {
		return state.getValue(NEEDLE);
	}
}
