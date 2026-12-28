package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.custom.BarkBasketItem;

/**
 * A placed bark basket's three slots, opened through {@link BarkBasketMenu}. Stored like a chest ({@code Items}), but
 * moved to and from the item as the item's {@code BUNDLE_CONTENTS} rather than vanilla's {@code CONTAINER}, because the
 * held basket is a bundle - so the super class's {@code CONTAINER} write is taken back out in collectImplicitComponents.
 */
public class BarkBasketBlockEntity extends BaseContainerBlockEntity {
	private NonNullList<ItemStack> items = NonNullList.withSize(BarkBasketItem.SLOTS, ItemStack.EMPTY);

	public BarkBasketBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.BARK_BASKET, worldPosition, blockState);
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.reticula.bark_basket");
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
		return BarkBasketItem.SLOTS;
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return BarkBasketItem.canHold(stack);
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new BarkBasketMenu(containerId, inventory, this);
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
		ContainerHelper.saveAllItems(output, this.items);
	}

	// BaseContainerBlockEntity spills its items when removed; here they travel on the dropped item instead.
	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
	}

	@Override
	protected void applyImplicitComponents(final DataComponentGetter components) {
		super.applyImplicitComponents(components);
		final BundleContents contents = components.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
		final ItemStack[] stacks = contents.itemCopies().limit(BarkBasketItem.SLOTS).toArray(ItemStack[]::new);
		for (int i = 0; i < stacks.length; i++) {
			this.items.set(i, stacks[i]);
		}
	}

	@Override
	protected void collectImplicitComponents(final DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		components.set(DataComponents.CONTAINER, null);
		components.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(
				this.items.stream().filter(stack -> !stack.isEmpty()).map(ItemStackTemplate::fromNonEmptyStack).toList()));
	}
}
