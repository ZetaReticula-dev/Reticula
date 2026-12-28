package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A thin wooden lattice standing across the middle of its block. {@link TrellisLoggable} plants can be planted into it,
 * and it can be put behind one that is already growing; either way both end up in the one block.
 */
public class TrellisBlock extends Block {
	/** The direction the lattice runs along. */
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	private static final VoxelShape SHAPE_X = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
	private static final VoxelShape SHAPE_Z = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

	public TrellisBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X));
	}

	public static VoxelShape shape(final Direction.Axis axis) {
		return axis == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return shape(state.getValue(AXIS));
	}

	@Override
	protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
		return TrellisLoggable.isPlantItem(context.getItemInHand()) || super.canBeReplaced(state, context);
	}

	/** Faces the player, or lines up with the trellis below when stacked. On a plant, the plant takes the trellis in. */
	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
		final BlockState below = context.getLevel().getBlockState(context.getClickedPos().below());
		Direction.Axis axis = context.getHorizontalDirection().getClockWise().getAxis();
		if (below.is(this)) {
			axis = below.getValue(AXIS);
		} else if (below.getBlock() instanceof TrellisLoggable && TrellisLoggable.isLogged(below)) {
			axis = below.getValue(TrellisLoggable.TRELLIS).axis();
		}
		return existing.getBlock() instanceof TrellisLoggable
				? existing.setValue(TrellisLoggable.TRELLIS, TrellisLoggable.Trellis.of(axis))
				: defaultBlockState().setValue(AXIS, axis);
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		final boolean quarter = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
		return quarter ? state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X) : state;
	}
}
