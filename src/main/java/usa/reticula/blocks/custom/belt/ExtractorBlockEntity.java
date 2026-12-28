package usa.reticula.blocks.custom.belt;

import usa.reticula.blocks.ReticulaBlockEntities;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Never holds anything itself: it only takes out what it can put down right away. */
public final class ExtractorBlockEntity extends BlockEntity {
	/** Five a second, as much as a belt at its normal speed takes. */
	private static final int TICKS_BETWEEN_ITEMS = 4;

	private int ticks;

	public ExtractorBlockEntity(final BlockPos pos, final BlockState state) {
		super(ReticulaBlockEntities.EXTRACTOR, pos, state);
	}

	void tick(final ServerLevel level, final BlockPos pos, final BlockState state) {
		if (++this.ticks % TICKS_BETWEEN_ITEMS != 0 || level.hasNeighborSignal(pos)) {
			return;
		}
		final Direction facing = state.getValue(ExtractorBlock.FACING);
		final Storage<ItemVariant> source = Feeding.source(level, pos.relative(facing.getOpposite()));
		if (source == null) {
			return;
		}
		for (final StorageView<ItemVariant> view : source.nonEmptyViews()) {
			final ItemVariant what = view.getResource();
			final ItemStack stack = what.toStack();
			final Direction way = this.way(level, pos, facing, stack);
			if (way != null && take(source, what)) {
				// It has just said that there's room. If something is wrong with that, at least nothing is lost.
				if (!Feeding.give(level, pos.relative(way), way, stack, 0.0, true)) {
					Block.popResource(level, pos, stack);
				}
				return;
			}
		}
	}

	/** Ahead if that takes it, or else down onto a belt. */
	private @Nullable Direction way(final ServerLevel level, final BlockPos pos, final Direction facing, final ItemStack stack) {
		if (Feeding.give(level, pos.relative(facing), facing, stack, 0.0, false)) {
			return facing;
		}
		final boolean overBelt = level.getBlockState(pos.below()).getBlock() instanceof BeltBlock;
		return overBelt && Feeding.give(level, pos.below(), Direction.DOWN, stack, 0.0, false) ? Direction.DOWN : null;
	}

	private static boolean take(final Storage<ItemVariant> source, final ItemVariant what) {
		try (Transaction transaction = Transaction.openOuter()) {
			final boolean taken = source.extract(what, 1L, transaction) == 1L;
			if (taken) {
				transaction.commit();
			}
			return taken;
		}
	}
}
