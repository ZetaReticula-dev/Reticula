package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A crafting table that remembers its grid - see {@link CraftingBenchMenu}. Same model and shape as the tool bench
 * (models/block/tool_bench.json): a 4-px slab top on four 4x12x4 legs. Extends {@link CraftingTableBlock} only for its
 * open-menu-on-use behavior.
 */
public class CraftingBenchBlock extends CraftingTableBlock implements EntityBlock {
	private static final Component CONTAINER_TITLE = Component.translatable("container.crafting");
	private static final VoxelShape SHAPE = Shapes.or(
			Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0),
			Block.box(0.0, 0.0, 0.0, 4.0, 12.0, 4.0),
			Block.box(12.0, 0.0, 0.0, 16.0, 12.0, 4.0),
			Block.box(0.0, 0.0, 12.0, 4.0, 12.0, 16.0),
			Block.box(12.0, 0.0, 12.0, 16.0, 12.0, 16.0));

	public CraftingBenchBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CraftingBenchBlockEntity(pos, state);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (level.getBlockEntity(pos) instanceof final CraftingBenchBlockEntity bench && bench.inUse()) {
			return InteractionResult.CONSUME;
		}
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}

	@Override
	protected MenuProvider getMenuProvider(final BlockState state, final Level level, final BlockPos pos) {
		return new SimpleMenuProvider(
				(containerId, inventory, player) -> new CraftingBenchMenu(containerId, inventory, ContainerLevelAccess.create(level, pos)),
				CONTAINER_TITLE);
	}
}
