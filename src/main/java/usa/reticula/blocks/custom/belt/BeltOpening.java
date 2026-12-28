package usa.reticula.blocks.custom.belt;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;

/** A place on a belt, as hoppers see it: an empty slot that only things from above fit into. */
final class BeltOpening extends SimpleContainer implements WorldlyContainer {
	private static final int[] FROM_ABOVE = {0};
	private static final int[] NOTHING = {};

	private final BeltBlockEntity belt;
	private final double at;

	BeltOpening(final BeltBlockEntity belt, final double at) {
		super(1);
		this.belt = belt;
		this.at = at;
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		if (!stack.isEmpty()) {
			this.belt.putOrDrop(stack.copy(), this.at);
		}
	}

	@Override
	public int[] getSlotsForFace(final Direction side) {
		return side == Direction.UP ? FROM_ABOVE : NOTHING;
	}

	@Override
	public boolean canPlaceItemThroughFace(final int slot, final ItemStack stack, final @Nullable Direction side) {
		return side == Direction.UP && this.belt.hasRoom(this.at);
	}

	@Override
	public boolean canTakeItemThroughFace(final int slot, final ItemStack stack, final Direction side) {
		return false;
	}
}
