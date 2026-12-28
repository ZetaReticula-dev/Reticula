package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * A heap of straw, scraps and bark that rots down into {@link LoamBlock} over four stages. Rotting needs damp: it
 * only advances while water touches the heap (or rain falls on it), so a heap left on dry sand just sits there.
 */
public class CompostHeapBlock extends Block {
	public static final int MAX_STAGE = 3;
	public static final IntegerProperty ROT = IntegerProperty.create("rot", 0, MAX_STAGE);

	public CompostHeapBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(ROT, 0));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ROT);
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!isDamp(level, pos) || random.nextInt(4) != 0) {
			return;
		}
		final int rot = state.getValue(ROT);
		if (rot < MAX_STAGE) {
			level.setBlock(pos, state.setValue(ROT, rot + 1), 2);
		} else {
			level.setBlockAndUpdate(pos, ReticulaBlocks.LOAM.defaultBlockState());
		}
	}

	private static boolean isDamp(final ServerLevel level, final BlockPos pos) {
		if (level.isRainingAt(pos.above())) {
			return true;
		}
		for (final Direction direction : Direction.values()) {
			if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
				return true;
			}
		}
		return false;
	}
}
