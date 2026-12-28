package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.menus.ReticulaMenus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

/** The controller's readout. No slots: items go through the hatches. */
public class ElectricBlastFurnaceMenu extends AbstractContainerMenu {
	private final ContainerLevelAccess access;
	private final ContainerData data;

	public ElectricBlastFurnaceMenu(final int containerId, final Inventory inventory) {
		this(containerId, ContainerLevelAccess.NULL, new SimpleContainerData(ElectricBlastFurnaceBlockEntity.DATA_SIZE));
	}

	public ElectricBlastFurnaceMenu(final int containerId, final ContainerLevelAccess access, final ContainerData data) {
		super(ReticulaMenus.ELECTRIC_BLAST_FURNACE, containerId);
		checkContainerDataCount(data, ElectricBlastFurnaceBlockEntity.DATA_SIZE);
		this.access = access;
		this.data = data;
		this.addDataSlots(data);
	}

	/** What is wrong with the structure, or null when it is complete. */
	public ElectricBlastFurnaceStructure.@Nullable Problem problem() {
		final int problem = this.data.get(ElectricBlastFurnaceBlockEntity.DATA_PROBLEM);
		return problem <= 0 ? null : ElectricBlastFurnaceStructure.Problem.values()[problem - 1];
	}

	public FurnaceTier tier() {
		return FurnaceTier.all().get(this.data.get(ElectricBlastFurnaceBlockEntity.DATA_TIER));
	}

	public int problemSpot() {
		return this.data.get(ElectricBlastFurnaceBlockEntity.DATA_PROBLEM_SPOT);
	}

	public ElectricBlastFurnaceBlockEntity.Status status() {
		return ElectricBlastFurnaceBlockEntity.Status.values()[this.data.get(ElectricBlastFurnaceBlockEntity.DATA_STATUS)];
	}

	public int temperature() {
		return this.data.get(ElectricBlastFurnaceBlockEntity.DATA_TEMPERATURE);
	}

	/** 0-100. */
	public int progress() {
		return this.data.get(ElectricBlastFurnaceBlockEntity.DATA_PROGRESS);
	}

	/** In kW. */
	public double usage() {
		return 0.1 * this.data.get(ElectricBlastFurnaceBlockEntity.DATA_USAGE);
	}

	public int energy() {
		return this.data.get(ElectricBlastFurnaceBlockEntity.DATA_ENERGY);
	}

	public int energyCapacity() {
		return this.data.get(ElectricBlastFurnaceBlockEntity.DATA_ENERGY_CAPACITY);
	}

	@Override
	public boolean stillValid(final Player player) {
		return FurnaceTier.all().stream().anyMatch(tier -> stillValid(this.access, player, tier.controller()));
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		return ItemStack.EMPTY;
	}
}
