package usa.reticula.blocks.custom.cooking;

import java.util.ArrayList;
import java.util.List;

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
 * A tea pot recipe ({@code reticula:steeping}): one or two ingredients in either slot, steeped over a heat source
 * for {@code cooking_time} ticks. Each brew uses one serving of the pot's water and adds {@code result} to the tea in the
 * pot, which is then poured into glass bottles ({@link TeaPotBlockEntity}).
 */
public record TeaPotRecipe(List<Ingredient> ingredients, ItemStackTemplate result, int cookingTime, float experience)
		implements Recipe<PotInput> {
	public static final int MAX_INGREDIENTS = 2;
	public static final int DEFAULT_COOKING_TIME = 200;
	public static final MapCodec<TeaPotRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(TeaPotRecipe::ingredients),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(TeaPotRecipe::result),
			Codec.INT.optionalFieldOf("cooking_time", DEFAULT_COOKING_TIME).forGetter(TeaPotRecipe::cookingTime),
			Codec.FLOAT.optionalFieldOf("experience", 0.0F).forGetter(TeaPotRecipe::experience)
	).apply(i, TeaPotRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, TeaPotRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), TeaPotRecipe::ingredients,
			ItemStackTemplate.STREAM_CODEC, TeaPotRecipe::result,
			ByteBufCodecs.VAR_INT, TeaPotRecipe::cookingTime,
			ByteBufCodecs.FLOAT, TeaPotRecipe::experience,
			TeaPotRecipe::new);
	public static final RecipeSerializer<TeaPotRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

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
	public RecipeSerializer<TeaPotRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<TeaPotRecipe> getType() {
		return ReticulaRecipes.STEEPING;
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
