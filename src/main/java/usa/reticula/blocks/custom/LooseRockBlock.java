package usa.reticula.blocks.custom;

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
 * A rock or flint pebble lying loose on the ground, the first thing a new player picks up (No Tree Punching
 * Remastered's surface rocks). Broken by hand in one hit; the loot table drops the rock or flint. Copied from vanilla's
 * {@code CarpetBlock} (flat shape, needs something solid under it, pops off when that goes), except it has no
 * collision so players walk over it. A placed loose rock is also a knapping surface (see {@code KnappingEvents}).
 */
public class LooseRockBlock extends Block {
	private static final VoxelShape SHAPE = Block.column(8.0, 0.0, 2.0);

	public LooseRockBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	// The pebble models sit at least 4px in from the edge; 3px of random offset keeps them clear of neighbouring blocks.
	@Override
	protected float getMaxHorizontalOffset() {
		return 3.0F / 16.0F;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		return !state.canSurvive(level, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}
}
