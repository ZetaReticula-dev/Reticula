package usa.reticula.entities;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * A belt/back/hat slot. Shows an outline icon while empty, the way {@code InventoryMenu}'s armor and offhand slots do
 * via {@code getNoItemIcon}, and is only {@link #isActive() active} while {@code WornSlotPopup} has its armor slot's
 * pop-up open. {@code isActive} is only read by the client's screen (drawing and hover), never by the server's click
 * handling, so the server-side instances keep the default {@code shown = true} and still accept every click. A named
 * class rather than {@code InventoryMenu}'s anonymous-subclass pattern, since it's constructed from a mixin.
 */
public class WornItemSlot extends Slot {
	public static final Identifier EMPTY_SLOT_BELT = Reticula.id("container/slot/belt");
	public static final Identifier EMPTY_SLOT_BACK = Reticula.id("container/slot/back");
	public static final Identifier EMPTY_SLOT_HAT = Reticula.id("container/slot/hat");

	/** Appended after {@link InventoryMenu#SHIELD_SLOT} by {@code InventoryMenuWornItemsMixin}, in this order. */
	public static final int BELT_MENU_SLOT = InventoryMenu.SHIELD_SLOT + 1;
	public static final int BACK_MENU_SLOT = InventoryMenu.SHIELD_SLOT + 2;
	public static final int HAT_MENU_SLOT = InventoryMenu.SHIELD_SLOT + 3;

	private final Identifier emptyIcon;
	public boolean shown = true;

	public WornItemSlot(final Container container, final int slot, final int x, final int y, final Identifier emptyIcon) {
		super(container, slot, x, y, Slot.Section.EQUIPMENT);
		this.emptyIcon = emptyIcon;
	}

	@Override
	public Identifier getNoItemIcon() {
		return this.emptyIcon;
	}

	/** The belt slot only takes a tool belt, the way {@code ArmorSlot} only takes items equippable in its slot. */
	@Override
	public boolean mayPlace(final ItemStack stack) {
		return this.getContainerSlot() != PlayerWornItems.BELT || stack.is(ReticulaItems.TOOL_BELT);
	}

	@Override
	public boolean isActive() {
		return this.shown;
	}
}
