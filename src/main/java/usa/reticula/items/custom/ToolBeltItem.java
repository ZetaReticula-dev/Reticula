package usa.reticula.items.custom;

import java.util.Optional;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * A second hotbar worn in the belt slot. Its 9 slots live in the vanilla {@code CONTAINER} component, same as
 * {@link BackpackItem}, and swap with the real hotbar through {@link ToolBeltNetworking}.
 * <p>
 * Items go in and out like {@code BundleItem}: left-click an item onto the belt (or the belt onto an item) to put it
 * in, right-click to take one stack out, with the bundle's sounds. The slots are positional because they swap with
 * the hotbar slot-for-slot, so inserting tops up matching stacks first and then fills the leftmost empty slot, and
 * removing takes the rightmost filled one - the bundle's last-in-first-out, as far as positions allow. Hovering shows
 * {@link ToolBeltTooltip} (a hotbar) in place of the container's text list, which the item hides by default.
 * <p>
 * While worn, its 9 slots also show as a column of real inventory slots beside the survival inventory
 * ({@link ToolBeltContentSlot}).
 */
public class ToolBeltItem extends Item {
	public ToolBeltItem(final Item.Properties properties) {
		super(properties);
	}

	/** Carrying the belt and clicking a slot. */
	@Override
	public boolean overrideStackedOnOther(final ItemStack self, final Slot slot, final ClickAction clickAction, final Player player) {
		final ItemStack other = slot.getItem();
		if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
			final NonNullList<ItemStack> items = contents(self);
			final int room = canStore(other) ? room(items, other) : 0;
			if (room > 0) {
				insert(items, slot.safeTake(other.getCount(), room, player));
				store(self, items);
				playInsertSound(player);
			} else {
				playInsertFailSound(player);
			}
			broadcastChangesOnContainerMenu(player);
			return true;
		}
		if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
			final NonNullList<ItemStack> items = contents(self);
			final int index = lastFilled(items);
			if (index >= 0) {
				final ItemStack removed = items.get(index);
				final int before = removed.getCount();
				items.set(index, slot.safeInsert(removed));
				store(self, items);
				if (items.get(index).getCount() < before) {
					playRemoveOneSound(player);
				}
			}
			broadcastChangesOnContainerMenu(player);
			return true;
		}
		return false;
	}

	/** Clicking the belt in a slot while carrying something (or nothing). */
	@Override
	public boolean overrideOtherStackedOnMe(final ItemStack self, final ItemStack other, final Slot slot, final ClickAction clickAction,
			final Player player, final SlotAccess carriedItem) {
		if (clickAction == ClickAction.PRIMARY && !other.isEmpty()) {
			final NonNullList<ItemStack> items = contents(self);
			if (slot.allowModification(player) && canStore(other) && room(items, other) > 0) {
				insert(items, other);
				store(self, items);
				playInsertSound(player);
			} else {
				playInsertFailSound(player);
			}
			broadcastChangesOnContainerMenu(player);
			return true;
		}
		if (clickAction == ClickAction.SECONDARY && other.isEmpty()) {
			if (slot.allowModification(player)) {
				final NonNullList<ItemStack> items = contents(self);
				final int index = lastFilled(items);
				if (index >= 0) {
					carriedItem.set(items.get(index));
					items.set(index, ItemStack.EMPTY);
					store(self, items);
					playRemoveOneSound(player);
				}
			}
			broadcastChangesOnContainerMenu(player);
			return true;
		}
		return false;
	}

	public static boolean canStore(final ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems();
	}

	static NonNullList<ItemStack> contents(final ItemStack belt) {
		final NonNullList<ItemStack> items = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);
		belt.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
		return items;
	}

	static void store(final ItemStack belt, final NonNullList<ItemStack> items) {
		belt.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
	}

	private static int room(final NonNullList<ItemStack> items, final ItemStack stack) {
		int room = 0;
		for (final ItemStack stored : items) {
			if (stored.isEmpty()) {
				room += stack.getMaxStackSize();
			} else if (ItemStack.isSameItemSameComponents(stored, stack)) {
				room += Math.max(0, stored.getMaxStackSize() - stored.getCount());
			}
		}
		return Math.min(room, stack.getCount());
	}

	/** Moves as much of {@code stack} in as fits, shrinking it by that much. */
	private static void insert(final NonNullList<ItemStack> items, final ItemStack stack) {
		for (final ItemStack stored : items) {
			if (stack.isEmpty()) {
				return;
			}
			if (!stored.isEmpty() && ItemStack.isSameItemSameComponents(stored, stack)) {
				final int moved = Math.min(stack.getCount(), stored.getMaxStackSize() - stored.getCount());
				if (moved > 0) {
					stored.grow(moved);
					stack.shrink(moved);
				}
			}
		}
		for (int i = 0; i < items.size() && !stack.isEmpty(); i++) {
			if (items.get(i).isEmpty()) {
				items.set(i, stack.split(stack.getMaxStackSize()));
			}
		}
	}

	private static int lastFilled(final NonNullList<ItemStack> items) {
		for (int i = items.size() - 1; i >= 0; i--) {
			if (!items.get(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(final ItemStack itemStack) {
		return Optional.of(new ToolBeltTooltip(itemStack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)));
	}

	/** Copied from {@code BundleItem.onDestroyed}: a burnt or despawned belt drops what it held. */
	@Override
	public void onDestroyed(final ItemEntity entity) {
		final ItemContainerContents contents = entity.getItem().get(DataComponents.CONTAINER);
		if (contents != null) {
			entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
			ItemUtils.onContainerDestroyed(entity, contents.nonEmptyItemCopyStream());
		}
	}

	@Override
	public boolean canFitInsideContainerItems() {
		return false;
	}

	static void playRemoveOneSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}

	static void playInsertSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}

	static void playInsertFailSound(final Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
	}

	private static void broadcastChangesOnContainerMenu(final Player player) {
		final AbstractContainerMenu containerMenu = player.containerMenu;
		if (containerMenu != null) {
			containerMenu.slotsChanged(player.getInventory());
		}
	}
}
