package usa.reticula.blocks.custom.cooking;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.menus.ReticulaMenus;

/** The tea pot's screen: two ingredient slots beside the water gauge, the tea in the pot (only shown, since it has to be poured), and the bottle slot that pours it into the output slot. */
public class TeaPotMenu extends AbstractContainerMenu {
	private static final int TEA_X = 124;
	private static final int TEA_Y = 28;
	private static final int BOTTLED_X = 124;
	private static final int BOTTLED_Y = 58;
	private final Container pot;
	private final ContainerData data;

	public TeaPotMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(TeaPotBlockEntity.SLOT_COUNT), new SimpleContainerData(TeaPotBlockEntity.DATA_COUNT));
	}

	public TeaPotMenu(final int containerId, final Inventory inventory, final Container pot, final ContainerData data) {
		super(ReticulaMenus.COPPER_TEA_POT, containerId);
		this.pot = pot;
		this.data = data;
		checkContainerSize(pot, TeaPotBlockEntity.SLOT_COUNT);
		checkContainerDataCount(data, TeaPotBlockEntity.DATA_COUNT);
		pot.startOpen(inventory.player);

		for (int slot = 0; slot < TeaPotBlockEntity.INPUT_SLOTS; slot++) {
			this.addSlot(new Slot(pot, slot, 48 + slot * 18, 28, Slot.Section.CONTAINER));
		}
		this.addSlot(new Slot(pot, TeaPotBlockEntity.CONTAINER_SLOT, 94, 58, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return stack.is(Items.GLASS_BOTTLE);
			}
		});
		this.addSlot(new Slot(pot, TeaPotBlockEntity.TEA_SLOT, TEA_X, TEA_Y, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}

			@Override
			public boolean mayPickup(final Player player) {
				return false;
			}
		});
		this.addSlot(new Slot(pot, TeaPotBlockEntity.OUTPUT_SLOT, BOTTLED_X, BOTTLED_Y, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlots(data);
	}

	public int cookProgress() {
		final int total = this.data.get(TeaPotBlockEntity.DATA_COOK_TIME_TOTAL);
		return total == 0 ? 0 : this.data.get(TeaPotBlockEntity.DATA_COOK_TIME) * 24 / total;
	}

	public int water() {
		return this.data.get(TeaPotBlockEntity.DATA_WATER);
	}

	public boolean isHot() {
		return this.data.get(TeaPotBlockEntity.DATA_HOT) != 0;
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.pot.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			final int potSlots = TeaPotBlockEntity.SLOT_COUNT;
			if (slotIndex < potSlots) {
				if (!this.moveItemStackTo(stack, potSlots, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.is(Items.GLASS_BOTTLE)) {
				if (!this.moveItemStackTo(stack, TeaPotBlockEntity.CONTAINER_SLOT, TeaPotBlockEntity.CONTAINER_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, TeaPotBlockEntity.INPUT_SLOTS, false)) {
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
		this.pot.stopOpen(player);
	}
}
