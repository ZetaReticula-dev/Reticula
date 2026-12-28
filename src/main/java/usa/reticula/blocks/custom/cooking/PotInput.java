package usa.reticula.blocks.custom.cooking;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/** The pot's six ingredient slots, in slot order. */
public record PotInput(List<ItemStack> stacks) implements RecipeInput {
	@Override
	public ItemStack getItem(final int index) {
		return this.stacks.get(index);
	}

	@Override
	public int size() {
		return this.stacks.size();
	}
}
