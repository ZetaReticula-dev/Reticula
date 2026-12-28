package usa.reticula.blocks.custom.sawmill;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.StonecutterRecipeDisplay;
import net.minecraft.world.level.Level;

import usa.reticula.items.ReticulaItems;
import usa.reticula.recipes.ReticulaRecipes;

/**
 * The sawmill's version of {@code StonecutterRecipe} ({@code reticula:sawmill}, same JSON shape: ingredient +
 * result). Vanilla builds the stonecutter's option list once in {@code RecipeManager} and sends it to clients itself;
 * a custom type gets no such list, so {@link #optionsFor} builds it from the recipes Fabric syncs
 * ({@code RecipeSynchronization} in {@link ReticulaRecipes}) on both sides. Options are sorted by result item (registry
 * order, so planks come before slabs, stairs, fences...) then recipe id, so the server and client agree on which button
 * index is which recipe.
 */
public class SawmillRecipe extends SingleItemRecipe {
	public static final MapCodec<SawmillRecipe> MAP_CODEC = simpleMapCodec(SawmillRecipe::new);
	public static final StreamCodec<RegistryFriendlyByteBuf, SawmillRecipe> STREAM_CODEC = simpleStreamCodec(SawmillRecipe::new);
	public static final RecipeSerializer<SawmillRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public SawmillRecipe(final Recipe.CommonInfo commonInfo, final Ingredient ingredient, final ItemStackTemplate result) {
		super(commonInfo, ingredient, result);
	}

	public static SelectableRecipe.SingleInputSet<SawmillRecipe> optionsFor(final Level level, final ItemStack input) {
		if (input.isEmpty()) {
			return SelectableRecipe.SingleInputSet.empty();
		}
		final List<SelectableRecipe.SingleInputEntry<SawmillRecipe>> entries = level.recipeAccess().getSynchronizedRecipes()
				.getAllOfType(ReticulaRecipes.SAWMILL).stream()
				.filter(holder -> holder.value().input().test(input))
				.sorted(Comparator.comparingInt((final RecipeHolder<SawmillRecipe> holder) -> BuiltInRegistries.ITEM.getId(holder.value().result().item().value()))
						.thenComparing(holder -> holder.id().identifier()))
				.map(holder -> new SelectableRecipe.SingleInputEntry<>(holder.value().input(),
						new SelectableRecipe<>(holder.value().resultDisplay(), Optional.of(holder))))
				.toList();
		return new SelectableRecipe.SingleInputSet<>(entries);
	}

	public static boolean acceptsInput(final Level level, final ItemStack input) {
		return level.recipeAccess().getSynchronizedRecipes().getAllOfType(ReticulaRecipes.SAWMILL).stream()
				.anyMatch(holder -> holder.value().input().test(input));
	}

	@Override
	public RecipeType<SawmillRecipe> getType() {
		return ReticulaRecipes.SAWMILL;
	}

	@Override
	public RecipeSerializer<SawmillRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public String group() {
		return "";
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new StonecutterRecipeDisplay(this.input().display(), this.resultDisplay(), new SlotDisplay.ItemSlotDisplay(ReticulaItems.SAWMILL)));
	}

	public SlotDisplay resultDisplay() {
		return new SlotDisplay.ItemStackSlotDisplay(this.result());
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.STONECUTTER;
	}
}
