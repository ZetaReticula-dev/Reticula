package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A chest variant that behaves exactly like {@link ChestBlock} (double-chest merging, lid animation, locking,
 * loot tables, redstone comparator output) but carries our own {@link ReticulaBlockEntities#CHEST} block entity
 * type instead of vanilla's, the same way vanilla's own {@code TrappedChestBlock} does.
 */
public class ReticulaChestBlock extends ChestBlock {
	private final String chestTextureName;

	/**
	 * @param chestTextureName the sprite name this variant renders with - resolves to
	 *                          {@code assets/reticula/textures/entity/chest/<name>[_left|_right].png},
	 *                          see {@code ReticulaChestRenderer} in the client package.
	 */
	public ReticulaChestBlock(final BlockBehaviour.Properties properties, final String chestTextureName) {
		super(() -> ReticulaBlockEntities.CHEST, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
		this.chestTextureName = chestTextureName;
	}

	public String getChestTextureName() {
		return chestTextureName;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		return new ReticulaChestBlockEntity(worldPosition, blockState);
	}
}
