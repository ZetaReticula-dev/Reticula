package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.List;
import java.util.stream.IntStream;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

/** Nine slots behind vanilla's dispenser screen. Hoppers only put into input hatches and only take from output hatches. */
public class FurnaceHatchBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	private static final int SIZE = 9;
	private static final int[] SLOTS = IntStream.range(0, SIZE).toArray();

	private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

	public FurnaceHatchBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.FURNACE_HATCH, pos, state);
	}

	private boolean isOutput() {
		return this.getBlockState().getBlock() instanceof final FurnaceHatchBlock hatch && hatch.isOutput();
	}

	/** The live stacks, for the furnace to take ingredients from. Call {@link #setChanged} after shrinking any. */
	public List<ItemStack> stacks() {
		return this.items;
	}

	/** How many of {@code stack} would fit, at most its count. */
	public int roomFor(final ItemStack stack) {
		int room = 0;
		for (final ItemStack held : this.items) {
			if (held.isEmpty()) {
				room += stack.getMaxStackSize();
			} else if (ItemStack.isSameItemSameComponents(held, stack)) {
				room += Math.max(0, held.getMaxStackSize() - held.getCount());
			}
		}
		return Math.min(room, stack.getCount());
	}

	/** Moves as much of {@code stack} in as fits, matching stacks first, shrinking it by that much. */
	public void insert(final ItemStack stack) {
		for (final ItemStack held : this.items) {
			if (!held.isEmpty() && ItemStack.isSameItemSameComponents(held, stack)) {
				final int moved = Math.clamp(held.getMaxStackSize() - held.getCount(), 0, stack.getCount());
				held.grow(moved);
				stack.shrink(moved);
			}
		}
		for (int slot = 0; slot < SIZE && !stack.isEmpty(); slot++) {
			if (this.items.get(slot).isEmpty()) {
				this.items.set(slot, stack.split(stack.getMaxStackSize()));
			}
		}
		this.setChanged();
	}

	@Override
	public int getContainerSize() {
		return SIZE;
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
	public int[] getSlotsForFace(final Direction direction) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction direction) {
		return !this.isOutput();
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction direction) {
		return this.isOutput();
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new DispenserMenu(containerId, inventory, this);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
	}
}
