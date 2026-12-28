package usa.reticula.blocks.custom.cutting;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * What an item on a cutting board turns into ({@code reticula:cutting_board}): right-click the board holding
 * something matching {@code tool} and the item on it is used up and {@code results} pop out. The tool is part of the
 * recipe (not a hardcoded knife) so other tools can cut other things later from data alone.
 */
public record CuttingBoardRecipe(Ingredient ingredient, Ingredient tool, List<ItemStackTemplate> results) implements Recipe<SingleRecipeInput> {
	public static final MapCodec<CuttingBoardRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(CuttingBoardRecipe::ingredient),
			Ingredient.CODEC.fieldOf("tool").forGetter(CuttingBoardRecipe::tool),
			ItemStackTemplate.CODEC.listOf(1, 8).fieldOf("results").forGetter(CuttingBoardRecipe::results)
	).apply(i, CuttingBoardRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, CuttingBoardRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, CuttingBoardRecipe::ingredient,
			Ingredient.CONTENTS_STREAM_CODEC, CuttingBoardRecipe::tool,
			ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list(8)), CuttingBoardRecipe::results,
			CuttingBoardRecipe::new);
	public static final RecipeSerializer<CuttingBoardRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public static @Nullable CuttingBoardRecipe find(final ServerLevel level, final ItemStack onBoard, final ItemStack tool) {
		for (final RecipeHolder<?> holder : level.recipeAccess().getRecipes()) {
			if (holder.value() instanceof final CuttingBoardRecipe recipe && recipe.ingredient.test(onBoard) && recipe.tool.test(tool)) {
				return recipe;
			}
		}
		return null;
	}

	@Override
	public boolean matches(final SingleRecipeInput input, final Level level) {
		return this.ingredient.test(input.item());
	}

	@Override
	public ItemStack assemble(final SingleRecipeInput input) {
		return ItemStack.EMPTY;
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
	public RecipeSerializer<CuttingBoardRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CuttingBoardRecipe> getType() {
		return ReticulaRecipes.CUTTING_BOARD;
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
