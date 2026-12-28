package usa.reticula.blocks.custom.enchanting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

import usa.reticula.recipes.ReticulaRecipes;

/**
 * One enchantment level the enchanting infuser can apply ({@code reticula:infusing}) and what it costs: lapis, either
 * {@code experience} levels (actually spent, unlike the vanilla table's 1-3) or {@code experience_bottles} bottles o' enchanting,
 * and the bookshelves that must surround the infuser. The price is fixed per enchantment level: nothing about the item (its
 * other enchantments, its anvil repair cost) changes it, and infusing never raises the item's repair cost.
 * <p>
 * The recipe is also the lock for the spell book: using an enchanting tablet puts its enchantments' recipes in the player's
 * recipe book, and the spell book only offers those (the same unlock-by-recipe-book idea as
 * {@link usa.reticula.recipes.RecipeLocks}). The infuser itself prices whatever is shelved around it. That is why it can't be
 * {@link #isSpecial() special}: {@code ServerRecipeBook.addRecipes} skips special recipes. It shows nothing in the recipe book
 * itself ({@link #display()} is empty), so learning one pops no toast.
 * <p>
 * Synced to clients (see {@link ReticulaRecipes}) because the infuser screen builds its list on both sides, and the guide
 * book reads costs from it.
 */
public record InfusingRecipe(Holder<Enchantment> enchantment, int level, int lapis, int experience, int experienceBottles, int bookshelves)
		implements Recipe<SingleRecipeInput> {
	public static final MapCodec<InfusingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Enchantment.CODEC.fieldOf("enchantment").forGetter(InfusingRecipe::enchantment),
			Codec.intRange(1, 255).fieldOf("level").forGetter(InfusingRecipe::level),
			Codec.intRange(0, 64).fieldOf("lapis").forGetter(InfusingRecipe::lapis),
			Codec.intRange(0, 1000).fieldOf("experience").forGetter(InfusingRecipe::experience),
			Codec.intRange(1, 64).fieldOf("experience_bottles").forGetter(InfusingRecipe::experienceBottles),
			Codec.intRange(0, 15).optionalFieldOf("bookshelves", 0).forGetter(InfusingRecipe::bookshelves)
	).apply(i, InfusingRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, InfusingRecipe> STREAM_CODEC = StreamCodec.composite(
			Enchantment.STREAM_CODEC, InfusingRecipe::enchantment,
			ByteBufCodecs.VAR_INT, InfusingRecipe::level,
			ByteBufCodecs.VAR_INT, InfusingRecipe::lapis,
			ByteBufCodecs.VAR_INT, InfusingRecipe::experience,
			ByteBufCodecs.VAR_INT, InfusingRecipe::experienceBottles,
			ByteBufCodecs.VAR_INT, InfusingRecipe::bookshelves,
			InfusingRecipe::new);
	public static final RecipeSerializer<InfusingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	/** Vanilla enchantments stop at level V, where the lapis and experience prices stop climbing. */
	private static final int MAX_PRICED_LEVEL = 5;
	/** Experience levels, or bottles o' enchanting instead, for a level I and a level V enchantment; evenly spaced between. */
	private static final int MIN_EXPERIENCE = 1;
	private static final int MAX_EXPERIENCE = 8;
	private static final int MIN_BOTTLES = 8;
	private static final int MAX_BOTTLES = 32;
	/** One-level enchantments (Mending, Silk Touch...) are worth more than a level I, so they cost midway between I and II. */
	private static final int SINGLE_LEVEL_EXPERIENCE = 2;
	private static final int SINGLE_LEVEL_BOTTLES = 11;
	/** A full vanilla enchanting setup; the top level of every enchantment needs it. */
	private static final int MAX_BOOKSHELVES = 15;

	/** How far up its own ladder a level is: 0.2 for Efficiency I, 1 for Efficiency V and for every one-level enchantment. */
	private static double tier(final int level, final int maxLevel) {
		return level / (double) Math.max(1, maxLevel);
	}

	/** One lapis per enchantment level: Efficiency I costs 1, Efficiency V costs 5. */
	public static int defaultLapis(final int level) {
		return Math.clamp(level, 1, MAX_PRICED_LEVEL);
	}

	/** 1, 3, 5, 6, 8 for levels I-V; 2 for enchantments with only one level. */
	public static int defaultExperience(final int level, final int maxLevel) {
		return maxLevel == 1 ? SINGLE_LEVEL_EXPERIENCE : priceBetween(MIN_EXPERIENCE, MAX_EXPERIENCE, level);
	}

	/** 8, 14, 20, 26, 32 for levels I-V; 11 for enchantments with only one level. */
	public static int defaultExperienceBottles(final int level, final int maxLevel) {
		return maxLevel == 1 ? SINGLE_LEVEL_BOTTLES : priceBetween(MIN_BOTTLES, MAX_BOTTLES, level);
	}

	private static int priceBetween(final int min, final int max, final int level) {
		final double climb = (Math.clamp(level, 1, MAX_PRICED_LEVEL) - 1) / (double) (MAX_PRICED_LEVEL - 1);
		return min + (int) Math.round((max - min) * climb);
	}

	public static int defaultBookshelves(final int level, final int maxLevel) {
		return (int) Math.round(MAX_BOOKSHELVES * tier(level, maxLevel));
	}

	@Override
	public boolean matches(final SingleRecipeInput input, final Level level) {
		return InfuserOptions.canTakeEnchantment(input.item(), this.enchantment);
	}

	@Override
	public ItemStack assemble(final SingleRecipeInput input) {
		return ItemStack.EMPTY;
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
	public RecipeSerializer<InfusingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<InfusingRecipe> getType() {
		return ReticulaRecipes.INFUSING;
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
