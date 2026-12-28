package usa.reticula.blocks.custom;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

/**
 * A {@link ChairBlock} whose backrest runs up into the block above, so the chair takes up two blocks of height.
 * Its seat is raised to 12/16 (vs 8/16) and the backrest stops 4 pixels short of the top of the upper block.
 * The two halves, placement, breaking and drops are copied from vanilla's {@code DoorBlock}: the upper half is placed
 * by {@link #setPlacedBy}, each half removes itself when the other goes ({@link #updateShape}), only the lower half has
 * a loot entry, and {@link #playerWillDestroy} copies {@code DoublePlantBlock.preventDropFromBottomPart} (protected
 * there, so not callable from here) so breaking the top in creative doesn't drop the chair. Unlike a door the lower half
 * doesn't need a sturdy floor, matching the one-block chair. Clicking either half sits you on the lower half's seat.
 */
public class TallChairBlock extends ChairBlock {
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	private static final Map<Direction, VoxelShape> LOWER_SHAPES = Shapes.rotateHorizontal(Shapes.or(
			Block.box(1.0, 0.0, 1.0, 3.0, 10.0, 3.0),
			Block.box(13.0, 0.0, 1.0, 15.0, 10.0, 3.0),
			Block.box(13.0, 0.0, 13.0, 15.0, 10.0, 15.0),
			Block.box(1.0, 0.0, 13.0, 3.0, 10.0, 15.0),
			Block.box(0.0, 10.0, 0.0, 16.0, 12.0, 16.0),
			Block.box(0.0, 12.0, 14.0, 16.0, 16.0, 16.0)));
	private static final Map<Direction, VoxelShape> UPPER_SHAPES = Shapes.rotateHorizontal(Block.box(0.0, 0.0, 14.0, 16.0, 12.0, 16.0));

	public TallChairBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
	}

	@Override
	protected double getSeatHeight() {
		return 12.0 / 16.0;
	}

	@Override
	protected BlockPos getSeatPos(final BlockState state, final BlockPos pos) {
		return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPES.get(state.getValue(FACING)) : LOWER_SHAPES.get(state.getValue(FACING));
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
		final DoubleBlockHalf half = state.getValue(HALF);
		if (directionToNeighbour.getAxis() != Direction.Axis.Y || half == DoubleBlockHalf.LOWER != (directionToNeighbour == Direction.UP)) {
			return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		}

		return neighbourState.is(this) && neighbourState.getValue(HALF) != half
				? state
				: Blocks.AIR.defaultBlockState();
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER || level.getBlockState(pos.below()).is(this);
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (!level.isClientSide() && (player.preventsBlockDrops() || !player.hasCorrectToolForDrops(state)) && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			final BlockPos bottomPos = pos.below();
			final BlockState bottomState = level.getBlockState(bottomPos);
			if (bottomState.is(this) && bottomState.getValue(HALF) == DoubleBlockHalf.LOWER) {
				final BlockState replacement = bottomState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
				level.setBlock(bottomPos, replacement, 35);
				level.levelEvent(player, 2001, bottomPos, Block.getId(bottomState));
			}
		}

		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockPos pos = context.getClickedPos();
		final Level level = context.getLevel();
		if (pos.getY() < level.getMaxY() && level.getBlockState(pos.above()).canBeReplaced(context)) {
			return this.defaultBlockState()
					.setValue(FACING, context.getHorizontalDirection().getOpposite())
					.setValue(HALF, DoubleBlockHalf.LOWER);
		}

		return null;
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack itemStack) {
		level.setBlockAndUpdate(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER));
	}

	@Override
	protected long getSeed(final BlockState state, final BlockPos pos) {
		return Mth.getSeed(pos.getX(), pos.below(state.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1).getY(), pos.getZ());
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HALF);
	}
}
