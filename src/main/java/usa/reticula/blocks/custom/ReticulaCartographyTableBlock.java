package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CartographyTableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** A per-wood {@link CartographyTableBlock} whose menu stays open on this block - see {@link ReticulaCartographyTableMenu}. */
public class ReticulaCartographyTableBlock extends CartographyTableBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.cartography_table");

	public ReticulaCartographyTableBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new SimpleMenuProvider(
				(containerId, inventory, player) -> new ReticulaCartographyTableMenu(containerId, inventory, ContainerLevelAccess.create(level, pos), this),
				CONTAINER_TITLE);
	}
}
