package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlockEntities;

/** A chest block entity carrying our own {@link ReticulaBlockEntities#CHEST} type instead of vanilla's - see {@link ReticulaChestBlock}. */
public class ReticulaChestBlockEntity extends ChestBlockEntity {
	public ReticulaChestBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.CHEST, worldPosition, blockState);
	}
}
