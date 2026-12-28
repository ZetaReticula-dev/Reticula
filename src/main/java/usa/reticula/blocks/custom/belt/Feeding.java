package usa.reticula.blocks.custom.belt;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Puts things into whatever comes next: another belt, a splitter, or anything that holds items, from any mod. */
final class Feeding {
	/** Splitters in a circle would pass things on forever. */
	private static final int MOST_SPLITTERS = 5;

	private Feeding() {
	}

	/**
	 * All of it, or nothing.
	 *
	 * @param way    where it's going
	 * @param over   how far onto the next belt it already is, if that goes on in line
	 * @param really false to only ask
	 */
	static boolean give(final ServerLevel level, final BlockPos to, final Direction way, final ItemStack stack, final double over, final boolean really) {
		return give(level, to, way, stack, over, really, 0);
	}

	static boolean give(final ServerLevel level, final BlockPos to, final Direction way, final ItemStack stack, final double over, final boolean really,
			final int splitters) {
		if (!level.isLoaded(to)) {
			return false;
		}
		final BlockState state = level.getBlockState(to);
		if (state.getBlock() instanceof BeltBlock) {
			return onBelt(level, to, state, way, stack, over, really);
		}
		if (level.getBlockEntity(to) instanceof SplitterBlockEntity splitter) {
			return splitters < MOST_SPLITTERS && splitter.pass(level, way, stack, over, really, splitters + 1);
		}
		final Storage<ItemVariant> storage = ItemStorage.SIDED.find(level, to, way.getOpposite());
		if (storage == null || !storage.supportsInsertion()) {
			return false;
		}
		try (Transaction transaction = Transaction.openOuter()) {
			final boolean fits = storage.insert(ItemVariant.of(stack), stack.getCount(), transaction) == stack.getCount();
			if (fits && really) {
				transaction.commit();
			}
			return fits;
		}
	}

	private static boolean onBelt(final ServerLevel level, final BlockPos to, final BlockState state, final Direction way, final ItemStack stack, final double over,
			final boolean really) {
		final BeltBlockEntity belt = way == state.getValue(BeltBlock.FACING).getOpposite() ? null : BeltBlock.belt(level, to, state);
		if (belt == null) {
			return false;
		}
		final boolean inLine = way == state.getValue(BeltBlock.FACING) && state.getValue(BeltBlock.PART) == BeltBlock.Part.START;
		final double at = inLine ? over : BeltBlock.middle(level, to, state);
		return really ? belt.put(stack.copy(), at) : belt.hasRoom(at);
	}

	/** What a hopper below it could take, because that's where every machine lets go of what it made. */
	static @Nullable Storage<ItemVariant> source(final ServerLevel level, final BlockPos from) {
		final Storage<ItemVariant> storage = level.isLoaded(from) ? ItemStorage.SIDED.find(level, from, Direction.DOWN) : null;
		return storage != null && storage.supportsExtraction() ? storage : null;
	}
}
