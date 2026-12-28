package usa.reticula.blocks.custom;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.items.custom.BarkBasketItem;
import usa.reticula.menus.ReticulaMenus;

/** A placed bark basket's screen: {@code HopperMenu}'s layout with its middle three slots. */
public class BarkBasketMenu extends AbstractContainerMenu {
	private final Container basket;

	public BarkBasketMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(BarkBasketItem.SLOTS));
	}

	public BarkBasketMenu(final int containerId, final Inventory inventory, final Container basket) {
		super(ReticulaMenus.BARK_BASKET, containerId);
		this.basket = basket;
		checkContainerSize(basket, BarkBasketItem.SLOTS);
		basket.startOpen(inventory.player);

		for (int x = 0; x < BarkBasketItem.SLOTS; x++) {
			this.addSlot(new Slot(basket, x, 62 + x * 18, 20, Slot.Section.CONTAINER) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return BarkBasketItem.canHold(stack);
				}
			});
		}
		this.addStandardInventorySlots(inventory, 8, 51);
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.basket.stillValid(player);
	}

	// Copied from HopperMenu.
	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex < this.basket.getContainerSize()) {
				if (!this.moveItemStackTo(stack, this.basket.getContainerSize(), this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, this.basket.getContainerSize(), false)) {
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
		this.basket.stopOpen(player);
	}
}
