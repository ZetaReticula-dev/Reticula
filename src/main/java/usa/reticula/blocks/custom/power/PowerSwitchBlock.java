package usa.reticula.blocks.custom.power;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/** Cuts a cable by hand or with redstone. A signal switches it off, like a valve, so that it's on when nothing is hooked up. */
public final class PowerSwitchBlock extends PowerCutBlock {
	/** Whether it's getting a redstone signal. */
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public PowerSwitchBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(ON, true).setValue(POWERED, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(POWERED);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final boolean signal = context.getLevel().hasNeighborSignal(context.getClickedPos());
		return super.getStateForPlacement(context).setValue(ON, !signal).setValue(POWERED, signal);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide()) {
			turn(state.cycle(ON), level, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation,
			final boolean movedByPiston) {
		final boolean signal = level.hasNeighborSignal(pos);
		if (level.isClientSide() || signal == state.getValue(POWERED)) {
			return;
		}
		final BlockState next = state.setValue(POWERED, signal);
		if (state.getValue(ON) == signal) {
			turn(next.setValue(ON, !signal), level, pos);
		} else {
			level.setBlock(pos, next, Block.UPDATE_CLIENTS);
		}
	}
}
