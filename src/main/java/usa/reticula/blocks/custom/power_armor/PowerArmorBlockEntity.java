package usa.reticula.blocks.custom.power_armor;

import usa.reticula.blocks.custom.power.PowerNets;
import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.components.ReticulaDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;


/** The power in armor that nobody is wearing, and on players' own games how far it has opened. */
public final class PowerArmorBlockEntity extends BlockEntity {
	private static final String POWER = "power";
	/** Per second, so an empty one is full after two minutes. Any faster, and copper cable couldn't carry it. */
	private static final double CHARGE = 50.0;
	private static final int TICKS_BETWEEN_CHARGES = 20;
	/** How long the panels take, once the wheel has let them go. */
	private static final int PANELS_TICKS = Math.round((1.0F - PowerArmor.PANELS_START) * PowerArmor.MOVING_TICKS);

	private double power;
	private int ticks;
	/** Ticks until it's wide open. Only counts on the server, and isn't saved: armor that was still opening is simply open. */
	private int opening;
	private boolean seen;
	private float openness;
	private float previousOpenness;

	public PowerArmorBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.COPPER_POWER_ARMOR, pos, state);
	}

	private PowerSuit suit() {
		return this.getBlockState().getBlock() instanceof PowerArmorBlock block ? block.suit() : PowerSuit.COPPER;
	}

	public double power() {
		return this.power;
	}

	void add(final double amount) {
		this.power = Math.clamp(this.power + amount, 0.0, this.suit().capacity());
		this.setChanged();
	}

	void setOpening(final boolean open) {
		this.opening = open ? PowerArmor.MOVING_TICKS : 0;
	}

	boolean isOpening() {
		return this.opening > 0;
	}

	void serverTick(final ServerLevel level, final BlockPos pos) {
		if (this.opening > 0 && --this.opening == PANELS_TICKS) {
			PowerArmor.playPanels(level, pos, true);
		}
		if (this.ticks++ % TICKS_BETWEEN_CHARGES != 0) {
			return;
		}
		this.charge(level, pos);
	}

	/** Takes what it got in the last second, and asks for more. A cable can join either half. */
	private void charge(final ServerLevel level, final BlockPos pos) {
		final PowerNets nets = PowerNets.of(level);
		final double got = nets.collect(pos) + nets.collect(pos.above());
		if (got > 0.0) {
			this.add(got);
		}
		final double missing = this.suit().capacity() - this.power;
		final double wanted = missing < 1.0 ? 0.0 : Math.min(CHARGE, missing);
		final BlockPos plug = nets.strength(pos) >= nets.strength(pos.above()) ? pos : pos.above();
		nets.run(plug, wanted, TICKS_BETWEEN_CHARGES);
	}

	void clientTick(final BlockState state) {
		final float goal = state.getValue(PowerArmorBlock.OPEN) ? 1.0F : 0.0F;
		// Armor that was already open when it came into view doesn't open again.
		this.previousOpenness = this.seen ? this.openness : goal;
		this.openness = this.seen ? Mth.approach(this.openness, goal, 1.0F / PowerArmor.MOVING_TICKS) : goal;
		this.seen = true;
	}

	/** 0 is shut, 1 is wide open. */
	public float openness(final float partialTicks) {
		if (!this.seen) {
			return this.getBlockState().getValue(PowerArmorBlock.OPEN) ? 1.0F : 0.0F;
		}
		return Mth.lerp(partialTicks, this.previousOpenness, this.openness);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		output.putDouble(POWER, this.power);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.power = Math.clamp(input.getDoubleOr(POWER, 0.0), 0.0, this.suit().capacity());
	}

	// These three let it keep its power when it's picked up, like a battery.
	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		this.power = Math.clamp(components.getOrDefault(ReticulaDataComponents.STORED_POWER, 0), 0, this.suit().capacity());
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
