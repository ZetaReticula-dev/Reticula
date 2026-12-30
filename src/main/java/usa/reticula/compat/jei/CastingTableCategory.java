package usa.reticula.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.blocks.custom.smelting.CastingTableRecipe;
import usa.reticula.blocks.custom.smelting.Molds;

final class CastingTableCategory extends AbstractRecipeCategory<RecipeHolder<CastingTableRecipe>> {
	private static final int WIDTH = 124;

	CastingTableCategory() {
		super(JeiTypes.CASTING_TABLE, JeiLayout.title("casting_table"), null, WIDTH, 42);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<CastingTableRecipe> holder, final IFocusGroup focuses) {
		final CastingTableRecipe recipe = holder.value();
		JeiLayout.metal(builder.addInputSlot(1, 6), recipe.metal(), recipe.amount());
		// One recipe can list molds of every tier, so whether it survives is read from the item on show.
		recipe.cast().ifPresent(mold -> builder.addInputSlot(37, 6).setStandardSlotBackground().add(mold)
				.addRichTooltipCallback((slot, tooltip) -> slot.getDisplayedItemStack().ifPresent(stack -> tooltip.add(
						recipe.keepComponents() ? JeiLayout.text("casting.upgraded") : !stack.is(Molds.SURVIVES_POURING) ? JeiLayout.text("used_up")
								: stack.isDamageableItem() ? JeiLayout.text("casting.uses", stack.getMaxDamage()) : JeiLayout.text("kept")))));
		final IRecipeSlotBuilder output = builder.addOutputSlot(97, 6).setOutputSlotBackground().add(recipe.result());
		if (recipe.keepComponents()) {
			output.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("casting.keeps")));
		}
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<CastingTableRecipe> holder, final IFocusGroup focuses) {
		final CastingTableRecipe recipe = holder.value();
		if (recipe.cast().isPresent()) {
			builder.addRecipePlusSignWidget().setPosition(20, 8);
		}
		builder.addAnimatedRecipeArrowWidget(recipe.coolingTime()).setPosition(61, 6);
		JeiLayout.centeredText(builder, JeiLayout.text("casting.details", recipe.amount(), JeiLayout.seconds(recipe.coolingTime())), 0, 31, WIDTH);
	}
}
