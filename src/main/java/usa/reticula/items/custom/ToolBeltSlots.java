package usa.reticula.items.custom;

import java.util.function.Consumer;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import usa.reticula.entities.WornItemsContainer;

/**
 * Puts the tool belt's slots, in a column on the window's right edge, in every menu that shows the player's hotbar. A column
 * because windows leave room beside them at any size, but a double chest is nearly as tall as the smallest screen. The
 * slots go on the end, after the menu's own: {@code InventoryMenuWornItemsMixin} adds them to the inventory, and to
 * anything else once it's built, {@code ServerPlayerToolBeltMixin} does on the server and
 * {@code AbstractContainerScreenToolBeltMixin} on the client, which have to agree on the slot count whether or not a belt
 * is worn. Only the client knows the window's size; where the server thinks the slots are doesn't matter.
 */
public final class ToolBeltSlots {
	/** The size of the inventory's window, and most others. */
	public static final int WINDOW_WIDTH = 176;
	public static final int WINDOW_HEIGHT = 166;

	/** From the window's right edge back to the column's slot frames, 4px from the inventory's as the hotbar is. */
	public static final int OVERLAP = 3;
	public static final int HEIGHT = 9 * 18;

	private ToolBeltSlots() {}

	/** Does nothing for a menu that already has the slots, or one that doesn't show the player's hotbar. */
	public static void append(final AbstractContainerMenu menu, final Player player, final int width, final int height, final Consumer<Slot> addSlot) {
		if (first(menu) < 0 && menu.slots.stream().anyMatch(slot -> slot.container == player.getInventory() && slot.getContainerSlot() == 0)) {
			add(new WornItemsContainer(player), width, height, addSlot);
		}
	}

	/** On the right edge of a window of this size, halfway up, which beside a double chest is clear of JEI's page buttons and search box. */
	public static void add(final WornItemsContainer worn, final int width, final int height, final Consumer<Slot> addSlot) {
		final ToolBeltContainer belt = new ToolBeltContainer(worn);
		final int x = width - OVERLAP + 1;
		final int y = Math.floorDiv(height - HEIGHT, 2) + 1;
		for (int i = 0; i < belt.getContainerSize(); i++) {
			addSlot.accept(new ToolBeltContentSlot(belt, i, x, y + i * 18));
		}
	}

	/** @return the menu index of the first belt slot, or -1 */
	public static int first(final AbstractContainerMenu menu) {
		for (int i = 0; i < menu.slots.size(); i++) {
			if (menu.slots.get(i) instanceof ToolBeltContentSlot) {
				return i;
			}
		}
		return -1;
	}
}
