package usa.reticula.blocks.custom.lagoon;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.ReticulaSaplingBlock;

/** Roots on lagoon ground as well as everything a vanilla sapling takes, so the wood can be farmed at home. */
public class JellypalmSproutBlock extends ReticulaSaplingBlock {
	public JellypalmSproutBlock(final TreeGrower treeGrower, final BlockBehaviour.Properties properties) {
		super(treeGrower, properties);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(LagoonPlantBlock.SUPPORTS_LAGOON_VEGETATION) || super.mayPlaceOn(state, level, pos);
	}
}
