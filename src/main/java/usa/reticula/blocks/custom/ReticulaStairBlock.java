package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Exposes vanilla's protected {@link StairBlock} constructor. */
public class ReticulaStairBlock extends StairBlock {
	public ReticulaStairBlock(final BlockState baseState, final BlockBehaviour.Properties properties) {
		super(baseState, properties);
	}
}
