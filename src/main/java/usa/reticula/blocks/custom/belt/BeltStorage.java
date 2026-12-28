package usa.reticula.blocks.custom.belt;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.InsertionOnlyStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

/** A place on a belt, as pipes of other mods see it. Nothing lies on the belt before it's certain. */
public final class BeltStorage extends SnapshotParticipant<ItemStack> implements InsertionOnlyStorage<ItemVariant> {
	private final BeltBlockEntity belt;
	private final double at;
	private ItemStack coming = ItemStack.EMPTY;

	public BeltStorage(final BeltBlockEntity belt, final double at) {
		this.belt = belt;
		this.at = at;
	}

	@Override
	public long insert(final ItemVariant what, final long most, final TransactionContext transaction) {
		if (what.isBlank() || most < 1L || !this.coming.isEmpty() || !this.belt.hasRoom(this.at)) {
			return 0L;
		}
		this.updateSnapshots(transaction);
		this.coming = what.toStack();
		return 1L;
	}

	@Override
	protected ItemStack createSnapshot() {
		return this.coming;
	}

	@Override
	protected void readSnapshot(final ItemStack snapshot) {
		this.coming = snapshot;
	}

	@Override
	protected void onFinalCommit() {
		if (!this.coming.isEmpty()) {
			this.belt.putOrDrop(this.coming, this.at);
			this.coming = ItemStack.EMPTY;
		}
	}
}
