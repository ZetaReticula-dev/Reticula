package usa.reticula.commands;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.custom.ToolBeltContainer;
import usa.reticula.items.custom.ToolBeltItem;

/**
 * A chest screen whose slots are another player's, so the viewer's game needs nothing new. For the whole inventory:
 * three rows of main inventory, their hotbar, then armor (feet to head), offhand, belt, back, hat and one dead slot.
 */
final class InvseeMenu extends AbstractContainerMenu {
	private final ServerPlayer target;
	private final int size;

	private InvseeMenu(final MenuType<?> type, final int containerId, final ServerPlayer target, final int rows) {
		super(type, containerId);
		this.target = target;
		this.size = rows * 9;
	}

	static InvseeMenu all(final int containerId, final Inventory viewer, final ServerPlayer target) {
		final InvseeMenu menu = new InvseeMenu(MenuType.GENERIC_9x5, containerId, target, 5);
		for (int i = 0; i < 27; i++) {
			menu.add(target.getInventory(), i + 9, i);
		}
		for (int i = 0; i < 9; i++) {
			menu.add(target.getInventory(), i, 27 + i);
		}
		for (int i = 36; i <= Inventory.SLOT_OFFHAND; i++) {
			menu.add(target.getInventory(), i, i);
		}
		final Container worn = PlayerWornItems.of(target);
		for (int i = 0; i < PlayerWornItems.SIZE; i++) {
			menu.add(worn, i, 41 + i);
		}
		menu.addSlot(new Slot(new SimpleContainer(1), 0, 8 + 8 * 18, 18 + 4 * 18, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}
		});
		menu.addStandardInventorySlots(viewer, 8, 18 + 5 * 18 + 13);
		return menu;
	}

	static InvseeMenu ender(final int containerId, final Inventory viewer, final ServerPlayer target) {
		final InvseeMenu menu = new InvseeMenu(MenuType.GENERIC_9x3, containerId, target, 3);
		for (int i = 0; i < 27; i++) {
			menu.add(target.getEnderChestInventory(), i, i);
		}
		menu.addStandardInventorySlots(viewer, 8, 18 + 3 * 18 + 13);
		return menu;
	}

	static InvseeMenu belt(final int containerId, final Inventory viewer, final ServerPlayer target, final ToolBeltContainer belt) {
		final InvseeMenu menu = new InvseeMenu(MenuType.GENERIC_9x1, containerId, target, 1);
		for (int i = 0; i < belt.getContainerSize(); i++) {
			menu.addSlot(new Slot(belt, i, 8 + i * 18, 18, Slot.Section.CONTAINER) {
				@Override
				public boolean mayPlace(final ItemStack stack) {
					return belt.hasBelt() && ToolBeltItem.canStore(stack);
				}
			});
		}
		menu.addStandardInventorySlots(viewer, 8, 18 + 18 + 13);
		return menu;
	}

	private void add(final Container container, final int index, final int at) {
		this.addSlot(new Slot(container, index, 8 + at % 9 * 18, 18 + at / 9 * 18, Slot.Section.CONTAINER));
	}

	/** Dying or logging back in makes a new player object, and writing into the old one would lose items. */
	static boolean online(final ServerPlayer player) {
		return player.isAlive() && player.level().getServer().getPlayerList().getPlayer(player.getUUID()) == player;
	}

	@Override
	public boolean stillValid(final Player viewer) {
		return online(this.target);
	}

	@Override
	public ItemStack quickMoveStack(final Player viewer, final int slotIndex) {
		final Slot slot = this.slots.get(slotIndex);
		if (!slot.hasItem()) {
			return ItemStack.EMPTY;
		}
		final ItemStack stack = slot.getItem();
		final ItemStack clicked = stack.copy();
		// Into their main inventory and hotbar only: shift-click shouldn't dress them.
		final boolean moved = slotIndex < this.size
				? this.moveItemStackTo(stack, this.size, this.slots.size(), true)
				: this.moveItemStackTo(stack, 0, Math.min(this.size, 36), false);
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return clicked;
	}
}
