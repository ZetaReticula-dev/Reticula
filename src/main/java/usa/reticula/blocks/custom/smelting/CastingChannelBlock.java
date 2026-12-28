package usa.reticula.blocks.custom.smelting;

import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A gutter that carries a faucet's pour sideways to several casting tables and basins. It joins every channel beside it
 * by itself and opens a spout in its floor ({@link #DOWN}) over a casting block or another channel. It never holds metal:
 * the faucet above pours straight into the castings the run reaches ({@link ChannelPour}), so nothing can be left behind
 * in it, and the block entity only knows what to draw.
 */
public class CastingChannelBlock extends BaseEntityBlock {
	public static final BooleanProperty NORTH = PipeBlock.NORTH;
	public static final BooleanProperty EAST = PipeBlock.EAST;
	public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
	public static final BooleanProperty WEST = PipeBlock.WEST;
	public static final BooleanProperty DOWN = PipeBlock.DOWN;
	// The models' own boxes, so the outline and collision match what's drawn. The hole in the floor is left out: nothing fits through it.
	private static final VoxelShape CENTER = Shapes.or(
			Block.box(5.0, 4.0, 5.0, 11.0, 6.0, 11.0),
			Block.box(5.0, 6.0, 5.0, 6.0, 9.0, 6.0),
			Block.box(10.0, 6.0, 5.0, 11.0, 9.0, 6.0),
			Block.box(5.0, 6.0, 10.0, 6.0, 9.0, 11.0),
			Block.box(10.0, 6.0, 10.0, 11.0, 9.0, 11.0));
	private static final Map<Direction, VoxelShape> ARMS = Shapes.rotateHorizontal(Shapes.or(
			Block.box(5.0, 4.0, 0.0, 11.0, 6.0, 5.0),
			Block.box(5.0, 6.0, 0.0, 6.0, 9.0, 5.0),
			Block.box(10.0, 6.0, 0.0, 11.0, 9.0, 5.0)));
	private static final Map<Direction, VoxelShape> WALLS = Shapes.rotateHorizontal(Block.box(6.0, 6.0, 5.0, 10.0, 9.0, 6.0));
	private static final VoxelShape SPOUT = Block.box(6.0, 2.0, 6.0, 10.0, 4.0, 10.0);

	private final Function<BlockState, VoxelShape> shapes;

	public CastingChannelBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(NORTH, false)
				.setValue(EAST, false)
				.setValue(SOUTH, false)
				.setValue(WEST, false)
				.setValue(DOWN, false));
		this.shapes = this.getShapeForEachState(state -> {
			VoxelShape shape = state.getValue(DOWN) ? Shapes.or(CENTER, SPOUT) : CENTER;
			for (final Direction direction : Direction.Plane.HORIZONTAL) {
				shape = Shapes.or(shape, (connects(state, direction) ? ARMS : WALLS).get(direction));
			}
			return shape;
		});
	}

	/** Whether the run goes on that way: into the channel beside it, or down through the hole in its floor. */
	public static boolean connects(final BlockState state, final Direction direction) {
		return state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction));
	}

	private static boolean connectsTo(final Direction direction, final BlockState neighbour) {
		return neighbour.getBlock() instanceof CastingChannelBlock || direction == Direction.DOWN && neighbour.getBlock() instanceof CastingBlock;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		for (final Direction direction : Direction.values()) {
			if (direction != Direction.UP) {
				state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction),
						connectsTo(direction, context.getLevel().getBlockState(context.getClickedPos().relative(direction))));
			}
		}
		return state;
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		return directionToNeighbour == Direction.UP ? state
				: state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(directionToNeighbour), connectsTo(directionToNeighbour, neighbourState));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shapes.apply(state);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	// Copied from CrossCollisionBlock, which can't be extended here: this needs BaseEntityBlock.
	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return switch (rotation) {
			case CLOCKWISE_180 -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(EAST, state.getValue(WEST))
					.setValue(SOUTH, state.getValue(NORTH)).setValue(WEST, state.getValue(EAST));
			case COUNTERCLOCKWISE_90 -> state.setValue(NORTH, state.getValue(EAST)).setValue(EAST, state.getValue(SOUTH))
					.setValue(SOUTH, state.getValue(WEST)).setValue(WEST, state.getValue(NORTH));
			case CLOCKWISE_90 -> state.setValue(NORTH, state.getValue(WEST)).setValue(EAST, state.getValue(NORTH))
					.setValue(SOUTH, state.getValue(EAST)).setValue(WEST, state.getValue(SOUTH));
			default -> state;
		};
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return switch (mirror) {
			case LEFT_RIGHT -> state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
			case FRONT_BACK -> state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
			default -> state;
		};
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, DOWN);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CastingChannelBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level instanceof ServerLevel ? createTickerHelper(type, ReticulaBlockEntities.CASTING_CHANNEL, CastingChannelBlockEntity::serverTick) : null;
	}
}
