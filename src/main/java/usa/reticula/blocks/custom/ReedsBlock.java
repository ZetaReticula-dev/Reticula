package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;

/**
 * Sugar cane that roots underwater. Growth, shape and the age-15 cycle are copied from {@code SugarCaneBlock}; the
 * survival rule is replaced: the bottom stalk must stand in a water source on {@link #SUPPORTS_REEDS} with at most
 * two blocks of water over the floor, and the column grows until two stalks stick out of the water. Waterlogging is
 * copied from {@code SeaPickleBlock} so the submerged stalks keep their water.
 */
public class ReedsBlock extends Block implements SimpleWaterloggedBlock {
	public static final TagKey<Block> SUPPORTS_REEDS = TagKey.create(Registries.BLOCK, Reticula.id("supports_reeds"));
	public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	/** Whether this is the uppermost stalk, which shows the cattail head; kept in step by updateShape. */
	public static final BooleanProperty TOP = BooleanProperty.create("top");
	private static final int MAX_WATER_DEPTH = 2;
	private static final int STALKS_ABOVE_WATER = 2;
	private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 16.0);

	public ReedsBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(WATERLOGGED, false).setValue(TOP, true));
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(WATERLOGGED, context.getClickedFluidState().isSourceOfType(Fluids.WATER))
				.setValue(TOP, !context.getLevel().getBlockState(context.getClickedPos().above()).is(this));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!state.canSurvive(level, pos)) {
			level.destroyBlock(pos, true);
		}
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		// The water two blocks up is not a neighbour of the bottom stalk, so a change there is only noticed here.
		if (!state.canSurvive(level, pos)) {
			level.destroyBlock(pos, true);
			return;
		}

		final BlockPos above = pos.above();
		final boolean intoWater = level.getBlockState(above).is(Blocks.WATER) && level.getFluidState(above).isSource();
		if (!level.isEmptyBlock(above) && !intoWater) {
			return;
		}

		int height = 1;
		while (level.getBlockState(pos.below(height)).is(this)) {
			height++;
		}

		final BlockPos bottom = pos.below(height - 1);
		if (height < waterDepth(level, bottom) + STALKS_ABOVE_WATER) {
			final int age = state.getValue(AGE);
			if (age == 15) {
				level.setBlockAndUpdate(above, this.defaultBlockState().setValue(WATERLOGGED, intoWater));
				// Re-read: placing the new stalk just cleared this one's TOP through updateShape.
				level.setBlock(pos, level.getBlockState(pos).setValue(AGE, 0), 260);
			} else {
				level.setBlock(pos, state.setValue(AGE, age + 1), 260);
			}
		}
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
			final RandomSource random
	) {
		if (state.getValue(WATERLOGGED)) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}

		if (!state.canSurvive(level, pos)) {
			ticks.scheduleTick(pos, this, 1);
		}

		if (directionToNeighbour == Direction.UP) {
			return state.setValue(TOP, !neighbourState.is(this));
		}

		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		if (level.getBlockState(pos.below()).is(this)) {
			return true;
		}

		return level.getBlockState(pos.below()).is(SUPPORTS_REEDS)
				&& level.getFluidState(pos).isSourceOfType(Fluids.WATER)
				&& !level.getFluidState(pos.above(MAX_WATER_DEPTH)).is(FluidTags.WATER);
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, WATERLOGGED, TOP);
	}

	/** Counts water sources from the bottom stalk up, stopping at the depth limit canSurvive already enforces. */
	private static int waterDepth(final LevelReader level, final BlockPos bottom) {
		int depth = 0;
		while (depth < MAX_WATER_DEPTH && level.getFluidState(bottom.above(depth)).isSourceOfType(Fluids.WATER)) {
			depth++;
		}
		return depth;
	}
}
