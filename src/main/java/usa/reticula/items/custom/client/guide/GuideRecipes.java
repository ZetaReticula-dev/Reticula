package usa.reticula.items.custom.client.guide;

import java.util.Collections;
import usa.reticula.blocks.custom.machine.MachineRecipe;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import usa.reticula.blocks.custom.cooking.CookingPotRecipe;
import usa.reticula.blocks.custom.cooking.TeaPotRecipe;
import usa.reticula.blocks.custom.cutting.CuttingBoardRecipe;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;
import usa.reticula.blocks.custom.smelting.CastingBasinRecipe;
import usa.reticula.blocks.custom.smelting.CastingTableRecipe;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.items.ReticulaItems;

/**
 * Turns a recipe id from a guide page into slots to draw. Reads the recipes the server synced to the client (crafting,
 * smelting and casting serializers are synced for this in {@code ReticulaRecipes}), so the book always shows what the
 * data pack actually has. Vanilla recipes describe themselves through {@code Recipe.display()}, the same data the recipe
 * book uses; casting and infusing recipes are read field by field.
 */
public final class GuideRecipes {
	/** Each slot is a list of stacks the page cycles through (an ingredient tag shows every item in it). */
	public sealed interface View {
		int height();
	}

	public record Crafting(List<List<ItemStack>> grid, List<ItemStack> result, boolean shapeless) implements View {
		@Override
		public int height() {
			return 56;
		}
	}

	public record Smelting(List<ItemStack> input, List<ItemStack> result, ItemStack station) implements View {
		@Override
		public int height() {
			return 20;
		}
	}

	public record Casting(List<ItemStack> cast, MoltenMetal metal, int amount, List<ItemStack> result, ItemStack station) implements View {
		@Override
		public int height() {
			return 20;
		}
	}

	/** An enchanting infuser recipe: lapis and bottles o' enchanting in, the enchantment out (shown as an enchanted book), the levels that can replace the bottles on a line below. */
	public record Infusing(ItemStack lapis, ItemStack bottles, ItemStack result, int experience, int bookshelves, ItemStack station) implements View {
		@Override
		public int height() {
			return 31;
		}
	}

	/** A cooking pot or tea pot recipe: up to six ingredients, then the bowl or bottle it's served in ({@code container}, may be empty). */
	public record Pot(List<List<ItemStack>> ingredients, List<ItemStack> container, List<ItemStack> result, ItemStack station) implements View {
		@Override
		public int height() {
			return 56;
		}
	}

	public record Cutting(List<ItemStack> input, List<ItemStack> results, ItemStack station) implements View {
		@Override
		public int height() {
			return 20;
		}
	}

	public record Missing(Identifier id) implements View {
		@Override
		public int height() {
			return 10;
		}
	}

	/** In front of the names of {@link MachineRecipe}s, because some things can be made by hand as well. */
	private static final String MACHINE = "machine/";

	/** What a workshop or electric machine needs, laid out like a crafting grid. */
	private static View machine(final Minecraft minecraft, final Identifier id) {
		return minecraft.level.registryAccess().lookupOrThrow(MachineRecipe.REGISTRY)
				.get(ResourceKey.create(MachineRecipe.REGISTRY, id.withPath(id.getPath().substring(MACHINE.length()))))
				.<View>map(holder -> {
					final MachineRecipe recipe = holder.value();
					final List<List<ItemStack>> grid = new ArrayList<>(Collections.nCopies(9, List.of()));
					for (int i = 0; i < Math.min(grid.size(), recipe.inputs().size()); i++) {
						final MachineRecipe.Input input = recipe.inputs().get(i);
						grid.set(i, input.items().stream().map(item -> new ItemStack(item, input.count())).toList());
					}
					return new Crafting(grid, List.of(recipe.outputs().getFirst().stack()), false);
				}).orElseGet(() -> new Missing(id));
	}

	public static View view(final Identifier id) {
		final Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level == null) {
			return new Missing(id);
		}
		if (id.getPath().startsWith(MACHINE)) {
			return machine(minecraft, id);
		}
		final RecipeHolder<?> holder = minecraft.level.recipeAccess().getSynchronizedRecipes().get(ResourceKey.create(Registries.RECIPE, id));
		if (holder == null) {
			return new Missing(id);
		}
		final ContextMap context = SlotDisplayContext.fromLevel(minecraft.level);
		if (holder.value() instanceof final CastingTableRecipe casting) {
			return new Casting(casting.cast().map(cast -> cast.display().resolveForStacks(context)).orElse(List.of()), casting.metal(), casting.amount(), List.of(casting.result().create()),
					new ItemStack(ReticulaItems.CASTING_TABLE));
		}
		if (holder.value() instanceof final InfusingRecipe infusing) {
			return new Infusing(new ItemStack(Items.LAPIS_LAZULI, infusing.lapis()), new ItemStack(Items.EXPERIENCE_BOTTLE, infusing.experienceBottles()),
					EnchantmentHelper.createBook(new EnchantmentInstance(infusing.enchantment(), infusing.level())), infusing.experience(), infusing.bookshelves(),
					new ItemStack(ReticulaItems.ENCHANTING_INFUSER));
		}
		if (holder.value() instanceof final CastingBasinRecipe casting) {
			return new Casting(List.of(), casting.metal(), casting.amount(), List.of(casting.result().create()), new ItemStack(ReticulaItems.CASTING_BASIN));
		}
		if (holder.value() instanceof final CookingPotRecipe cooking) {
			return new Pot(cooking.ingredients().stream().map(ingredient -> ingredient.display().resolveForStacks(context)).toList(),
					cooking.container().map(ingredient -> ingredient.display().resolveForStacks(context)).orElse(List.of()), List.of(cooking.result().create()),
					new ItemStack(ReticulaItems.COOKING_POT));
		}
		if (holder.value() instanceof final TeaPotRecipe tea) {
			return new Pot(tea.ingredients().stream().map(ingredient -> ingredient.display().resolveForStacks(context)).toList(),
					List.of(new ItemStack(Items.GLASS_BOTTLE)), List.of(tea.result().create()), new ItemStack(ReticulaItems.COPPER_TEA_POT));
		}
		if (holder.value() instanceof final CuttingBoardRecipe cutting) {
			return new Cutting(cutting.ingredient().display().resolveForStacks(context), cutting.results().stream().map(ItemStackTemplate::create).toList(),
					new ItemStack(ReticulaItems.OAK_CUTTING_BOARD));
		}
		for (final RecipeDisplay display : holder.value().display()) {
			switch (display) {
				case final ShapedCraftingRecipeDisplay shaped -> {
					final List<List<ItemStack>> grid = emptyGrid();
					for (int row = 0; row < shaped.height(); row++) {
						for (int column = 0; column < shaped.width(); column++) {
							grid.set(row * 3 + column, shaped.ingredients().get(row * shaped.width() + column).resolveForStacks(context));
						}
					}
					return new Crafting(grid, shaped.result().resolveForStacks(context), false);
				}
				case final ShapelessCraftingRecipeDisplay shapeless -> {
					final List<List<ItemStack>> grid = emptyGrid();
					for (int i = 0; i < Math.min(9, shapeless.ingredients().size()); i++) {
						grid.set(i, shapeless.ingredients().get(i).resolveForStacks(context));
					}
					return new Crafting(grid, shapeless.result().resolveForStacks(context), true);
				}
				case final FurnaceRecipeDisplay furnace -> {
					return new Smelting(furnace.ingredient().resolveForStacks(context), furnace.result().resolveForStacks(context),
							stationOr(furnace.craftingStation(), context));
				}
				default -> {
				}
			}
		}
		return new Missing(id);
	}

	private static ItemStack stationOr(final SlotDisplay station, final ContextMap context) {
		final ItemStack stack = station.resolveForFirstStack(context);
		return stack.isEmpty() ? new ItemStack(Items.FURNACE) : stack;
	}

	private static List<List<ItemStack>> emptyGrid() {
		final List<List<ItemStack>> grid = new ArrayList<>();
		for (int i = 0; i < 9; i++) {
			grid.add(List.of());
		}
		return grid;
	}

	private GuideRecipes() {
	}
}
