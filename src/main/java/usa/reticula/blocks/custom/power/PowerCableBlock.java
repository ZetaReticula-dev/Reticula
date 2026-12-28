package usa.reticula.blocks.custom.power;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Carries power between batteries and whatever uses it. Loses a little on the way, and burns out if it has to carry too much. */
public final class PowerCableBlock extends LineBlock implements PowerPart {
	/** 60 kW. Over 20 blocks it loses about a tenth of that. */
	public static final double COPPER_AMPS = 600.0;
	public static final double COPPER_OHMS = 0.0008;
	public static final double HEAVY_AMPS = 2400.0;
	public static final double HEAVY_OHMS = 0.0002;
	private static final float WIDTH = 4.0F;
	private static final float HEAVY_WIDTH = 6.0F;

	private final double ohms;
	private final double mostAmps;

	private PowerCableBlock(final float width, final double ohms, final double mostAmps, final Properties properties) {
		super(width, properties);
		this.ohms = ohms;
		this.mostAmps = mostAmps;
	}

	public static PowerCableBlock copper(final Properties properties) {
		return new PowerCableBlock(WIDTH, COPPER_OHMS, COPPER_AMPS, properties);
	}

	public static PowerCableBlock heavy(final Properties properties) {
		return new PowerCableBlock(HEAVY_WIDTH, HEAVY_OHMS, HEAVY_AMPS, properties);
	}

	@Override
	public boolean passesPower() {
		return true;
	}

	@Override
	public double ohms() {
		return this.ohms;
	}

	@Override
	public double mostAmps() {
		return this.mostAmps;
	}

	@Override
	protected boolean plugsInto(final BlockState neighbour, final Direction direction) {
		return neighbour.getBlock() instanceof PowerPart part && part.joinsCable(neighbour, direction.getOpposite());
	}
}
