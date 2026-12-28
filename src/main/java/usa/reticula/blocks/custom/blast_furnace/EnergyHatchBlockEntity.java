package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.blocks.ReticulaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.custom.power.PowerNets;

/** Fills up from the cables, so the furnace can work through a short dip. */
public final class EnergyHatchBlockEntity extends BlockEntity {
	/** In kJ. */
	static final double CAPACITY = 125.0;
	/** What a kJ was while the furnace was in Espresso Flavored, in EU. */
	static final double OLD_ENERGY = 256.0;
	/** In kW. A bit more than the hungriest recipe, so one hatch is enough. */
	private static final double MOST_KILOWATTS = 25.0;
	private static final int TICKS_BETWEEN_CHARGES = 20;

	private double power;
	private int ticks;

	public EnergyHatchBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.ENERGY_HATCH, pos, state);
	}

	static void serverTick(final Level level, final BlockPos pos, final BlockState state, final EnergyHatchBlockEntity hatch) {
		if (hatch.ticks++ % TICKS_BETWEEN_CHARGES == 0 && level instanceof final ServerLevel serverLevel) {
			hatch.charge(PowerNets.of(serverLevel), pos);
		}
	}

	/** Takes what it got in the last second, and asks for more. */
	private void charge(final PowerNets nets, final BlockPos pos) {
		final double got = nets.collect(pos);
		if (got > 0.0) {
			this.power = Math.min(CAPACITY, this.power + got);
			this.setChanged();
		}
		// The furnace takes power out in the meantime, so a hatch that's nearly full still asks for what it's missing.
		nets.run(pos, Math.min(MOST_KILOWATTS, CAPACITY - this.power), TICKS_BETWEEN_CHARGES);
	}

	/** In kJ. */
	public double power() {
		return this.power;
	}

	/** @return how much of {@code wanted} it had, in kJ */
	double take(final double wanted) {
		final double taken = Math.min(this.power, wanted);
		if (taken > 0.0) {
			this.power -= taken;
			this.setChanged();
		}
		return taken;
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.power = Math.clamp(input.getDoubleOr("Power", input.getIntOr("Energy", 0) / OLD_ENERGY), 0.0, CAPACITY);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble("Power", this.power);
	}
}
