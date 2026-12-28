package usa.reticula.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.custom.sawmill.SawmillRecipe;

/** Laid out like JEI's own stonecutter page. */
final class SawmillCategory extends AbstractRecipeCategory<RecipeHolder<SawmillRecipe>> {
	SawmillCategory() {
		super(JeiTypes.SAWMILL, JeiLayout.title("sawmill"), null, 82, 34);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<SawmillRecipe> holder, final IFocusGroup focuses) {
		builder.addInputSlot(1, 9).setStandardSlotBackground().add(holder.value().input());
		builder.addOutputSlot(61, 9).setOutputSlotBackground().add(holder.value().resultDisplay());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<SawmillRecipe> holder, final IFocusGroup focuses) {
		builder.addRecipeArrowWidget().setPosition(26, 9);
	}
}
