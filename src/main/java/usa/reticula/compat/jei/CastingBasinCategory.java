package usa.reticula.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.custom.smelting.CastingBasinRecipe;

final class CastingBasinCategory extends AbstractRecipeCategory<RecipeHolder<CastingBasinRecipe>> {
	private static final int WIDTH = 124;

	CastingBasinCategory() {
		super(JeiTypes.CASTING_BASIN, JeiLayout.title("casting_basin"), null, WIDTH, 42);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<CastingBasinRecipe> holder, final IFocusGroup focuses) {
		final CastingBasinRecipe recipe = holder.value();
		JeiLayout.metal(builder.addInputSlot(22, 6), recipe.metal(), recipe.amount());
		builder.addOutputSlot(84, 6).setOutputSlotBackground().add(recipe.result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<CastingBasinRecipe> holder, final IFocusGroup focuses) {
		final CastingBasinRecipe recipe = holder.value();
		builder.addAnimatedRecipeArrowWidget(recipe.coolingTime()).setPosition(47, 6);
		JeiLayout.centeredText(builder, JeiLayout.text("casting.details", recipe.amount(), JeiLayout.seconds(recipe.coolingTime())), 0, 31, WIDTH);
	}
}
