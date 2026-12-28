package usa.reticula.blocks.custom;

import com.mojang.serialization.MapCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import usa.reticula.items.ReticulaItems;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * Smelting recipe for the clay furnace only, same shape as {@code minecraft:smelting} (copied from vanilla's
 * {@code SmeltingRecipe}). {@link ClayFurnaceBlockEntity} checks these before the vanilla smelting recipes, so one can
 * give the clay furnace a worse result than a real furnace gets (raw copper → nuggets instead of an ingot).
 */
public class ClaySmeltingRecipe extends AbstractCookingRecipe {
	public static final MapCodec<ClaySmeltingRecipe> MAP_CODEC = cookingMapCodec(ClaySmeltingRecipe::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, ClaySmeltingRecipe> STREAM_CODEC = cookingStreamCodec(ClaySmeltingRecipe::new);
	public static final RecipeSerializer<ClaySmeltingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public ClaySmeltingRecipe(
		final Recipe.CommonInfo commonInfo,
		final AbstractCookingRecipe.CookingBookInfo bookInfo,
		final Ingredient ingredient,
		final ItemStackTemplate result,
		final float experience,
		final int cookingTime
	) {
		super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
	}

	@Override
	protected Item furnaceIcon() {
		return ReticulaItems.CLAY_FURNACE;
	}

	@Override
	public RecipeSerializer<ClaySmeltingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<ClaySmeltingRecipe> getType() {
		return ReticulaRecipes.CLAY_SMELTING;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return switch (this.category()) {
			case BLOCKS -> RecipeBookCategories.FURNACE_BLOCKS;
			case FOOD -> RecipeBookCategories.FURNACE_FOOD;
			case MISC -> RecipeBookCategories.FURNACE_MISC;
		};
	}
}
