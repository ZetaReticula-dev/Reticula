package usa.reticula.blocks.custom.smelting;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * What an item melts into in a smelter ({@code reticula:melting}): {@code amount} mB of {@code metal}, taking
 * {@code time} ticks in a smelter exactly as hot as the metal's pouring temperature (hotter tiers are faster, see
 * {@link SmelterTier#speed}). An {@code ore} recipe also gets the smelter
 * tier's ore yield bonus. {@code time} is optional in JSON: left out, it comes from {@link #defaultTime}, which is also
 * what the generator writes into every built-in recipe. Synced to clients (see {@link ReticulaRecipes}) so the
 * smelter's slots can tell what's meltable on both sides. Generic armor plates match on their material component through
 * Fabric's {@code fabric:components} ingredient.
 */
public record MeltingRecipe(Ingredient ingredient, MoltenMetal metal, int amount, boolean ore, int time) implements Recipe<SingleRecipeInput> {
	public static final MapCodec<MeltingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Ingredient.CODEC.fieldOf("ingredient").forGetter(MeltingRecipe::ingredient),
			MoltenMetal.CODEC.fieldOf("metal").forGetter(MeltingRecipe::metal),
			Codec.intRange(1, Integer.MAX_VALUE).fieldOf("amount").forGetter(MeltingRecipe::amount),
			Codec.BOOL.optionalFieldOf("ore", false).forGetter(MeltingRecipe::ore),
			Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("time").forGetter(recipe -> Optional.of(recipe.time()))
	).apply(i, (ingredient, metal, amount, ore, time) -> new MeltingRecipe(ingredient, metal, amount, ore, time.orElseGet(() -> defaultTime(metal, amount)))));
	public static final StreamCodec<RegistryFriendlyByteBuf, MeltingRecipe> STREAM_CODEC = StreamCodec.composite(
			Ingredient.CONTENTS_STREAM_CODEC, MeltingRecipe::ingredient,
			MoltenMetal.STREAM_CODEC, MeltingRecipe::metal,
			ByteBufCodecs.VAR_INT, MeltingRecipe::amount,
			ByteBufCodecs.BOOL, MeltingRecipe::ore,
			ByteBufCodecs.VAR_INT, MeltingRecipe::time,
			MeltingRecipe::new);
	public static final RecipeSerializer<MeltingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	/** Ticks for a copper ingot (90 mB) at copper's pouring temperature, i.e. in a bloomery: the formula's anchor. */
	private static final double BASE_TICKS = 200.0;

	/**
	 * Melt time in ticks at the metal's own pouring temperature: {@code 200 × (pouring temperature / copper's) × √(mB / 90)}, so a copper ingot takes
	 * 10 s. Time grows in a straight line with the metal's {@link MoltenMetal#pouringTemperature} and with the square root
	 * of the amount (a nugget takes a third of an ingot, a block three times), the size scaling Tinkers' Construct uses
	 * in {@code IMeltingRecipe.calcTimeFactor}.
	 */
	public static int defaultTime(final MoltenMetal metal, final int amount) {
		final double ticks = BASE_TICKS * metal.pouringTemperature() / MoltenMetal.COPPER.pouringTemperature() * Math.sqrt(amount / (double) MoltenMetal.INGOT);
		return Math.max(1, (int) Math.round(ticks));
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
	public RecipeSerializer<MeltingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<MeltingRecipe> getType() {
		return ReticulaRecipes.MELTING;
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
