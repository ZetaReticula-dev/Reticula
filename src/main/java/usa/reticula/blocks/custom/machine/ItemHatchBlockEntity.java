package usa.reticula.blocks.custom.machine;

import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.stream.IntStream;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Two rows: the upper one goes into the machine, and what it made ends up in the lower one. Hoppers can only fill the upper and empty the lower. */
public final class ItemHatchBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	private static final int ROW = 9;
	private static final int SIZE = 2 * ROW;
	private static final int[] SLOTS = IntStream.range(0, SIZE).toArray();
	private static final Component TITLE = Component.translatable("container.reticula.item_hatch");

	private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

	public ItemHatchBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.ITEM_HATCH, pos, state);
	}

	/** How many of these are waiting to go in. */
	int count(final HolderSet<Item> wanted) {
		int count = 0;
		for (int slot = 0; slot < ROW; slot++) {
			final ItemStack stack = this.items.get(slot);
			if (wanted.contains(stack.typeHolder())) {
				count += stack.getCount();
			}
		}
		return count;
	}

	/** @return how many it took, up to {@code most} */
	int take(final HolderSet<Item> wanted, final int most) {
		int left = most;
		for (int slot = 0; slot < ROW && left > 0; slot++) {
			final ItemStack stack = this.items.get(slot);
			if (!stack.isEmpty() && wanted.contains(stack.typeHolder())) {
				final int taken = Math.min(left, stack.getCount());
				stack.shrink(taken);
				left -= taken;
			}
		}
		if (left < most) {
			this.setChanged();
		}
		return most - left;
	}

	boolean hasInput() {
		return this.items.subList(0, ROW).stream().anyMatch(stack -> !stack.isEmpty());
	}

	/** What's in the lower row, to try out whether something still fits. */
	ItemStack[] outputs() {
		return this.items.subList(ROW, SIZE).stream().map(ItemStack::copy).toArray(ItemStack[]::new);
	}

	void setOutputs(final ItemStack[] outputs) {
		for (int i = 0; i < ROW; i++) {
			this.items.set(ROW + i, outputs[i]);
		}
		this.setChanged();
	}

	@Override
	protected Component getDefaultName() {
		return TITLE;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return this.items;
	}

	@Override
	protected void setItems(final NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	public int getContainerSize() {
		return SIZE;
	}

	@Override
	protected AbstractContainerMenu createMenu(final int id, final Inventory inventory) {
		return new ChestMenu(MenuType.GENERIC_9x2, id, inventory, this, 2);
	}

	@Override
	public int[] getSlotsForFace(final Direction side) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction side) {
		return slot < ROW;
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction side) {
		return slot >= ROW;
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
	}
}
