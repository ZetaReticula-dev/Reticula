package usa.reticula.blocks.custom.pipes;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;

/** Shuts off a line, by hand or with redstone. A signal closes it, so that it's open when nothing is hooked up. */
public final class ValveBlock extends RotatedPillarBlock implements FluidPart {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public ValveBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(OPEN, true).setValue(POWERED, false));
	}

	@Override
	public boolean passesFluid(final BlockState state) {
		return state.getValue(OPEN);
	}

	@Override
	public boolean joinsPipe(final BlockState state, final Direction side) {
		return side.getAxis() == state.getValue(AXIS);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(OPEN, POWERED);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final boolean signal = context.getLevel().hasNeighborSignal(context.getClickedPos());
		return this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis()).setValue(OPEN, !signal).setValue(POWERED, signal);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide()) {
			this.turn(state.cycle(OPEN), level, pos);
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
		if (state.getValue(OPEN) == signal) {
			this.turn(next.setValue(OPEN, !signal), level, pos);
		} else {
			level.setBlock(pos, next, Block.UPDATE_CLIENTS);
		}
	}

	private void turn(final BlockState next, final Level level, final BlockPos pos) {
		level.setBlock(pos, next, Block.UPDATE_CLIENTS);
		level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, next.getValue(OPEN) ? 0.9F : 0.6F);
	}
}
