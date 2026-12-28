package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Exposes vanilla's protected {@link DoorBlock} constructor. */
public class ReticulaDoorBlock extends DoorBlock {
	public ReticulaDoorBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
		super(type, properties);
	}
}
