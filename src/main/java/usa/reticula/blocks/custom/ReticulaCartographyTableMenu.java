package usa.reticula.blocks.custom;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.Block;

/**
 * {@link CartographyTableMenu#stillValid} hardcodes {@code Blocks.CARTOGRAPHY_TABLE}, which closes the menu at once on
 * our per-wood tables. Same fix as {@link ReticulaCraftingMenu}: check the block that opened it instead.
 */
public class ReticulaCartographyTableMenu extends CartographyTableMenu {
	private final ContainerLevelAccess access;
	private final Block block;

	public ReticulaCartographyTableMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access, final Block block) {
		super(containerId, inventory, access);
		this.access = access;
		this.block = block;
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, this.block);
	}
}
