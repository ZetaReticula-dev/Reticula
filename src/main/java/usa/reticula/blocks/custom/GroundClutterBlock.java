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
 * Worldgen clutter lying on the ground (twigs, bone piles, molehills): the same carpet-like rules as
 * {@link LooseRockBlock} (needs a sturdy top face under it, pops off when that goes), with the outline shape passed in
 * because each kind has a different size. It has no item; breaking it drops what the loot table names (sticks, bones).
 * Kept apart from {@code LooseRockBlock} so non-stone clutter doesn't count as a rock anywhere that checks the class.
 */
public class GroundClutterBlock extends Block {
	private final VoxelShape shape;

	private final float maxOffset;

	public GroundClutterBlock(final BlockBehaviour.Properties properties, final VoxelShape shape) {
		this(properties, shape, 0.25F);
	}

	public GroundClutterBlock(final BlockBehaviour.Properties properties, final VoxelShape shape, final float maxOffset) {
		super(properties);
		this.shape = shape;
		this.maxOffset = maxOffset;
	}

	// The random XZ offset must not exceed the gap between the model and the block edge, or it pokes into neighbours.
	@Override
	protected float getMaxHorizontalOffset() {
		return this.maxOffset;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shape;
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
