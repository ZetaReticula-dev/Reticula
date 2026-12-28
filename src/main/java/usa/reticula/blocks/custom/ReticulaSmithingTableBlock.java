package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SmithingTableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A per-wood {@link SmithingTableBlock} whose menu stays open on this block - see {@link ReticulaSmithingMenu}. */
public class ReticulaSmithingTableBlock extends SmithingTableBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.upgrade");

	public ReticulaSmithingTableBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new SimpleMenuProvider(
				(containerId, inventory, player) -> new ReticulaSmithingMenu(containerId, inventory, ContainerLevelAccess.create(level, pos), this),
				CONTAINER_TITLE);
	}
}
