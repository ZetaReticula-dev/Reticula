package usa.reticula.items.custom;

import net.minecraft.core.component.DataComponents;
import java.util.function.Predicate;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Server-side menu for {@link BackpackItem}. Uses {@code MenuType.GENERIC_9x3} with {@code ChestMenu}'s exact slot
 * layout, so the client opens it as a plain vanilla chest screen and no custom menu type or screen is needed.
 * Slots are {@link ShulkerBoxSlot}s so shulker boxes and other backpacks can't be nested inside.
 * <p>
 * Contents are written back to the stack on every change rather than only on close, so a crash or disconnect
 * with the screen open can't lose items. The backpack itself is locked in place while open - otherwise it could be
 * moved/thrown out of the player's hand, and the menu would keep writing into a stack it no longer owns. Whoever opens
 * it says where the stack must stay ({@code stillThere}): the hand it was used from, or the back slot for the keybind.
 */
public class BackpackMenu extends AbstractContainerMenu {
	private static final int ROWS = 3;
	private static final int CONTAINER_SIZE = ROWS * 9;

	private final SimpleContainer container;
	private final ItemStack backpack;
	private final Predicate<Player> stillThere;

	public BackpackMenu(final int containerId, final Inventory inventory, final ItemStack backpack, final Predicate<Player> stillThere) {
		super(MenuType.GENERIC_9x3, containerId);
		this.backpack = backpack;
		this.stillThere = stillThere;
		this.container = new SimpleContainer(CONTAINER_SIZE) {
			@Override
			public void setChanged() {
				super.setChanged();
				BackpackMenu.this.save();
			}
		};
		backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(this.container.items);

		for (int y = 0; y < ROWS; y++) {
			for (int x = 0; x < 9; x++) {
				this.addSlot(new ShulkerBoxSlot(this.container, x + y * 9, 8 + x * 18, 18 + y * 18));
			}
		}
		this.addStandardInventorySlots(inventory, 8, 18 + ROWS * 18 + 13);
	}

	private void save() {
		this.backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.container.items));
	}

	@Override
	public void clicked(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player) {
		if (slotIndex >= 0 && slotIndex < this.slots.size() && this.slots.get(slotIndex).getItem() == this.backpack) {
			return;
		}
		if (containerInput == ContainerInput.SWAP && player.getInventory().getItem(buttonNum) == this.backpack) {
			return;
		}
		super.clicked(slotIndex, buttonNum, containerInput, player);
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.stillThere.test(player);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex < CONTAINER_SIZE) {
				if (!this.moveItemStackTo(stack, CONTAINER_SIZE, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, CONTAINER_SIZE, false)) {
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
		this.save();
	}
}
