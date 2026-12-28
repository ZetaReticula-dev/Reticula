package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Opens {@link ToolBenchMenu}. Extends {@link CraftingTableBlock} only for its open-menu-on-use behavior (same trick as
 * {@link ReticulaCraftingTableBlock}); the crafting grid itself is never used. The shape follows the model
 * (models/block/tool_bench.json): a 4-px slab top on four 4x12x4 legs, for both the outline and collision.
 */
public class ToolBenchBlock extends CraftingTableBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.reticula.tool_bench");
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 4.0, 12.0, 4.0),
			Block.box(12.0, 0.0, 0.0, 16.0, 12.0, 4.0),
			Block.box(0.0, 0.0, 12.0, 4.0, 12.0, 16.0),
			Block.box(12.0, 0.0, 12.0, 16.0, 12.0, 16.0));

	public ToolBenchBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new SimpleMenuProvider(
				(containerId, inventory, player) -> new ToolBenchMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
				CONTAINER_TITLE);
	}
}
