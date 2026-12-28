package usa.reticula.blocks.custom.end;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;

/** The jelly strand of a quell drip. Copied from vanilla's {@code WeepingVinesPlantBlock}, pointed at our own head block. */
public class QuellDripPlantBlock extends GrowingPlantBodyBlock {
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 16.0);

	public QuellDripPlantBlock(final BlockBehaviour.Properties properties) {
		super(properties, Direction.DOWN, SHAPE, false);
	}

	@Override
	protected GrowingPlantHeadBlock getHeadBlock() {
		return (GrowingPlantHeadBlock) ReticulaBlocks.QUELL_DRIP;
	}
}
