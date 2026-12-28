package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Vanilla {@link net.minecraft.world.level.block.SlabBlock} turned on its side: {@code FACING} is the half of the block the
 * slab occupies (instead of {@code TYPE=top/bottom}) and {@code DOUBLE} replaces {@code TYPE=double}. Placement, merging,
 * waterlogging and pathfinding otherwise mirror {@code SlabBlock} line-for-line, just on the horizontal axis.
 */
public class VerticalSlabBlock extends Block implements SimpleWaterloggedBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty DOUBLE = BooleanProperty.create("double");
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final VoxelShape SHAPE_NORTH = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0);
	private static final VoxelShape SHAPE_SOUTH = Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
	private static final VoxelShape SHAPE_WEST = Block.box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0);
	private static final VoxelShape SHAPE_EAST = Block.box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0);

	public VerticalSlabBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(DOUBLE, false).setValue(WATERLOGGED, false));
	}

	@Override
	protected boolean useShapeForLightOcclusion(final BlockState state) {
		return !state.getValue(DOUBLE);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, DOUBLE, WATERLOGGED);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		if (state.getValue(DOUBLE)) {
			return Shapes.block();
		}
		return switch (state.getValue(FACING)) {
			case SOUTH -> SHAPE_SOUTH;
			case WEST -> SHAPE_WEST;
			case EAST -> SHAPE_EAST;
			default -> SHAPE_NORTH;
		};
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockPos pos = context.getClickedPos();
		final BlockState replacedBlockState = context.getLevel().getBlockState(pos);
		if (replacedBlockState.is(this)) {
			return replacedBlockState.setValue(DOUBLE, true).setValue(WATERLOGGED, false);
		}

		final FluidState replacedFluidState = context.getLevel().getFluidState(pos);
		final Direction clickedFace = context.getClickedFace();
		final Direction facing = clickedFace.getAxis().isHorizontal()
				? clickedFace.getOpposite()
				: nearestHorizontalHalf(context.getClickLocation(), pos, context.getHorizontalDirection());
		return this.defaultBlockState().setValue(FACING, facing).setValue(WATERLOGGED, replacedFluidState.is(Fluids.WATER));
	}

	/** Clicking a top/bottom face has no "side" to hug, so pick whichever half the cursor landed in. */
	private static Direction nearestHorizontalHalf(final Vec3 clickLocation, final BlockPos pos, final Direction fallback) {
		final double dx = clickLocation.x - pos.getX() - 0.5;
		final double dz = clickLocation.z - pos.getZ() - 0.5;
		if (Math.abs(dx) < 1.0E-4 && Math.abs(dz) < 1.0E-4) {
			return fallback;
		}
		if (Math.abs(dx) > Math.abs(dz)) {
			return dx > 0 ? Direction.EAST : Direction.WEST;
		}
		return dz > 0 ? Direction.SOUTH : Direction.NORTH;
	}

	@Override
	protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
		final ItemStack itemStack = context.getItemInHand();
		if (state.getValue(DOUBLE) || !itemStack.is(this.asItem())) {
			return false;
		} else if (context.replacingClickedOnBlock()) {
			final Direction facing = state.getValue(FACING);
			final Direction clickedFace = context.getClickedFace();
			if (clickedFace == facing.getOpposite()) {
				return true;
			}
			if (clickedFace.getAxis().isVertical()) {
				final Vec3 click = context.getClickLocation();
				final BlockPos pos = context.getClickedPos();
				final double offset = facing.getAxis() == Direction.Axis.X ? click.x - pos.getX() - 0.5 : click.z - pos.getZ() - 0.5;
				return offset * facing.getAxisDirection().getStep() < 0;
			}
			return false;
		} else {
			return true;
		}
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		return !state.getValue(DOUBLE) && SimpleWaterloggedBlock.super.placeLiquid(level, pos, state, fluidState);
	}

	@Override
	public boolean canPlaceLiquid(final @Nullable LivingEntity user, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		return !state.getValue(DOUBLE) && SimpleWaterloggedBlock.super.canPlaceLiquid(user, level, pos, state, fluidState);
	}

	@Override
	protected BlockState updateShape(
			final BlockState state,
			final LevelReader level,
			final ScheduledTickAccess ticks,
			final BlockPos pos,
			final Direction directionToNeighbour,
			final BlockPos neighbourPos,
			final BlockState neighbourState,
			final RandomSource random) {
		if (state.getValue(WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return switch (type) {
			case WATER -> state.getFluidState().is(FluidTags.WATER);
			default -> false;
		};
	}
}
