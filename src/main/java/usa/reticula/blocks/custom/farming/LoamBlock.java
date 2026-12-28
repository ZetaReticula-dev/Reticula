package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Dark, crumbly soil from a finished {@link CompostHeapBlock}. Every random tick it gives the crop above it an extra
 * growth tick, and a mushroom left on top spreads into a {@link MushroomColonyBlock}.
 */
public class LoamBlock extends Block {
	public LoamBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		nurture(level, pos, random);
	}

	static void nurture(final ServerLevel level, final BlockPos pos, final RandomSource random) {
		final BlockPos above = pos.above();
		final BlockState plant = level.getBlockState(above);
		if (plant.getBlock() instanceof CropBlock) {
			plant.randomTick(level, above, random);
		} else if (plant.is(Blocks.RED_MUSHROOM) && random.nextInt(4) == 0) {
			level.setBlockAndUpdate(above, ReticulaBlocks.RED_MUSHROOM_COLONY.defaultBlockState());
		} else if (plant.is(Blocks.BROWN_MUSHROOM) && random.nextInt(4) == 0) {
			level.setBlockAndUpdate(above, ReticulaBlocks.BROWN_MUSHROOM_COLONY.defaultBlockState());
		}
	}
}
