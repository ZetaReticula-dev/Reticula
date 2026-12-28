package usa.reticula.blocks.custom.end;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.ReticulaSaplingBlock;

/** A sapling for the alien End trees: roots on the End sods and end stone ({@link EndPlantBlock#SUPPORTS_END_VEGETATION}) instead of dirt. */
public class EndSaplingBlock extends ReticulaSaplingBlock {
	public EndSaplingBlock(final TreeGrower treeGrower, final BlockBehaviour.Properties properties) {
		super(treeGrower, properties);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(EndPlantBlock.SUPPORTS_END_VEGETATION);
	}
}
