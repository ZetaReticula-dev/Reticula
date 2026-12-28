package usa.reticula.items.custom;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;

/**
 * The 9 slots of whichever tool belt is worn in the belt slot, as a {@link Container} so {@code InventoryMenu} can show
 * them as ordinary slots ({@link ToolBeltContentSlot}). The belt's {@code CONTAINER} component stays the only saved
 * copy: the stacks are re-read whenever the worn belt or its component object changes (a different belt, the hotbar
 * swap, bundle-style clicks on the belt item), and written back on every {@link #setChanged()}. Holding real stacks
 * between those points matters because vanilla's slot code grows/shrinks {@code getItem()}'s stack in place before
 * calling {@code setChanged}, the way it would with a {@link SimpleContainer}.
 * <p>
 * Holds nothing while no tool belt is worn; {@link ToolBeltContentSlot#mayPlace} keeps anything from being put in
 * then, so nothing can be written into thin air.
 */
public class ToolBeltContainer implements Container {
	private final Container worn;
	private final NonNullList<ItemStack> items = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);
	private ItemStack loadedBelt = ItemStack.EMPTY;
	private ItemContainerContents loadedContents = ItemContainerContents.EMPTY;

	public ToolBeltContainer(final Container worn) {
		this.worn = worn;
	}

	public ItemStack belt() {
		final ItemStack belt = this.worn.getItem(PlayerWornItems.BELT);
		return belt.is(ReticulaItems.TOOL_BELT) ? belt : ItemStack.EMPTY;
	}

	public boolean hasBelt() {
		return !this.belt().isEmpty();
	}

	private NonNullList<ItemStack> items() {
		final ItemStack belt = this.belt();
		final ItemContainerContents contents = belt.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
		if (belt != this.loadedBelt || contents != this.loadedContents) {
			this.loadedBelt = belt;
			this.loadedContents = contents;
			contents.copyInto(this.items);
		}
		return this.items;
	}

	@Override
	public int getContainerSize() {
		return this.items.size();
	}

	@Override
	public boolean isEmpty() {
		for (final ItemStack stack : this.items()) {
			if (!stack.isEmpty()) {
				return false;
			}
		}
		return true;
	}

	@Override
	public ItemStack getItem(final int slot) {
		return this.items().get(slot);
	}

	@Override
	public ItemStack removeItem(final int slot, final int count) {
		final ItemStack removed = ContainerHelper.removeItem(this.items(), slot, count);
		if (!removed.isEmpty()) {
			this.setChanged();
		}
		return removed;
	}

	@Override
	public ItemStack removeItemNoUpdate(final int slot) {
		final ItemStack removed = ContainerHelper.takeItem(this.items(), slot);
		this.setChanged();
		return removed;
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		this.items().set(slot, stack);
		this.setChanged();
	}

	@Override
	public void setChanged() {
		final ItemStack belt = this.belt();
		if (belt.isEmpty() || belt != this.loadedBelt) {
			return;
		}
		belt.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.items));
		this.loadedContents = belt.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
	}

	@Override
	public boolean stillValid(final Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		this.items().replaceAll(stack -> ItemStack.EMPTY);
		this.setChanged();
	}
}
