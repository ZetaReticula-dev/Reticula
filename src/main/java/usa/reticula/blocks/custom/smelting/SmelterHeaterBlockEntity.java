package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * The bloomery's fuel lives here, in one slot, so a heater works (and can be loaded) on its own. The control block
 * above shows this slot as its own fuel slot ({@code SmelterControlBlockEntity} delegates to it), which keeps the two
 * screens in sync. Burning follows {@code AbstractFurnaceBlockEntity}: fuel is only lit when the control block has
 * something to melt ({@link #ignite}), but once lit it burns down every tick whatever happens, and the block stays
 * {@link SmelterHeaterBlock#LIT} until it runs out. Hoppers may put fuel in from any side and take out only what isn't
 * fuel (the empty bucket a lava bucket leaves), like a furnace's fuel slot.
 */
public class SmelterHeaterBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
	private static final int[] SLOTS = {0};

	private NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
	private int litTime;
	private int litDuration;

	private final ContainerData dataAccess = new ContainerData() {
		@Override
		public int get(final int index) {
			return index == 0 ? SmelterHeaterBlockEntity.this.litTime : SmelterHeaterBlockEntity.this.litDuration;
		}

		@Override
		public void set(final int index, final int value) {
			if (index == 0) {
				SmelterHeaterBlockEntity.this.litTime = value;
			} else {
				SmelterHeaterBlockEntity.this.litDuration = value;
			}
		}

		@Override
		public int getCount() {
			return SmelterHeaterMenu.DATA_SIZE;
		}
	};

	public SmelterHeaterBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.SMELTER_HEATER, pos, state);
	}

	public static void serverTick(final Level level, final BlockPos pos, final BlockState state, final SmelterHeaterBlockEntity be) {
		if (be.litTime > 0) {
			be.litTime--;
			be.setChanged();
		}
		final boolean lit = be.litTime > 0;
		if (state.getValue(SmelterHeaterBlock.LIT) != lit) {
			level.setBlock(pos, state.setValue(SmelterHeaterBlock.LIT, lit), 3);
		}
	}

	public boolean isLit() {
		return this.litTime > 0;
	}

	public int litTime() {
		return this.litTime;
	}

	/** How long the fuel now burning lasts in all, in ticks. */
	public int litDuration() {
		return this.litDuration;
	}

	/** Lights the next fuel item if the fire is out. Returns whether the heater is burning afterwards. */
	public boolean ignite(final ServerLevel level) {
		if (this.litTime > 0) {
			return true;
		}
		final ItemStack stack = this.items.get(0);
		if (stack.isEmpty()) {
			return false;
		}
		final int burnTime = ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(level), 0);
		if (burnTime <= 0) {
			return false;
		}
		final ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
		stack.shrink(1);
		if (stack.isEmpty()) {
			this.items.set(0, remainder != null ? remainder.create() : ItemStack.EMPTY);
		} else if (remainder != null) {
			Containers.dropItemStack(level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), remainder.create());
		}
		this.litTime = burnTime;
		this.litDuration = burnTime;
		this.setChanged();
		return true;
	}

	@Override
	public int getContainerSize() {
		return 1;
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
	public boolean canPlaceItem(final int slot, final ItemStack stack) {
		return this.level != null && SmelterControlBlockEntity.isFuel(this.level, stack);
	}

	@Override
	public int[] getSlotsForFace(final Direction direction) {
		return SLOTS;
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction direction) {
		return this.canPlaceItem(slot, stack);
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction direction) {
		return !stack.has(DataComponents.COOKING_FUEL);
	}

	@Override
	protected Component getDefaultName() {
		return this.getBlockState().getBlock().getName();
	}

	@Override
	protected AbstractContainerMenu createMenu(final int containerId, final Inventory inventory) {
		return new SmelterHeaterMenu(containerId, inventory, this, this.dataAccess);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items = NonNullList.withSize(1, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
		this.litTime = input.getIntOr("LitTime", 0);
		this.litDuration = input.getIntOr("LitDuration", 0);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
		output.putInt("LitTime", this.litTime);
		output.putInt("LitDuration", this.litDuration);
	}
}
