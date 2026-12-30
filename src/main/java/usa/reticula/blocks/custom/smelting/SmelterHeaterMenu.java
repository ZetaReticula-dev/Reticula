package usa.reticula.blocks.custom.smelting;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.menus.ReticulaMenus;

/**
 * The heater's screen: one fuel slot under a flame, as in a furnace but centred, with the inventory moved up to it. {@code data} is the heater's burn
 * state, laid out like {@code AbstractFurnaceMenu}'s first two values (burn ticks left, burn ticks of the last fuel), so the
 * flame burns down the same way.
 */
public class SmelterHeaterMenu extends AbstractContainerMenu {
	public static final int SLOT_X = 80;
	public static final int SLOT_Y = 35;
	public static final int INVENTORY_X = 8;
	public static final int INVENTORY_Y = 68;
	public static final int DATA_SIZE = 2;

	private final Container container;
	private final ContainerData data;

	public SmelterHeaterMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(1), new SimpleContainerData(DATA_SIZE));
	}

	/** {@code container} is the {@link SmelterHeaterBlockEntity} on the server, a stand-in on the client. */
	public SmelterHeaterMenu(final int containerId, final Inventory inventory, final Container container, final ContainerData data) {
		super(ReticulaMenus.SMELTER_HEATER, containerId);
		checkContainerSize(container, 1);
		checkContainerDataCount(data, DATA_SIZE);
		this.container = container;
		this.data = data;
		container.startOpen(inventory.player);

		this.addSlot(new Slot(container, 0, SLOT_X, SLOT_Y, Slot.Section.INPUT) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return SmelterControlBlockEntity.isFuel(inventory.player.level(), stack);
			}
		});
		this.addStandardInventorySlots(inventory, INVENTORY_X, INVENTORY_Y);
		this.addDataSlots(data);
	}

	public boolean isLit() {
		return this.data.get(0) > 0;
	}

	/** Copied from {@code AbstractFurnaceMenu.getLitProgress}. */
	public float litProgress() {
		final int litDuration = this.data.get(1) == 0 ? 200 : this.data.get(1);
		return Math.clamp((float) this.data.get(0) / litDuration, 0.0F, 1.0F);
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.container.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex == 0) {
				if (!this.moveItemStackTo(stack, 1, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, 1, false)) {
				return ItemStack.EMPTY;
			}
			if (stack.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return clicked;
	}

	@Override
	public void removed(final Player player) {
		super.removed(player);
		this.container.stopOpen(player);
	}
}
