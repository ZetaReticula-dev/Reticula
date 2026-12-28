package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Exposes vanilla's protected {@link ButtonBlock} constructor. */
public class ReticulaButtonBlock extends ButtonBlock {
	public ReticulaButtonBlock(final BlockSetType type, final int ticksToStayPressed, final BlockBehaviour.Properties properties) {
		super(type, ticksToStayPressed, properties);
	}
}
