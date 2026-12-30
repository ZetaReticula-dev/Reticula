package usa.reticula.blocks.custom.smelting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import usa.reticula.recipes.ReticulaRecipes;

/** A pour into a casting basin ({@code reticula:casting_basin}): {@link CastingTableRecipe} without a mold. */
public record CastingBasinRecipe(MoltenMetal metal, int amount, ItemStackTemplate result, int coolingTime) implements Recipe<CastingInput> {
	public static final MapCodec<CastingBasinRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			MoltenMetal.CODEC.fieldOf("metal").forGetter(CastingBasinRecipe::metal),
			Codec.intRange(1, Integer.MAX_VALUE).fieldOf("amount").forGetter(CastingBasinRecipe::amount),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(CastingBasinRecipe::result),
			Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("cooling_time").forGetter(recipe -> java.util.Optional.of(recipe.coolingTime()))
	).apply(i, (metal, amount, result, coolingTime) -> new CastingBasinRecipe(metal, amount, result,
			coolingTime.orElseGet(() -> CastingTableRecipe.defaultCoolingTime(metal, amount)))));
	public static final StreamCodec<RegistryFriendlyByteBuf, CastingBasinRecipe> STREAM_CODEC = StreamCodec.composite(
			MoltenMetal.STREAM_CODEC, CastingBasinRecipe::metal,
			ByteBufCodecs.VAR_INT, CastingBasinRecipe::amount,
			ItemStackTemplate.STREAM_CODEC, CastingBasinRecipe::result,
			ByteBufCodecs.VAR_INT, CastingBasinRecipe::coolingTime,
			CastingBasinRecipe::new);
	public static final RecipeSerializer<CastingBasinRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	@Override
	public boolean matches(final CastingInput input, final Level level) {
		return input.metal() == this.metal;
	}

	@Override
	public ItemStack assemble(final CastingInput input) {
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
	public RecipeSerializer<CastingBasinRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public RecipeType<CastingBasinRecipe> getType() {
		return ReticulaRecipes.CASTING_BASIN;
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
