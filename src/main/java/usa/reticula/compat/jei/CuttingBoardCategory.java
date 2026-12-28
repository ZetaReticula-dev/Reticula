package usa.reticula.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.custom.cutting.CuttingBoardRecipe;

/** The item on the board with the tool above it; up to eight results in two rows. */
final class CuttingBoardCategory extends AbstractRecipeCategory<RecipeHolder<CuttingBoardRecipe>> {
	private static final int RESULT_COLUMNS = 4;

	CuttingBoardCategory() {
		super(JeiTypes.CUTTING_BOARD, JeiLayout.title("cutting_board"), null, 128, 38);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<CuttingBoardRecipe> holder, final IFocusGroup focuses) {
		final CuttingBoardRecipe recipe = holder.value();
		builder.addInputSlot(1, 1).setStandardSlotBackground().add(recipe.tool())
				.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("tool")));
		builder.addInputSlot(1, 21).setStandardSlotBackground().add(recipe.ingredient());
		final int rows = Math.ceilDiv(recipe.results().size(), RESULT_COLUMNS);
		final int top = rows > 1 ? 2 : 11;
		for (int i = 0; i < recipe.results().size(); i++) {
			builder.addOutputSlot(55 + i % RESULT_COLUMNS * 18, top + i / RESULT_COLUMNS * 18).setStandardSlotBackground().add(recipe.results().get(i));
		}
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<CuttingBoardRecipe> holder, final IFocusGroup focuses) {
		builder.addRecipeArrowWidget().setPosition(24, 11);
	}
}
