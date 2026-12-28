package usa.reticula.blocks.custom;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A single piece of fruit hanging directly below whichever leaves block {@link #leaves} points at, once that leaf
 * reaches {@link FloweringLeavesBlock#GROWN} - see FloweringLeavesBlock.randomTick(). No collision, same as a
 * flower; breaking it drops whatever item its own loot table says (see ReticulaBlockLootTableProvider), independent of
 * the leaf's own right-click harvest above - it doesn't touch the leaf's age. If the leaf above is ever removed,
 * this pops off the same way any other unsupported attached block does - see updateShape.
 * <p>
 * Which leaves block this grows under is supplied lazily rather than taken as a plain {@link Block}, so it can
 * point at a field that isn't registered yet when this constructor runs. Register one instance per fruit directly -
 * {@code new HangingFruitBlock(() -> ReticulaBlocks.APPLE_LEAVES, properties)} for HANGING_APPLE today, the same way a
 * future hanging_banana would just point at ReticulaBlocks.BANANA_LEAVES - no subclass needed either way.
 */
public class HangingFruitBlock extends Block {
	private static final VoxelShape SHAPE = Block.column(12.0, 4.0, 16.0);

	private final Supplier<Block> leaves;

	public HangingFruitBlock(final Supplier<Block> leaves, final BlockBehaviour.Properties properties) {
		super(properties);
		this.leaves = leaves;
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return level.getBlockState(pos.above()).is(this.leaves.get());
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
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
		if (directionToNeighbour == Direction.UP && !this.canSurvive(state, level, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}
}
