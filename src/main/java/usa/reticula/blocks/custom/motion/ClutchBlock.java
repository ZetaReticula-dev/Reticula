package usa.reticula.blocks.custom.motion;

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

import usa.reticula.blocks.custom.power.PowerCutBlock;

/** Takes two shafts apart, by hand or with redstone. Works like the power switch: a signal lets go. */
public final class ClutchBlock extends RotatedPillarBlock implements MotionPart {
	public static final BooleanProperty ON = PowerCutBlock.ON;
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public ClutchBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(ON, true).setValue(POWERED, false));
	}

	@Override
	public boolean joinsShaft(final BlockState state, final Direction side) {
		return side.getAxis() == state.getValue(AXIS);
	}

	@Override
	public boolean passesMotion(final BlockState state) {
		return state.getValue(ON);
	}

	@Override
	public double inertia() {
		return 1.0;
	}

	@Override
	public double drag() {
		return 0.02;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(ON, POWERED);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final boolean signal = context.getLevel().hasNeighborSignal(context.getClickedPos());
		return this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis()).setValue(ON, !signal).setValue(POWERED, signal);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide()) {
			set(state.cycle(ON), level, pos);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation,
			final boolean movedByPiston) {
		final boolean signal = level.hasNeighborSignal(pos);
		if (!level.isClientSide() && signal != state.getValue(POWERED)) {
			set(state.setValue(POWERED, signal).setValue(ON, !signal), level, pos);
		}
	}

	private static void set(final BlockState next, final Level level, final BlockPos pos) {
		level.setBlock(pos, next, Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, next.getValue(ON) ? 0.8F : 0.5F);
	}
}
