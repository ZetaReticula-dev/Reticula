package usa.reticula.items.custom.forging;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

/**
 * A crafting table upgrade ({@code reticula:crafting_shaped_upgrade}): a shaped recipe, copied from vanilla's
 * {@code ShapedRecipe}, whose result keeps every component of the grid's {@code source} item, the way the smithing table's
 * netherite upgrade does ({@link TransmuteRecipe#createWithOriginalComponents}). Diamond tools and armor are made from their
 * steel counterparts this way, so the handle wood (and its texture), enchantments, damage, name and trim carry over.
 * Vanilla's shaped recipe can't do this: its result is a fixed item stack.
 */
public class UpgradeShapedRecipe extends NormalCraftingRecipe {
	public static final MapCodec<UpgradeShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
			CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
			ShapedRecipePattern.MAP_CODEC.forGetter(o -> o.pattern),
			Ingredient.CODEC.fieldOf("source").forGetter(o -> o.source),
			ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.result)
	).apply(i, UpgradeShapedRecipe::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, UpgradeShapedRecipe> STREAM_CODEC = StreamCodec.composite(
			Recipe.CommonInfo.STREAM_CODEC, o -> o.commonInfo,
			CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o -> o.bookInfo,
			ShapedRecipePattern.STREAM_CODEC, o -> o.pattern,
			Ingredient.CONTENTS_STREAM_CODEC, o -> o.source,
			ItemStackTemplate.STREAM_CODEC, o -> o.result,
			UpgradeShapedRecipe::new);
	public static final RecipeSerializer<UpgradeShapedRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

	private final ShapedRecipePattern pattern;
	private final Ingredient source;
	private final ItemStackTemplate result;

	public UpgradeShapedRecipe(final Recipe.CommonInfo commonInfo, final CraftingRecipe.CraftingBookInfo bookInfo, final ShapedRecipePattern pattern,
			final Ingredient source, final ItemStackTemplate result) {
		super(commonInfo, bookInfo);
		this.pattern = pattern;
		this.source = source;
		this.result = result;
	}

	@Override
	public RecipeSerializer<UpgradeShapedRecipe> getSerializer() {
		return SERIALIZER;
	}

	@Override
	protected PlacementInfo createPlacementInfo() {
		return PlacementInfo.createFromOptionals(this.pattern.ingredients());
	}

	@Override
	public boolean matches(final CraftingInput input, final Level level) {
		return this.pattern.matches(input);
	}

	/** The result with the components of the first grid item that matches {@code source}; the pattern guarantees there is one. */
	@Override
	public ItemStack assemble(final CraftingInput input) {
		for (int slot = 0; slot < input.size(); slot++) {
			final ItemStack stack = input.getItem(slot);
			if (!stack.isEmpty() && this.source.test(stack)) {
				return TransmuteRecipe.createWithOriginalComponents(this.result, stack);
			}
		}
		return this.result.create();
	}

	@Override
	public List<RecipeDisplay> display() {
		return List.of(new ShapedCraftingRecipeDisplay(
				this.pattern.width(),
				this.pattern.height(),
				this.pattern.ingredients().stream().map(e -> e.map(Ingredient::display).orElse(SlotDisplay.Empty.INSTANCE)).toList(),
				new SlotDisplay.ItemStackSlotDisplay(this.result),
				new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
	}
}
