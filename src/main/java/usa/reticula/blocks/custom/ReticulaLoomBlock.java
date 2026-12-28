package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LoomBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A per-wood {@link LoomBlock} whose menu stays open on this block - see {@link ReticulaLoomMenu}. */
public class ReticulaLoomBlock extends LoomBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.loom");

	public ReticulaLoomBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new SimpleMenuProvider(
				(containerId, inventory, player) -> new ReticulaLoomMenu(containerId, inventory, ContainerLevelAccess.create(level, pos), this),
				CONTAINER_TITLE);
	}
}
