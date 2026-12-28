package usa.reticula.compat.jei;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.custom.smelting.MeltingRecipe;
import usa.reticula.blocks.custom.smelting.MeltingRecipes;
import usa.reticula.blocks.custom.smelting.SmelterTier;

/**
 * Speed and ore yield depend on the smelter, so the page shows the lowest tier that can melt the metal and lists what every
 * capable tier gives in the metal's tooltip. The slot on the right cycles through those smelters.
 */
final class MeltingCategory extends AbstractRecipeCategory<RecipeHolder<MeltingRecipe>> {
	private static final int WIDTH = 132;

	MeltingCategory() {
		super(JeiTypes.MELTING, JeiLayout.title("melting"), null, WIDTH, 42);
	}

	@Override
	public boolean isHandled(final RecipeHolder<MeltingRecipe> holder) {
		return !JeiLayout.smeltersFor(holder.value().metal()).isEmpty();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<MeltingRecipe> holder, final IFocusGroup focuses) {
		final MeltingRecipe recipe = holder.value();
		final List<SmelterTier> tiers = JeiLayout.smeltersFor(recipe.metal());
		builder.addInputSlot(11, 6).setStandardSlotBackground().add(recipe.ingredient());
		JeiLayout.metal(builder.addOutputSlot(71, 6), recipe.metal(), MeltingRecipes.yield(recipe, tiers.getFirst()))
				.addRichTooltipCallback((slot, tooltip) -> {
					for (final SmelterTier tier : tiers) {
						tooltip.add(JeiLayout.text("melting.tier", JeiLayout.controlBlock(tier).getDefaultInstance().getHoverName(),
								MeltingRecipes.yield(recipe, tier), JeiLayout.seconds(MeltingRecipes.meltTime(recipe, tier))));
					}
				});
		final IRecipeSlotBuilder smelters = builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 105, 6);
		tiers.forEach(tier -> smelters.add(JeiLayout.controlBlock(tier)));
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<MeltingRecipe> holder, final IFocusGroup focuses) {
		final MeltingRecipe recipe = holder.value();
		final SmelterTier tier = JeiLayout.smeltersFor(recipe.metal()).getFirst();
		final int time = MeltingRecipes.meltTime(recipe, tier);
		builder.addAnimatedRecipeArrowWidget(time).setPosition(37, 6);
		JeiLayout.centeredText(builder, JeiLayout.text("melting.details", MeltingRecipes.yield(recipe, tier), recipe.metal().pouringTemperature(),
				JeiLayout.seconds(time)), 0, 30, WIDTH);
	}
}
