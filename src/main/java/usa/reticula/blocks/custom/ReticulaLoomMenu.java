package usa.reticula.blocks.custom;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.level.block.Block;

/**
 * {@link LoomMenu#stillValid} hardcodes {@code Blocks.LOOM}, which closes the menu at once on our per-wood looms.
 * Same fix as {@link ReticulaCraftingMenu}: check the block that opened it instead.
 */
public class ReticulaLoomMenu extends LoomMenu {
	private final ContainerLevelAccess access;
	private final Block block;

	public ReticulaLoomMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access, final Block block) {
		super(containerId, inventory, access);
		this.access = access;
		this.block = block;
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, this.block);
	}
}
