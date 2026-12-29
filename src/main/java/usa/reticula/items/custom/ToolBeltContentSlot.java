package usa.reticula.items.custom;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.entities.WornItemSlot;

/**
 * One of the worn tool belt's 9 slots, added to every menu that shows the player's hotbar by {@link ToolBeltSlots} and
 * laid out as a column on the window's right edge, in the drawer {@code ToolBeltColumn} draws. Only {@link #isActive() shown}
 * while a tool belt is worn, and takes the same items the belt's bundle-style insertion does. {@code isActive} is only
 * read client-side, so {@link #mayPlace} is what actually stops the server putting anything in while no belt is worn.
 */
public class ToolBeltContentSlot extends Slot {
	/** Menu index of the first belt slot, right after {@link WornItemSlot#HAT_MENU_SLOT}. */
	public static final int FIRST_MENU_SLOT = WornItemSlot.HAT_MENU_SLOT + 1;

	private final ToolBeltContainer belt;

	public ToolBeltContentSlot(final ToolBeltContainer belt, final int slot, final int x, final int y) {
		super(belt, slot, x, y, Slot.Section.HOTBAR);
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
