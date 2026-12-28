package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Mirrors vanilla's {@code DropperBlockEntity}: a {@link DispenserBlockEntity} with its own type and container name.
 * {@link #canPlaceItem} additionally rejects non-block items so hoppers/droppers can't fill it with things it could
 * never place (the 3x3 menu's plain slots don't consult this, same as vanilla, so a player can still put them in by hand).
 */
public class PlacerBlockEntity extends DispenserBlockEntity {
	private static final Component DEFAULT_NAME = Component.translatable("container.reticula.placer");

	public PlacerBlockEntity(final BlockPos worldPosition, final BlockState blockState) {
		super(ReticulaBlockEntities.PLACER, worldPosition, blockState);
	}

	@Override
	public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
		return itemStack.getItem() instanceof BlockItem;
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}
}
