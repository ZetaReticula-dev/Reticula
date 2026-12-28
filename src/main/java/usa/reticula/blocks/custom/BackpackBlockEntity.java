package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A placed backpack's 27 slots. {@code BaseContainerBlockEntity} already moves them to and from the item's vanilla
 * {@code CONTAINER} component (the one {@code BackpackMenu} reads and writes in hand), so placing and breaking keeps
 * the contents with no conversion. Opens vanilla's {@link ShulkerBoxMenu}, whose slots refuse anything that
 * can't go inside a container item (shulker boxes, other backpacks); {@link #canPlaceItem} applies the same rule to
 * hoppers.
 */
public class BackpackBlockEntity extends BaseContainerBlockEntity {
	public static final int SLOTS = 27;

	private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

	public BackpackBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.BACKPACK, worldPosition, blockState);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.reticula.backpack");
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
		return SLOTS;
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return stack.getItem().canFitInsideContainerItems();
	}

	// Copied from ShulkerBoxBlockEntity: the default spills every slot into the world, but these stay on the dropped item.
	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new ShulkerBoxMenu(containerId, inventory, this);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items, false);
	}
}
