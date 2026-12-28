package usa.reticula.items.custom;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.entities.WornItemSlot;

/**
 * One of the worn tool belt's 9 slots, appended to {@code InventoryMenu} after the worn-item slots by
 * {@code InventoryMenuWornItemsMixin} and laid out as a second hotbar-style row under the inventory's hotbar row,
 * on a strip {@code ToolBeltRow} adds to the bottom of the panel. Only {@link #isActive() shown} while a tool belt is worn, and
 * takes the same items the belt's bundle-style insertion does. {@code isActive} is only read client-side, so
 * {@link #mayPlace} is what actually stops the server putting anything in while no belt is worn.
 */
public class ToolBeltContentSlot extends Slot {
	/** Menu index of the first belt slot, right after {@link WornItemSlot#HAT_MENU_SLOT}. */
	public static final int FIRST_MENU_SLOT = WornItemSlot.HAT_MENU_SLOT + 1;

	/**
	 * The row's position, relative to the inventory screen: in line with the hotbar row's columns (x=8), and below it
	 * (y=142) by the same 4px gap vanilla leaves between the main inventory and the hotbar row.
	 */
	public static final int ROW_X = 8;
	public static final int ROW_Y = 142 + 18 + 4;

	private final ToolBeltContainer belt;

	/**
	 * Section {@code HOTBAR}, not {@code EQUIPMENT}: the screen groups slots by section into one {@code SlotGroup} widget
	 * whose hit box is the rectangle around all its slots, and that widget comes before the recipe book button in the
	 * click order. Grouped with the armor/offhand slots at the top, the group stretched down to this row and swallowed
	 * clicks on the recipe book button; grouped with the hotbar right above, the rectangle only covers the two rows.
	 */
	public ToolBeltContentSlot(final ToolBeltContainer belt, final int slot) {
		super(belt, slot, ROW_X + slot * 18, ROW_Y, Slot.Section.HOTBAR);
		this.belt = belt;
	}

	@Override
	public boolean mayPlace(final ItemStack stack) {
		return this.belt.hasBelt() && ToolBeltItem.canStore(stack);
	}

	@Override
	public boolean isActive() {
		return this.belt.hasBelt();
	}
}
