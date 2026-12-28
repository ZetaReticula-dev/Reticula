package usa.reticula.blocks.custom;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * A pair of window shutters hinged on the left and right edges of the block, built on an open {@link
 * net.minecraft.world.level.block.TrapDoorBlock}'s footprint: {@code FACING} points away from the wall and the panels sit
 * flush against it (same 3px plate a vanilla open trapdoor with that facing occupies). Each 8px leaf opens by swinging 90
 * degrees out from the wall, staying inside this block, and clicking a half of the block toggles only that leaf - the way
 * {@link net.minecraft.world.level.block.DoorBlock} keeps each hinge side's state apart. {@code LEFT}/{@code RIGHT} are
 * as seen looking at the wall from outside. Placement, redstone, waterlogging, sounds and pathfinding mirror {@code
 * TrapDoorBlock}; redstone opens and closes both leaves together, as a trapdoor would.
 */
public class ShutterBlock extends Block implements SimpleWaterloggedBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<Position> LEFT = EnumProperty.create("left", Position.class);
	public static final EnumProperty<Position> RIGHT = EnumProperty.create("right", Position.class);
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final Map<Direction, VoxelShape> LEFT_CLOSED = Shapes.rotateHorizontal(Block.box(8.0, 0.0, 13.0, 16.0, 16.0, 16.0));
	private static final Map<Direction, VoxelShape> LEFT_OPEN = Shapes.rotateHorizontal(Block.box(13.0, 0.0, 8.0, 16.0, 16.0, 16.0));
	private static final Map<Direction, VoxelShape> RIGHT_CLOSED = Shapes.rotateHorizontal(Block.box(0.0, 0.0, 13.0, 8.0, 16.0, 16.0));
	private static final Map<Direction, VoxelShape> RIGHT_OPEN = Shapes.rotateHorizontal(Block.box(0.0, 0.0, 8.0, 3.0, 16.0, 16.0));

	private final BlockSetType type;

	public ShutterBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
		super(properties.sound(type.blockSoundSet()));
		this.type = type;
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH)
				.setValue(LEFT, Position.CLOSED)
				.setValue(RIGHT, Position.CLOSED)
				.setValue(POWERED, false)
				.setValue(WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LEFT, RIGHT, POWERED, WATERLOGGED);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		final Direction facing = state.getValue(FACING);
		final VoxelShape left = (state.getValue(LEFT) == Position.OPEN ? LEFT_OPEN : LEFT_CLOSED).get(facing);
		final VoxelShape right = (state.getValue(RIGHT) == Position.OPEN ? RIGHT_OPEN : RIGHT_CLOSED).get(facing);
		return Shapes.or(left, right);
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return switch (type) {
			case LAND, AIR -> state.getValue(LEFT) == Position.OPEN || state.getValue(RIGHT) == Position.OPEN;
			case WATER -> state.getValue(WATERLOGGED);
		};
	}

	/** The viewer's left, facing the wall from outside, is clockwise of {@code FACING}. */
	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!this.type.canOpenByHand()) {
			return InteractionResult.PASS;
		}

		final Direction clockWise = state.getValue(FACING).getClockWise();
		final Vec3 offset = hitResult.getLocation().subtract(Vec3.atCenterOf(pos));
		final EnumProperty<Position> leaf = offset.x * clockWise.getStepX() + offset.z * clockWise.getStepZ() >= 0.0 ? LEFT : RIGHT;
		final Position to = state.getValue(leaf).toggle();
		level.setBlock(pos, state.setValue(leaf, to), Block.UPDATE_CLIENTS);
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		this.playSound(player, level, pos, to == Position.OPEN);
		return InteractionResult.SUCCESS;
	}

	private void playSound(final @Nullable Player player, final Level level, final BlockPos pos, final boolean opening) {
		level.playSound(player, pos, opening ? this.type.trapdoorOpen() : this.type.trapdoorClose(), SoundSource.BLOCKS, 1.0F,
				level.getRandom().nextFloat() * 0.1F + 0.9F);
		level.gameEvent(player, opening ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
	}

	@Override
	protected void neighborChanged(
			BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation, final boolean movedByPiston) {
		if (!level.isClientSide()) {
			final boolean signal = level.hasNeighborSignal(pos);
			if (signal != state.getValue(POWERED)) {
				final Position target = signal ? Position.OPEN : Position.CLOSED;
				if (state.getValue(LEFT) != target || state.getValue(RIGHT) != target) {
					state = state.setValue(LEFT, target).setValue(RIGHT, target);
					this.playSound(null, level, pos, signal);
				}

				level.setBlock(pos, state.setValue(POWERED, signal), Block.UPDATE_CLIENTS);
				if (state.getValue(WATERLOGGED)) {
					level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
				}
			}
		}
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		BlockState state = this.defaultBlockState();
		final FluidState replacedFluidState = context.getLevel().getFluidState(context.getClickedPos());
		final Direction clickedFace = context.getClickedFace();
		if (!context.replacingClickedOnBlock() && clickedFace.getAxis().isHorizontal()) {
			state = state.setValue(FACING, clickedFace);
		} else {
			state = state.setValue(FACING, context.getHorizontalDirection().getOpposite());
		}

		if (context.getLevel().hasNeighborSignal(context.getClickedPos())) {
			state = state.setValue(LEFT, Position.OPEN).setValue(RIGHT, Position.OPEN).setValue(POWERED, true);
		}

		return state.setValue(WATERLOGGED, replacedFluidState.is(Fluids.WATER));
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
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

	/** Same as {@link net.minecraft.world.level.block.DoorBlock#mirror}: a mirror always flips which side each leaf is on. */
	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		if (mirror == Mirror.NONE) {
			return state;
		}
		final BlockState rotated = state.rotate(mirror.getRotation(state.getValue(FACING)));
		return rotated.setValue(LEFT, state.getValue(RIGHT)).setValue(RIGHT, state.getValue(LEFT));
	}

	public enum Position implements StringRepresentable {
		CLOSED("closed"),
		OPEN("open");

		private final String name;

		Position(final String name) {
			this.name = name;
		}

		public Position toggle() {
			return this == CLOSED ? OPEN : CLOSED;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
