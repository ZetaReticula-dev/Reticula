package usa.reticula.blocks.custom;

import net.minecraft.util.Prediction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.menus.ReticulaMenus;

import static usa.reticula.blocks.custom.TableClothBlockEntity.*;

/**
 * The shop screen. Everyone sees each offer's goods and price and can press Buy; only the owner gets the stock and
 * earnings slots (inactive and unpickable for anyone else, enforced here on the server) and can edit the goods/price
 * templates. Buying moves items entirely inside {@link #clickMenuButton}, so a customer never touches the stock.
 */
public class TableClothMenu extends AbstractContainerMenu {
	public static final int SLOT_X_SELL = 8;
	public static final int SLOT_X_PRICE = 36;
	public static final int SLOT_X_STOCK_A = 108;
	public static final int SLOT_X_STOCK_B = 126;
	public static final int SLOT_X_EARNINGS = 152;
	public static final int ROW_Y = 20;
	public static final int ROW_PITCH = 21;
	public static final int INVENTORY_Y = 126;
	private static final int PLAYER_INVENTORY_SLOTS = 36;

	private final Container container;
	private final ContainerLevelAccess access;
	private final DataSlot owner = DataSlot.standalone();

	public TableClothMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(SIZE), ContainerLevelAccess.NULL);
	}

	public TableClothMenu(final int containerId, final Inventory inventory, final TableClothBlockEntity shop, final boolean isOwner) {
		this(containerId, inventory, shop.container(), ContainerLevelAccess.create(shop.getLevel(), shop.getBlockPos()));
		this.owner.set(isOwner ? 1 : 0);
	}

	private TableClothMenu(final int containerId, final Inventory inventory, final Container container, final ContainerLevelAccess access) {
		super(ReticulaMenus.TABLE_CLOTH, containerId);
		this.container = container;
		this.access = access;
		checkContainerSize(container, SIZE);
		for (int offer = 0; offer < OFFERS; offer++) {
			final int base = offer * SLOTS_PER_OFFER;
			final int y = ROW_Y + offer * ROW_PITCH;
			this.addSlot(new TemplateSlot(container, base + SELL, SLOT_X_SELL, y));
			this.addSlot(new TemplateSlot(container, base + PRICE, SLOT_X_PRICE, y));
			this.addSlot(new StockSlot(container, base + STOCK_A, SLOT_X_STOCK_A, y, base + SELL));
			this.addSlot(new StockSlot(container, base + STOCK_B, SLOT_X_STOCK_B, y, base + SELL));
			this.addSlot(new EarningsSlot(container, base + EARNINGS, SLOT_X_EARNINGS, y));
		}
		this.addStandardInventorySlots(inventory, 8, INVENTORY_Y);
		this.addDataSlot(this.owner);
	}

	public boolean isOwner() {
		return this.owner.get() == 1;
	}

	public ItemStack sellItem(final int offer) {
		return this.container.getItem(offer * SLOTS_PER_OFFER + SELL);
	}

	public ItemStack priceItem(final int offer) {
		return this.container.getItem(offer * SLOTS_PER_OFFER + PRICE);
	}

	public int stockOf(final int offer) {
		final ItemStack sell = this.sellItem(offer);
		if (sell.isEmpty()) {
			return 0;
		}
		int total = 0;
		for (final int slot : new int[] {STOCK_A, STOCK_B}) {
			final ItemStack stack = this.container.getItem(offer * SLOTS_PER_OFFER + slot);
			if (ItemStack.isSameItemSameComponents(stack, sell)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	/** Whether the customer's main inventory (not armour or offhand) holds the offer's price. */
	public boolean canAfford(final Inventory inventory, final int offer) {
		final ItemStack price = this.priceItem(offer);
		return !price.isEmpty() && countMatching(inventory, price) >= price.getCount();
	}

	public boolean isForSale(final int offer) {
		final ItemStack sell = this.sellItem(offer);
		final ItemStack price = this.priceItem(offer);
		return !sell.isEmpty() && !price.isEmpty() && this.stockOf(offer) >= sell.getCount() && this.hasEarningsRoom(offer, price);
	}

	private boolean hasEarningsRoom(final int offer, final ItemStack price) {
		final ItemStack earnings = this.container.getItem(offer * SLOTS_PER_OFFER + EARNINGS);
		return earnings.isEmpty()
				|| ItemStack.isSameItemSameComponents(earnings, price) && earnings.getCount() + price.getCount() <= earnings.getMaxStackSize();
	}

	private static int countMatching(final Inventory inventory, final ItemStack template) {
		int total = 0;
		for (int i = 0; i < PLAYER_INVENTORY_SLOTS; i++) {
			final ItemStack stack = inventory.getItem(i);
			if (ItemStack.isSameItemSameComponents(stack, template)) {
				total += stack.getCount();
			}
		}
		return total;
	}

	private static boolean isTemplate(final int slotIndex) {
		return slotIndex >= 0 && slotIndex < SIZE && slotIndex % SLOTS_PER_OFFER <= PRICE;
	}

	/** The one server-side purchase: checks everything first, then swaps price for goods in a single step. */
	@Override
	public boolean clickMenuButton(final Player player, final int offer) {
		if (!(player instanceof final ServerPlayer serverPlayer) || offer < 0 || offer >= OFFERS || this.isOwner()) {
			return false;
		}
		final ItemStack sell = this.sellItem(offer);
		final ItemStack price = this.priceItem(offer);
		if (!this.isForSale(offer) || countMatching(serverPlayer.getInventory(), price) < price.getCount()) {
			return false;
		}

		int toTake = price.getCount();
		for (int i = 0; i < PLAYER_INVENTORY_SLOTS && toTake > 0; i++) {
			final ItemStack stack = serverPlayer.getInventory().getItem(i);
			if (ItemStack.isSameItemSameComponents(stack, price)) {
				final int taken = Math.min(toTake, stack.getCount());
				stack.shrink(taken);
				toTake -= taken;
			}
		}

		final int base = offer * SLOTS_PER_OFFER;
		final ItemStack earnings = this.container.getItem(base + EARNINGS);
		if (earnings.isEmpty()) {
			this.container.setItem(base + EARNINGS, price.copy());
		} else {
			earnings.grow(price.getCount());
			this.container.setChanged();
		}

		int toRemove = sell.getCount();
		for (final int slot : new int[] {STOCK_A, STOCK_B}) {
			final ItemStack stock = this.container.getItem(base + slot);
			if (toRemove > 0 && ItemStack.isSameItemSameComponents(stock, sell)) {
				final int removed = Math.min(toRemove, stock.getCount());
				stock.shrink(removed);
				toRemove -= removed;
			}
		}
		this.container.setChanged();

		serverPlayer.getInventory().placeItemBackInInventory(sell.copy(), Prediction.SERVER_ONLY);
		serverPlayer.containerMenu.broadcastChanges();
		return true;
	}

	@Override
	public void clicked(final int slotIndex, final int buttonNum, final ContainerInput containerInput, final Player player) {
		if (isTemplate(slotIndex)) {
			if (this.isOwner() && containerInput == ContainerInput.PICKUP) {
				this.editTemplate(slotIndex, buttonNum);
			}
			return;
		}
		super.clicked(slotIndex, buttonNum, containerInput, player);
	}

	/**
	 * Templates are never real items: with an item on the cursor, left sets it at the cursor's count and right sets one
	 * (or adds one when it is already that item); with an empty cursor, left clears it and right takes one off.
	 */
	private void editTemplate(final int slotIndex, final int buttonNum) {
		final ItemStack carried = this.getCarried();
		final ItemStack current = this.container.getItem(slotIndex);
		if (carried.isEmpty()) {
			if (buttonNum == 1 && current.getCount() > 1) {
				this.container.setItem(slotIndex, current.copyWithCount(current.getCount() - 1));
			} else {
				this.container.setItem(slotIndex, ItemStack.EMPTY);
			}
		} else if (buttonNum == 1) {
			final int count = ItemStack.isSameItemSameComponents(current, carried) ? Math.min(current.getCount() + 1, carried.getMaxStackSize()) : 1;
			this.container.setItem(slotIndex, carried.copyWithCount(count));
		} else {
			this.container.setItem(slotIndex, carried.copyWithCount(carried.getCount()));
		}
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, ReticulaBlocks.TABLE_CLOTH);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		if (!this.isOwner() || isTemplate(slotIndex)) {
			return clicked;
		}
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			if (slotIndex < SIZE) {
				if (!this.moveItemStackTo(stack, SIZE, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, SIZE, false)) {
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

	/** Shows the offer to everyone; only {@link #clicked} edits it. */
	private static final class TemplateSlot extends Slot {
		TemplateSlot(final Container container, final int index, final int x, final int y) {
			super(container, index, x, y, Slot.Section.CONTAINER);
		}

		@Override
		public boolean mayPlace(final ItemStack stack) {
			return false;
		}

		@Override
		public boolean mayPickup(final Player player) {
			return false;
		}
	}

	private final class StockSlot extends Slot {
		private final int sellIndex;

		StockSlot(final Container container, final int index, final int x, final int y, final int sellIndex) {
			super(container, index, x, y, Slot.Section.CONTAINER);
			this.sellIndex = sellIndex;
		}

		@Override
		public boolean isActive() {
			return TableClothMenu.this.isOwner();
		}

		@Override
		public boolean mayPlace(final ItemStack stack) {
			return TableClothMenu.this.isOwner() && ItemStack.isSameItemSameComponents(stack, this.container.getItem(this.sellIndex));
		}

		@Override
		public boolean mayPickup(final Player player) {
			return TableClothMenu.this.isOwner();
		}
	}

	private final class EarningsSlot extends Slot {
		EarningsSlot(final Container container, final int index, final int x, final int y) {
			super(container, index, x, y, Slot.Section.CONTAINER);
		}

		@Override
		public boolean isActive() {
			return TableClothMenu.this.isOwner();
		}

		@Override
		public boolean mayPlace(final ItemStack stack) {
			return false;
		}

		@Override
		public boolean mayPickup(final Player player) {
			return TableClothMenu.this.isOwner();
		}
	}
}
