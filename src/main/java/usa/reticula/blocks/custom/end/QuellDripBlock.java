package usa.reticula.blocks.custom.end;

import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.NetherVines;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;

/** The glowing bead at the bottom of a quell drip strand. Copied from vanilla's {@code WeepingVinesBlock}, pointed at our own body block. */
public class QuellDripBlock extends GrowingPlantHeadBlock {
	private static final VoxelShape SHAPE = Block.column(8.0, 9.0, 16.0);

	public QuellDripBlock(final BlockBehaviour.Properties properties) {
		super(properties, Direction.DOWN, SHAPE, false, 0.1);
	}

	@Override
	protected int getBlocksToGrowWhenBonemealed(final RandomSource random) {
		return NetherVines.getBlocksToGrowWhenBonemealed(random);
	}

	@Override
	protected Block getBodyBlock() {
		return ReticulaBlocks.QUELL_DRIP_PLANT;
	}

	@Override
	protected boolean canGrowInto(final BlockState state) {
		return NetherVines.isValidGrowthState(state);
	}
}
