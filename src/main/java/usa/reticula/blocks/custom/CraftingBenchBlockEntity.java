package usa.reticula.blocks.custom;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * The 3x3 grid left on a crafting bench, synced to clients so {@code CraftingBenchRenderer} can draw it. Deliberately not
 * a {@code Container}, so hoppers can't reach in; only {@link CraftingBenchMenu} copies it in and out. Only one menu may
 * be open on a bench at a time, since each menu works on its own copy of the grid.
 */
public class CraftingBenchBlockEntity extends BlockEntity {
	public static final int SIZE = 9;

	private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
	private @Nullable CraftingBenchMenu user;

	public CraftingBenchBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.CRAFTING_BENCH, worldPosition, blockState);
	}

	public List<ItemStack> items() {
		return this.items;
	}

	public void setItems(final List<ItemStack> grid) {
		for (int i = 0; i < SIZE; i++) {
			this.items.set(i, grid.get(i).copy());
		}
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
		}
	}

	public boolean inUse() {
		return this.user != null;
	}

	public void open(final CraftingBenchMenu menu) {
		this.user = menu;
	}

	public void close(final CraftingBenchMenu menu) {
		if (this.user == menu) {
			this.user = null;
		}
	}

	@Override
	public void preRemoveSideEffects(final BlockPos pos, final BlockState state) {
		if (this.level == null) {
			return;
		}
		for (final ItemStack stack : this.items) {
			Containers.dropItemStack(this.level, pos.getX(), pos.getY(), pos.getZ(), stack);
		}
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.items.replaceAll(stack -> ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, this.items);
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, this.items);
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		return this.saveCustomOnly(registries);
	}
}
