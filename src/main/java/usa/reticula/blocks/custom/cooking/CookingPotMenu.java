package usa.reticula.blocks.custom.cooking;

import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.menus.ReticulaMenus;

/** The pot's screen: three-by-two ingredient grid, a container slot under the arrow, a take-only output slot, and a slot left of the grid for a bucket or bottle of water. */
public class CookingPotMenu extends AbstractContainerMenu {
	public static final int OUTPUT_X = 124;
	public static final int OUTPUT_Y = 28;
	private static final Identifier EMPTY_WATER_SLOT = Reticula.id("container/slot/water_bucket");
	private final Container pot;
	private final ContainerData data;

	public CookingPotMenu(final int containerId, final Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(CookingPotBlockEntity.SLOT_COUNT), new SimpleContainerData(CookingPotBlockEntity.DATA_COUNT));
	}

	public CookingPotMenu(final int containerId, final Inventory inventory, final Container pot, final ContainerData data) {
		super(ReticulaMenus.COOKING_POT, containerId);
		this.pot = pot;
		this.data = data;
		checkContainerSize(pot, CookingPotBlockEntity.SLOT_COUNT);
		checkContainerDataCount(data, CookingPotBlockEntity.DATA_COUNT);
		pot.startOpen(inventory.player);

		for (int row = 0; row < 2; row++) {
			for (int column = 0; column < 3; column++) {
				this.addSlot(new Slot(pot, row * 3 + column, 30 + column * 18, 17 + row * 18, Slot.Section.CONTAINER));
			}
		}
		this.addSlot(new Slot(pot, CookingPotBlockEntity.CONTAINER_SLOT, 96, 56, Slot.Section.CONTAINER));
		this.addSlot(new Slot(pot, CookingPotBlockEntity.OUTPUT_SLOT, OUTPUT_X, OUTPUT_Y, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return false;
			}
		});
		this.addSlot(new Slot(pot, CookingPotBlockEntity.WATER_SLOT, 8, 17, Slot.Section.CONTAINER) {
			@Override
			public boolean mayPlace(final ItemStack stack) {
				return CookingPotBlockEntity.waterServings(stack) > 0;
			}

			@Override
			public @Nullable Identifier getNoItemIcon() {
				return EMPTY_WATER_SLOT;
			}
		});
		this.addStandardInventorySlots(inventory, 8, 84);
		this.addDataSlots(data);
	}

	public int cookProgress() {
		final int total = this.data.get(CookingPotBlockEntity.DATA_COOK_TIME_TOTAL);
		return total == 0 ? 0 : this.data.get(CookingPotBlockEntity.DATA_COOK_TIME) * 24 / total;
	}

	public int water() {
		return this.data.get(CookingPotBlockEntity.DATA_WATER);
	}

	public boolean isHot() {
		return this.data.get(CookingPotBlockEntity.DATA_HOT) != 0;
	}

	@Override
	public boolean stillValid(final Player player) {
		return this.pot.stillValid(player);
	}

	@Override
	public ItemStack quickMoveStack(final Player player, final int slotIndex) {
		ItemStack clicked = ItemStack.EMPTY;
		final Slot slot = this.slots.get(slotIndex);
		if (slot != null && slot.hasItem()) {
			final ItemStack stack = slot.getItem();
			clicked = stack.copy();
			final int potSlots = CookingPotBlockEntity.SLOT_COUNT;
			if (slotIndex < potSlots) {
				if (!this.moveItemStackTo(stack, potSlots, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else if (CookingPotBlockEntity.waterServings(stack) > 0) {
				if (!this.moveItemStackTo(stack, CookingPotBlockEntity.WATER_SLOT, CookingPotBlockEntity.WATER_SLOT + 1, false)) {
					return ItemStack.EMPTY;
				}
			} else if (stack.is(Items.BOWL) || stack.is(Items.GLASS_BOTTLE)) {
				if (!this.moveItemStackTo(stack, CookingPotBlockEntity.CONTAINER_SLOT, CookingPotBlockEntity.CONTAINER_SLOT + 1, false)
						&& !this.moveItemStackTo(stack, 0, CookingPotBlockEntity.INPUT_SLOTS, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(stack, 0, CookingPotBlockEntity.INPUT_SLOTS, false)) {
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
		this.pot.stopOpen(player);
	}
}
