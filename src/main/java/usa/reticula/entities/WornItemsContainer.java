package usa.reticula.entities;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * A player's worn items as seen by {@code InventoryMenu}'s slots. The menu is built in the {@code Player} constructor,
 * before Fabric loads the player's attachments, and the attachment object is replaced again on respawn, so the slots
 * can't hold the {@link PlayerWornItems} container itself. This looks it up on every call instead.
 */
public final class WornItemsContainer implements Container {
	private final Player player;

	public WornItemsContainer(final Player player) {
		this.player = player;
	}

	private SimpleContainer worn() {
		return PlayerWornItems.of(this.player);
	}

	@Override
	public int getContainerSize() {
		return PlayerWornItems.SIZE;
	}

	@Override
	public boolean isEmpty() {
		return this.worn().isEmpty();
	}

	@Override
	public ItemStack getItem(final int slot) {
		return this.worn().getItem(slot);
	}

	@Override
	public ItemStack removeItem(final int slot, final int count) {
		return this.worn().removeItem(slot, count);
	}

	@Override
	public ItemStack removeItemNoUpdate(final int slot) {
		return this.worn().removeItemNoUpdate(slot);
	}

	@Override
	public void setItem(final int slot, final ItemStack stack) {
		this.worn().setItem(slot, stack);
	}

	@Override
	public void setChanged() {
		this.worn().setChanged();
	}

	@Override
	public boolean stillValid(final Player player) {
		return true;
	}

	@Override
	public void clearContent() {
		this.worn().clearContent();
	}
}
