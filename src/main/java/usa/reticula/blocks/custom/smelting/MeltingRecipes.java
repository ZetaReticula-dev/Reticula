package usa.reticula.blocks.custom.smelting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import usa.reticula.recipes.ReticulaRecipes;

import usa.reticula.components.ReticulaDataComponents;

/** Looks up {@link MeltingRecipe}s (data, synced to clients) and works out melt time and ore yield for a smelter tier. */
public final class MeltingRecipes {
	public static @Nullable MeltingRecipe find(final Level level, final ItemStack stack) {
		// A filled can would melt down to its copper and lose what is in it.
		if (stack.isEmpty() || stack.has(ReticulaDataComponents.CAN_FLUID)) {
			return null;
		}
		return level.recipeAccess().getSynchronizedRecipes().getAllMatches(ReticulaRecipes.MELTING, new SingleRecipeInput(stack), level)
				.findFirst().map(RecipeHolder::value).orElse(null);
	}

	/** The recipe's time, sped up by how much hotter the tier runs than the metal needs ({@link SmelterTier#speed}). */
	public static int meltTime(final MeltingRecipe melting, final SmelterTier tier) {
		return Math.max(1, Math.round(melting.time() / tier.speed(melting.metal())));
	}

	/** Ore gets the tier's bonus ({@link SmelterTier#nuggetsPerOreIngot}), rounded down to whole nuggets so all of it can be poured. */
	public static int yield(final MeltingRecipe melting, final SmelterTier tier) {
		return melting.ore() ? melting.amount() * tier.nuggetsPerOreIngot() / MoltenMetal.INGOT * MoltenMetal.NUGGET : melting.amount();
	}

	private MeltingRecipes() {
	}
}
