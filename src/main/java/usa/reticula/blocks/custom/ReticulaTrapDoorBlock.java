package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Exposes vanilla's protected {@link TrapDoorBlock} constructor. */
public class ReticulaTrapDoorBlock extends TrapDoorBlock {
	public ReticulaTrapDoorBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
		super(type, properties);
	}
}
