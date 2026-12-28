package usa.reticula.blocks.custom.power;

import net.minecraft.world.item.ItemStack;

/** An item that a battery fills by being clicked with it. It keeps its power in the {@code stored_power} component. */
public interface Chargeable {
	int capacity(ItemStack stack);
}
