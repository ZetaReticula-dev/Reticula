package usa.reticula.recipes;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.Reticula;
import usa.reticula.gamerules.ReticulaGameRules;

/**
 * Per-recipe crafting locks, the data-driven alternative to vanilla's all-or-nothing {@code limited_crafting} rule.
 * A crafting recipe whose result is in {@link #LOCKED_RESULTS} can only be crafted once the player has it in their
 * recipe book; unlock it with a recipe advancement (see the planks advancements keyed to the hatchets tag). Every
 * other recipe behaves as vanilla. Applied by {@code CraftingMenuLockedRecipesMixin}; the
 * {@link ReticulaGameRules#RECIPE_LOCKS} game rule turns every lock off, and {@link SharedRecipeUnlocks} shares
 * unlocks between players.
 */
public final class RecipeLocks {
	public static final TagKey<Item> LOCKED_RESULTS = TagKey.create(Registries.ITEM, Reticula.id("locked_crafting_results"));

	public static boolean isLockedFor(final ServerPlayer player, final RecipeHolder<?> holder, final CraftingInput input) {
		if (!player.level().getGameRules().get(ReticulaGameRules.RECIPE_LOCKS)) {
			return false;
		}
		if (!(holder.value() instanceof final CraftingRecipe recipe) || recipe.isSpecial()) {
			return false;
		}
		return recipe.assemble(input).is(LOCKED_RESULTS) && !player.getRecipeBook().contains(holder.id());
	}

	private RecipeLocks() {
	}
}
