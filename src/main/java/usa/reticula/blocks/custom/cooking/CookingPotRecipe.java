package usa.reticula.blocks.custom.cooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * A pot recipe ({@code reticula:cooking}): one to six ingredients in any slots, simmered over a heat source
 * for {@code cooking_time} ticks. If it names a {@code container} (a bowl, a bottle), one must sit in the container
 * slot and is used up; with none, the result just comes out.
 */
public record CookingPotRecipe(List<Ingredient> ingredients, Optional<Ingredient> container, ItemStackTemplate result, int cookingTime, float experience)
		implements Recipe<PotInput> {
	public static final int MAX_INGREDIENTS = 6;
	public static final int DEFAULT_COOKING_TIME = 200;
	public static final MapCodec<CookingPotRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(CookingPotRecipe::ingredients),
			Ingredient.CODEC.optionalFieldOf("container").forGetter(CookingPotRecipe::container),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(CookingPotRecipe::result),
			Codec.INT.optionalFieldOf("cooking_time", DEFAULT_COOKING_TIME).forGetter(CookingPotRecipe::cookingTime),
			Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(CookingPotRecipe::experience)
	).apply(i, CookingPotRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), CookingPotRecipe::ingredients,
			ByteBufCodecs.optional(Ingredient.CONTENTS_STREAM_CODEC), CookingPotRecipe::container,
			ItemStackTemplate.STREAM_CODEC, CookingPotRecipe::result,
			ByteBufCodecs.VAR_INT, CookingPotRecipe::cookingTime,
			ByteBufCodecs.FLOAT, CookingPotRecipe::experience,
			CookingPotRecipe::new);
	public static final RecipeSerializer<CookingPotRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public boolean matches(final PotInput input, final Level level) {
		final List<Ingredient> remaining = new ArrayList<>(this.ingredients);
		int stacks = 0;
		for (int slot = 0; slot < input.size(); slot++) {
			final ItemStack stack = input.getItem(slot);
			if (stack.isEmpty()) {
				continue;
			}
			stacks++;
			Ingredient matched = null;
			for (final Ingredient ingredient : remaining) {
				if (ingredient.test(stack)) {
					matched = ingredient;
					break;
				}
			}
			if (matched == null) {
				return false;
			}
			remaining.remove(matched);
		}
		return remaining.isEmpty() && stacks == this.ingredients.size();
	}

	public boolean acceptsContainer(final ItemStack stack) {
		return this.container.isEmpty() || this.container.get().test(stack);
	}

	@Override
	public ItemStack assemble(final PotInput input) {
		return this.result.create();
	}

	@Override
	public boolean isSpecial() {
		return true;
	}

	@Override
	public boolean showNotification() {
		return false;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public RecipeSerializer<CookingPotRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CookingPotRecipe> getType() {
		return ReticulaRecipes.COOKING;
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.NOT_PLACEABLE;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.CRAFTING_MISC;
	}
}
