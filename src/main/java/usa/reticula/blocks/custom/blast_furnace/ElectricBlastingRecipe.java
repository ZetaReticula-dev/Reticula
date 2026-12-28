package usa.reticula.blocks.custom.blast_furnace;

import usa.reticula.recipes.ReticulaRecipes;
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
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/**
 * An electric blast furnace recipe ({@code reticula:electric_blasting}): one to nine counted ingredients, found
 * anywhere in the furnace's input hatches, become {@code result} after {@code time} ticks at {@code kilowatts}.
 * The furnace's coils must reach {@code temperature} °C; hotter ones don't make it faster. If two ingredients of one
 * recipe can match the same item, list the pickier one first: they are matched in order.
 */
public record ElectricBlastingRecipe(List<CountedIngredient> ingredients, ItemStackTemplate result, int time, double kilowatts, int temperature)
		implements Recipe<ElectricBlastingRecipe.Input> {
	private static final int MAX_INGREDIENTS = 9;

	public static final MapCodec<ElectricBlastingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			CountedIngredient.CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(ElectricBlastingRecipe::ingredients),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(ElectricBlastingRecipe::result),
			Codec.intRange(1, Integer.MAX_VALUE).fieldOf("time").forGetter(ElectricBlastingRecipe::time),
			Codec.doubleRange(0.0, 10_000.0).fieldOf("kilowatts").forGetter(ElectricBlastingRecipe::kilowatts),
			Codec.intRange(0, Integer.MAX_VALUE).fieldOf("temperature").forGetter(ElectricBlastingRecipe::temperature)
	).apply(i, ElectricBlastingRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, ElectricBlastingRecipe> STREAM_CODEC = StreamCodec.composite(
			CountedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS)), ElectricBlastingRecipe::ingredients,
			ItemStackTemplate.STREAM_CODEC, ElectricBlastingRecipe::result,
			ByteBufCodecs.VAR_INT, ElectricBlastingRecipe::time,
			ByteBufCodecs.DOUBLE, ElectricBlastingRecipe::kilowatts,
			ByteBufCodecs.VAR_INT, ElectricBlastingRecipe::temperature,
			ElectricBlastingRecipe::new);
	public static final RecipeSerializer<ElectricBlastingRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	public record CountedIngredient(Ingredient ingredient, int count) {
		public static final Codec<CountedIngredient> CODEC = RecordCodecBuilder.create(i -> i.group(
				Ingredient.CODEC.fieldOf("ingredient").forGetter(CountedIngredient::ingredient),
				Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(CountedIngredient::count)
		).apply(i, CountedIngredient::new));
		public static final StreamCodec<RegistryFriendlyByteBuf, CountedIngredient> STREAM_CODEC = StreamCodec.composite(
				Ingredient.CONTENTS_STREAM_CODEC, CountedIngredient::ingredient,
				ByteBufCodecs.VAR_INT, CountedIngredient::count,
				CountedIngredient::new);
	}

	/** Every stack in the furnace's input hatches. */
	public record Input(List<ItemStack> stacks) implements RecipeInput {
		@Override
		public ItemStack getItem(final int index) {
			return this.stacks.get(index);
		}

		@Override
		public int size() {
			return this.stacks.size();
		}
	}

	@Override
	public boolean matches(final Input input, final Level level) {
		return this.take(input.stacks()) != null;
	}

	/** Shrinks the stacks in {@code input} by one run's worth of ingredients. Does nothing if they aren't all there. */
	public void consume(final Input input) {
		final int[] taken = this.take(input.stacks());
		if (taken != null) {
			for (int slot = 0; slot < taken.length; slot++) {
				input.getItem(slot).shrink(taken[slot]);
			}
		}
	}

	/** How many to take from each stack for one run, or null if something is missing. */
	private int @Nullable [] take(final List<ItemStack> stacks) {
		final int[] taken = new int[stacks.size()];
		for (final CountedIngredient counted : this.ingredients) {
			int needed = counted.count();
			for (int slot = 0; slot < taken.length && needed > 0; slot++) {
				final ItemStack stack = stacks.get(slot);
				final int available = stack.getCount() - taken[slot];
				if (available > 0 && counted.ingredient().test(stack)) {
					final int used = Math.min(available, needed);
					taken[slot] += used;
					needed -= used;
				}
			}
			if (needed > 0) {
				return null;
			}
		}
		return taken;
	}

	@Override
	public ItemStack assemble(final Input input) {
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
	public RecipeSerializer<ElectricBlastingRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<ElectricBlastingRecipe> getType() {
		return ReticulaRecipes.ELECTRIC_BLASTING;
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
