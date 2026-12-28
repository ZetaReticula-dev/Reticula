package usa.reticula.blocks.custom.power;

import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A thin line through the ship that reaches out to whatever it can plug into: cables and pipes. */
public abstract class LineBlock extends PipeBlock {
	protected LineBlock(final float width, final Properties properties) {
		super(width, properties);
		BlockState state = this.stateDefinition.any();
		for (final BooleanProperty side : PROPERTY_BY_DIRECTION.values()) {
			state = state.setValue(side, false);
		}
		this.registerDefaultState(state);
	}

	/** @param direction from this block to the neighbour */
	protected abstract boolean plugsInto(BlockState neighbour, Direction direction);

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	/** @param neighbours what's on each side */
	public BlockState joinedUp(final BlockState state, final Function<Direction, BlockState> neighbours) {
		BlockState joined = state;
		for (final Direction direction : Direction.values()) {
			joined = joined.setValue(PROPERTY_BY_DIRECTION.get(direction), this.plugsInto(neighbours.apply(direction), direction));
		}
		return joined;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.joinedUp(this.defaultBlockState(), direction -> context.getLevel().getBlockState(context.getClickedPos().relative(direction)));
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction direction, final BlockPos neighbourPos, final BlockState neighbour, final RandomSource random) {
		return state.setValue(PROPERTY_BY_DIRECTION.get(direction), this.plugsInto(neighbour, direction));
	}

	// Vanilla's pipe shapes don't turn, but a ship that docks facing another way needs its cables and pipes to.
	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		BlockState turned = state;
		for (final Map.Entry<Direction, BooleanProperty> side : PROPERTY_BY_DIRECTION.entrySet()) {
			turned = turned.setValue(PROPERTY_BY_DIRECTION.get(rotation.rotate(side.getKey())), state.getValue(side.getValue()));
		}
		return turned;
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		BlockState turned = state;
		for (final Map.Entry<Direction, BooleanProperty> side : PROPERTY_BY_DIRECTION.entrySet()) {
			turned = turned.setValue(PROPERTY_BY_DIRECTION.get(mirror.mirror(side.getKey())), state.getValue(side.getValue()));
		}
		return turned;
	}
}
