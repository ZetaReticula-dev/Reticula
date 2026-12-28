package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Exposes vanilla's protected {@link SaplingBlock} constructor so a mod-defined {@link TreeGrower} can be used. */
public class ReticulaSaplingBlock extends SaplingBlock {
	public ReticulaSaplingBlock(final TreeGrower treeGrower, final BlockBehaviour.Properties properties) {
		super(treeGrower, properties);
	}
}
