package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Rice grows with its feet in a water source (copied from {@code KelpPlantBlock}: the block is its own water, so it
 * can't be waterlogged or drained). Planted by clicking the pond floor with rice. At full age the stalk sends up a
 * {@link RicePanicleBlock} into the air above the surface, which is what you harvest.
 */
public class RiceCropBlock extends BushBlock implements BonemealableBlock, LiquidBlockContainer {
	public static final int MAX_AGE = 3;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 12.0);

	public RiceCropBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(BlockTags.DIRT) || state.is(BlockTags.SUPPORTS_CROPS) || state.is(BlockTags.SAND);
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return level.getFluidState(pos).isSourceOfType(Fluids.WATER) && super.canSurvive(state, level, pos);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
		return fluid.isSourceOfType(Fluids.WATER) ? this.defaultBlockState() : null;
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		final BlockState result = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		if (!result.isAir()) {
			ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return result;
	}

	@Override
	protected FluidState getFluidState(final BlockState state) {
		return Fluids.WATER.getSource();
	}

	@Override
	public boolean canPlaceLiquid(final @Nullable LivingEntity user, final BlockGetter level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		return false;
	}

	@Override
	public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
		return false;
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (level.getRawBrightness(pos.above(), 0) < 9 || random.nextInt(6) != 0) {
			return;
		}
		final int age = state.getValue(AGE);
		if (age < MAX_AGE) {
			level.setBlock(pos, state.setValue(AGE, age + 1), 2);
		} else if (level.getBlockState(pos.above()).isAir()) {
			level.setBlockAndUpdate(pos.above(), ReticulaBlocks.RICE_PANICLES.defaultBlockState());
		}
	}

	@Override
	public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
		if (state.getValue(AGE) < MAX_AGE) {
			return true;
		}
		final BlockState above = level.getBlockState(pos.above());
		return above.isAir() || above.is(ReticulaBlocks.RICE_PANICLES) && above.getValue(RicePanicleBlock.AGE) < RicePanicleBlock.MAX_AGE;
	}

	@Override
	public boolean isBonemealSuccess(final net.minecraft.world.level.Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
		final int age = state.getValue(AGE);
		if (age < MAX_AGE) {
			level.setBlock(pos, state.setValue(AGE, age + 1), 2);
			return;
		}
		final BlockState above = level.getBlockState(pos.above());
		if (above.isAir()) {
			level.setBlockAndUpdate(pos.above(), ReticulaBlocks.RICE_PANICLES.defaultBlockState());
		} else if (above.is(ReticulaBlocks.RICE_PANICLES) && above.getValue(RicePanicleBlock.AGE) < RicePanicleBlock.MAX_AGE) {
			level.setBlock(pos.above(), above.cycle(RicePanicleBlock.AGE), 2);
		}
	}
}
