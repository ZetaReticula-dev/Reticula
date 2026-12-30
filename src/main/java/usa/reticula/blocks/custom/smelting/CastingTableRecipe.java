package usa.reticula.blocks.custom.smelting;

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
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.level.Level;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * A pour onto a casting table ({@code reticula:casting_table}): {@code amount} mB of {@code metal} over an item
 * matching {@code cast} makes {@code result} once it has cooled for {@code cooling_time} ticks. With {@code keep_components}
 * the result keeps every component of the item on the table, as the smithing table's netherite upgrade does: that is how
 * steel is poured over iron gear and keeps its enchantments, handle wood, name and trim. Without a {@code cast} the table
 * has to be bare: that is how molten glass sets into a pane. Which molds a recipe
 * lists is what limits the mold tiers (clay molds are left out of iron and steel recipes, and only netherite scrap molds are in netherite's).
 * What happens to the item on the table afterwards isn't the recipe's business: see {@link CastingBlockEntity}. Laid
 * out like vanilla's {@code BrewingRecipe}, the other recipe that never shows in a recipe book.
 */
public record CastingTableRecipe(Optional<Ingredient> cast, MoltenMetal metal, int amount, ItemStackTemplate result, int coolingTime, boolean keepComponents)
		implements Recipe<CastingInput> {
	public static final int DEFAULT_COOLING_TIME = 60;
	public static final MapCodec<CastingTableRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC.optionalFieldOf("cast").forGetter(CastingTableRecipe::cast),
			MoltenMetal.CODEC.fieldOf("metal").forGetter(CastingTableRecipe::metal),
			Codec.intRange(1, Integer.MAX_VALUE).fieldOf("amount").forGetter(CastingTableRecipe::amount),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(CastingTableRecipe::result),
			Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cooling_time").forGetter(recipe -> Optional.of(recipe.coolingTime())),
			Codec.BOOL.optionalFieldOf("keep_components", false).forGetter(CastingTableRecipe::keepComponents)
	).apply(i, (cast, metal, amount, result, coolingTime, keepComponents) -> new CastingTableRecipe(cast, metal, amount, result,
			coolingTime.orElseGet(() -> defaultCoolingTime(metal, amount)), keepComponents)));
	public static final StreamCodec<RegistryFriendlyByteBuf, CastingTableRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC, CastingTableRecipe::cast,
			MoltenMetal.STREAM_CODEC, CastingTableRecipe::metal,
			ByteBufCodecs.VAR_INT, CastingTableRecipe::amount,
			ItemStackTemplate.STREAM_CODEC, CastingTableRecipe::result,
			ByteBufCodecs.VAR_INT, CastingTableRecipe::coolingTime,
			ByteBufCodecs.BOOL, CastingTableRecipe::keepComponents,
			CastingTableRecipe::new);
	public static final RecipeSerializer<CastingTableRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	/**
	 * Cooling time in ticks: {@code DEFAULT_COOLING_TIME × (pouring temperature / copper's) × √(mB / 90)}, the same shape
	 * as {@link MeltingRecipe#defaultTime} (and Tinkers' Construct's {@code ICastingRecipe.calcCoolingTime}): a copper
	 * ingot sets in 3 s, a copper block in 9 s, hotter metals and bigger pours take longer. What the generator writes
	 * into every built-in recipe; optional in JSON.
	 */
	public static int defaultCoolingTime(final MoltenMetal metal, final int amount) {
		final double ticks = DEFAULT_COOLING_TIME * metal.pouringTemperature() / (double) MoltenMetal.COPPER.pouringTemperature()
				* Math.sqrt(amount / (double) MoltenMetal.INGOT);
		return Math.max(1, (int) Math.round(ticks));
	}

	@Override
	public boolean matches(final CastingInput input, final Level level) {
		return input.metal() == this.metal && Ingredient.testOptionalIngredient(this.cast, input.onTable());
	}

	@Override
	public ItemStack assemble(final CastingInput input) {
		return this.keepComponents ? TransmuteRecipe.createWithOriginalComponents(this.result, input.onTable()) : this.result.create();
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
	public RecipeSerializer<CastingTableRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CastingTableRecipe> getType() {
		return ReticulaRecipes.CASTING_TABLE;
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
