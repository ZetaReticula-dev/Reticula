package usa.reticula.compat.jei;

import usa.reticula.recipes.ReticulaRecipes;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastingRecipe;
import usa.reticula.blocks.custom.blast_furnace.FurnaceTier;

/** Shows the electric blast furnace's recipes in JEI. Only JEI itself loads this, so the game runs fine without it. */
@JeiPlugin
public final class ElectricBlastingPlugin implements IModPlugin {
	private static final IRecipeHolderType<ElectricBlastingRecipe> TYPE = IRecipeType.create(ReticulaRecipes.ELECTRIC_BLASTING);
	private static final int WIDTH = 146;
	private static final int HEIGHT = 80;
	private static final int COLUMNS = 3;
	private static final int TEXT_COLOR = 0xFF808080;
	private static final int TEXT_HEIGHT = 10;
	private static final double TICKS_PER_SECOND = 20.0;

	@Override
	public Identifier getPluginUid() {
		return Reticula.id("jei");
	}

	@Override
	public void registerCategories(final IRecipeCategoryRegistration registration) {
		registration.addRecipeCategories(new Category());
	}

	@Override
	public void registerRecipes(final IRecipeRegistration registration) {
		final Level level = Minecraft.getInstance().level;
		if (level != null) {
			final List<RecipeHolder<ElectricBlastingRecipe>> recipes = level.recipeAccess().getSynchronizedRecipes().getAllOfType(ReticulaRecipes.ELECTRIC_BLASTING)
					.stream().sorted(Comparator.comparing((final RecipeHolder<ElectricBlastingRecipe> holder) -> holder.id().identifier())).toList();
			registration.addRecipes(TYPE, recipes);
		}
	}

	@Override
	public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
		FurnaceTier.all().forEach(tier -> registration.addCraftingStation(TYPE, tier.controller()));
	}

	private static Component text(final String name, final Object... values) {
		return Component.translatable("jei.reticula." + name, values);
	}

	private static final class Category extends AbstractRecipeCategory<RecipeHolder<ElectricBlastingRecipe>> {
		private Category() {
			super(TYPE, text("category.electric_blasting"), null, WIDTH, HEIGHT);
		}

		@Override
		public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<ElectricBlastingRecipe> holder, final IFocusGroup focuses) {
			final ElectricBlastingRecipe recipe = holder.value();
			for (int i = 0; i < COLUMNS * COLUMNS; i++) {
				final IRecipeSlotBuilder slot = builder.addInputSlot(1 + i % COLUMNS * 18, 1 + i / COLUMNS * 18).setStandardSlotBackground();
				if (i < recipe.ingredients().size()) {
					final ElectricBlastingRecipe.CountedIngredient counted = recipe.ingredients().get(i);
					slot.addItemStacks(counted.ingredient().display().resolveForStacks(slot.getContextMap()).stream()
							.map(stack -> stack.copyWithCount(counted.count())).toList());
				}
			}
			builder.addOutputSlot(97, 19).setOutputSlotBackground().add(recipe.result());
			final IRecipeSlotBuilder coils = builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 127, 19)
					.addRichTooltipCallback((slot, tooltip) -> tooltip.add(text("electric.coil")));
			FurnaceTier.all().stream().map(FurnaceTier::coil).filter(coil -> coil.temperature() >= recipe.temperature()).forEach(coils::add);
		}

		@Override
		public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<ElectricBlastingRecipe> holder, final IFocusGroup focuses) {
			final ElectricBlastingRecipe recipe = holder.value();
			final double seconds = recipe.time() / TICKS_PER_SECOND;
			builder.addAnimatedRecipeArrowWidget(recipe.time()).setPosition(62, 19);
			line(builder, text("electric.power", number(recipe.kilowatts()), number(recipe.kilowatts() * seconds)), 58);
			line(builder, text("electric.heat", recipe.temperature(), text("seconds", number(seconds))), 70);
		}

		private static void line(final IRecipeExtrasBuilder builder, final Component text, final int y) {
			builder.addText(text, WIDTH, TEXT_HEIGHT).setPosition(0, y).setTextAlignment(HorizontalAlignment.CENTER).setColor(TEXT_COLOR);
		}

		private static String number(final double value) {
			return String.format(Locale.ROOT, value == Math.rint(value) ? "%.0f" : "%.1f", value);
		}
	}
}
