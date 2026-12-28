package usa.reticula.blocks.custom.belt;

import usa.reticula.blocks.ReticulaBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Remembers which item was chosen, and whose turn it is. Things go right through it, so nothing can ever get lost in it. */
public final class SplitterBlockEntity extends BlockEntity {
	private ItemStack chosen = ItemStack.EMPTY;
	private int next;

	public SplitterBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.SPLITTER, pos, state);
	}

	/** What goes to the side. Nothing if it splits evenly. */
	public ItemStack chosen() {
		return this.chosen;
	}

	public void choose(final ItemStack stack) {
		this.chosen = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
		this.setChanged();
		if (this.level != null) {
			this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
		}
	}

	/** The chosen item goes to the sides and the rest straight on. Without one they take turns, and whoever has no room is left out. */
	boolean pass(final ServerLevel level, final Direction way, final ItemStack stack, final double over, final boolean really, final int splitters) {
		if (way.getAxis().isVertical()) {
			return false;
		}
		final Direction[] ways = this.chosen.isEmpty() ? new Direction[]{way, way.getClockWise(), way.getCounterClockWise()}
				: ItemStack.isSameItem(this.chosen, stack) ? new Direction[]{way.getClockWise(), way.getCounterClockWise()}
				: new Direction[]{way};
		for (int i = 0; i < ways.length; i++) {
			final int turn = (this.next + i) % ways.length;
			if (Feeding.give(level, this.worldPosition.relative(ways[turn]), ways[turn], stack, over, really, splitters)) {
				if (really) {
					this.next = (turn + 1) % ways.length;
					this.setChanged();
				}
				return true;
			}
		}
		return false;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(final HolderGetter.Provider registries) {
		final CompoundTag tag = this.saveCustomOnly(registries);
		// An empty one would count as no news.
		tag.putInt("next", this.next);
		return tag;
	}

	@Override
	protected void saveAdditional(final ValueOutput output) {
		super.saveAdditional(output);
		if (!this.chosen.isEmpty()) {
			output.store("chosen", ItemStack.CODEC, this.chosen);
		}
		output.putInt("next", this.next);
	}

	@Override
	protected void loadAdditional(final ValueInput input) {
		super.loadAdditional(input);
		this.chosen = input.read("chosen", ItemStack.CODEC).orElse(ItemStack.EMPTY);
		this.next = Math.max(0, input.getIntOr("next", 0));
	}
}
