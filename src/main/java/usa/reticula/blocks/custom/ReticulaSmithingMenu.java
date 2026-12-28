package usa.reticula.blocks.custom;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * {@link SmithingMenu#isValidBlock} hardcodes {@code Blocks.SMITHING_TABLE}, which closes the menu at once on our
 * per-wood tables. Same fix as {@link ReticulaCraftingMenu}: check the block that opened it instead.
 */
public class ReticulaSmithingMenu extends SmithingMenu {
	private final Block block;

	public ReticulaSmithingMenu(final int containerId, final Inventory inventory, final ContainerLevelAccess access, final Block block) {
		super(containerId, inventory, access);
		this.block = block;
	}

	@Override
	protected boolean isValidBlock(final BlockState state) {
		return state.is(this.block);
	}
}
