package usa.reticula.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.cooking.TeaPotBlockEntity;
import usa.reticula.blocks.custom.cooking.TeaPotRecipe;

/** A cut-out of the tea pot's own screen ({@code TeaPotScreen}): the leaves steep in the pot, then a bottle pours the tea out. */
final class TeaPotCategory extends AbstractRecipeCategory<RecipeHolder<TeaPotRecipe>> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/copper_tea_pot.png");
	private static final int LEFT = 29;
	private static final int TOP = 16;
	private static final int WIDTH = 117;
	private static final int HEIGHT = 60;
	private static final int WATER_HEIGHT = 36;

	private final IGuiHelper gui;
	private final IDrawable background;
	private final IDrawable fire;
	private final IDrawable water;

	TeaPotCategory(final IGuiHelper gui) {
		super(JeiTypes.STEEPING, JeiLayout.title("steeping"), null, WIDTH, HEIGHT);
		this.gui = gui;
		this.background = gui.createDrawable(TEXTURE, LEFT, TOP, WIDTH, HEIGHT);
		this.fire = gui.createDrawable(TEXTURE, 176, 16, 18, 16);
		final int serving = WATER_HEIGHT / TeaPotBlockEntity.MAX_WATER;
		this.water = gui.createDrawable(TEXTURE, 176, 32 + WATER_HEIGHT - serving, 10, serving);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<TeaPotRecipe> holder, final IFocusGroup focuses) {
		final TeaPotRecipe recipe = holder.value();
		for (int i = 0; i < TeaPotBlockEntity.INPUT_SLOTS; i++) {
			final IRecipeSlotBuilder slot = builder.addInputSlot(48 + i * 18 - LEFT, 28 - TOP);
			if (i < recipe.ingredients().size()) {
				slot.add(recipe.ingredients().get(i));
			}
		}
		builder.addInputSlot(94 - LEFT, 58 - TOP).add(Items.GLASS_BOTTLE);
		builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 124 - LEFT, 28 - TOP).add(recipe.result());
		builder.addOutputSlot(124 - LEFT, 58 - TOP).add(recipe.result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<TeaPotRecipe> holder, final IFocusGroup focuses) {
		final TeaPotRecipe recipe = holder.value();
		builder.addDrawableWidget(this.gui.drawableBuilder(TEXTURE, 176, 0, 24, 16).buildAnimated(recipe.cookingTime(), IDrawableAnimated.StartDirection.LEFT, false))
				.setPosition(90 - LEFT, 27 - TOP);
		builder.addTooltipArea(56 - LEFT, 48 - TOP, 18, 16).setTooltip(JeiLayout.text("needs_heat"));
		builder.addTooltipArea(30 - LEFT, 18 - TOP, 10, WATER_HEIGHT).setTooltip(JeiLayout.text("water", TeaPotBlockEntity.MAX_WATER));
		JeiLayout.centeredText(builder, JeiLayout.seconds(recipe.cookingTime()), 85 - LEFT, 0, 34);
		if (recipe.experience() > 0.0F) {
			builder.addCookingExperienceText(recipe.experience(), 45, 10).setPosition(0, 50).setTextAlignment(HorizontalAlignment.LEFT);
		}
	}

	@Override
	public void draw(final RecipeHolder<TeaPotRecipe> holder, final IRecipeSlotsView slots, final GuiGraphicsExtractor graphics, final double mouseX, final double mouseY) {
		this.background.draw(graphics);
		this.fire.draw(graphics, 56 - LEFT, 48 - TOP);
		this.water.draw(graphics, 30 - LEFT, 18 + WATER_HEIGHT - this.water.getHeight() - TOP);
	}
}
