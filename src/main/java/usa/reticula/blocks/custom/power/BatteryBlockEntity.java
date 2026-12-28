package usa.reticula.blocks.custom.power;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.components.ReticulaDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class BatteryBlockEntity extends BlockEntity {
	public static final int CAPACITY = 6000;
	private static final String POWER = "power";

	private double power;

	public BatteryBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.BATTERY, pos, state);
	}

	public double power() {
		return this.power;
	}

	/** @return how much fitted in */
	public double add(final double amount) {
		final double added = Math.clamp(amount, 0.0, CAPACITY - this.power);
		this.setPower(this.power + added);
		return added;
	}

	/** @return how much there was to take, up to {@code amount} */
	public double take(final double amount) {
		final double taken = Math.clamp(amount, 0.0, this.power);
		this.setPower(this.power - taken);
		return taken;
	}

	private void setPower(final double power) {
		if (power != this.power) {
			this.power = power;
			this.setChanged();
			this.showCharge();
		}
	}

	/** Lights up the bars on the block. Those only change a few times per charge, so draining a battery doesn't redraw it all the time. */
	void showCharge() {
		final BlockState state = this.getBlockState();
		final int bars = (int) Math.ceil(this.power / CAPACITY * BatteryBlock.MOST_BARS);
		if (this.level != null && !this.level.isClientSide() && state.getValue(BatteryBlock.BARS) != bars) {
			this.level.setBlock(this.worldPosition, state.setValue(BatteryBlock.BARS, bars), Block.UPDATE_ALL);
		}
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble(POWER, this.power);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.power = Math.clamp(input.getDoubleOr(POWER, 0.0), 0.0, CAPACITY);
	}

	// These three let a battery keep its power when it's picked up.
	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		this.power = Math.clamp(components.getOrDefault(ReticulaDataComponents.STORED_POWER, 0), 0, CAPACITY);
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (this.power >= 1.0) {
			components.set(ReticulaDataComponents.STORED_POWER, (int) this.power);
		}
	}

	@Override
	public void removeComponentsFromTag(final ValueOutput output) {
		output.discard(POWER);
	}
}
