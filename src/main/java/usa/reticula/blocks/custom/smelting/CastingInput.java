package usa.reticula.blocks.custom.smelting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * What a pour is looked up by: the metal coming out of the faucet and whatever lies on the casting table (empty for a
 * basin). Never counts as empty - vanilla skips the lookup for empty inputs, and a basin pour has no item at all.
 */
public record CastingInput(ItemStack onTable, MoltenMetal metal) implements RecipeInput {
	@Override
	public ItemStack getItem(final int index) {
		return this.onTable;
	}

	@Override
	public int size() {
		return 1;
	}

	@Override
	public boolean isEmpty() {
		return false;
	}
}
