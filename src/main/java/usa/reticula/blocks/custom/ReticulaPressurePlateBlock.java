package usa.reticula.blocks.custom;

import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Exposes vanilla's protected {@link PressurePlateBlock} constructor. */
public class ReticulaPressurePlateBlock extends PressurePlateBlock {
	public ReticulaPressurePlateBlock(final BlockSetType type, final BlockBehaviour.Properties properties) {
		super(type, properties);
	}
}
