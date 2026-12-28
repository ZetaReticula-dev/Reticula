package usa.reticula.blocks.custom;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.level.block.Block;

/**
 * {@link CraftingMenu#stillValid} hardcodes a check against {@code Blocks.CRAFTING_TABLE}, which closes the menu
 * immediately for any other crafting table block (e.g. our per-wood variants). This swaps that check for whichever
 * block instance actually opened the menu.
 */
public class ReticulaCraftingMenu extends CraftingMenu {
	private final ContainerLevelAccess access;
	private final Block block;

	public ReticulaCraftingMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access, final Block block) {
		super(containerId, inventory, access);
		this.access = access;
		this.block = block;
	}

	@Override
	public boolean stillValid(final Player player) {
		return stillValid(this.access, player, this.block);
	}
}
