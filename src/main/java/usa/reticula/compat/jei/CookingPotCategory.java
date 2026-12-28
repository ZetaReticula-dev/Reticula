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
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeHolder;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.cooking.CookingPotBlockEntity;
import usa.reticula.blocks.custom.cooking.CookingPotMenu;
import usa.reticula.blocks.custom.cooking.CookingPotRecipe;

/** A cut-out of the pot's own screen ({@code CookingPotScreen}), so the slots sit where the player will find them. */
final class CookingPotCategory extends AbstractRecipeCategory<RecipeHolder<CookingPotRecipe>> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/cooking_pot.png");
	private static final int LEFT = 7;
	private static final int TOP = 16;
	private static final int WIDTH = 139;
	private static final int HEIGHT = 57;

	private final IGuiHelper gui;
	private final IDrawable background;
	private final IDrawable fire;
	private final IDrawable drop;

	CookingPotCategory(final IGuiHelper gui) {
		super(JeiTypes.COOKING, JeiLayout.title("cooking"), null, WIDTH, HEIGHT);
		this.gui = gui;
		this.background = gui.createDrawable(TEXTURE, LEFT, TOP, WIDTH, HEIGHT);
		this.fire = gui.createDrawable(TEXTURE, 176, 16, 18, 16);
		this.drop = gui.createDrawable(TEXTURE, 176, 32, 5, 7);
	}

	/** Every ingredient slot is added even when empty: JEI's + button fills the menu's slots by position, and the container slot comes after all six. */
	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<CookingPotRecipe> holder, final IFocusGroup focuses) {
		final CookingPotRecipe recipe = holder.value();
		for (int i = 0; i < CookingPotBlockEntity.INPUT_SLOTS; i++) {
			final IRecipeSlotBuilder slot = builder.addInputSlot(30 + i % 3 * 18 - LEFT, 17 + i / 3 * 18 - TOP);
			if (i < recipe.ingredients().size()) {
				slot.add(recipe.ingredients().get(i));
			}
		}
		final IRecipeSlotBuilder container = builder.addInputSlot(96 - LEFT, 56 - TOP);
		recipe.container().ifPresent(container::add);
		builder.addOutputSlot(CookingPotMenu.OUTPUT_X - LEFT, CookingPotMenu.OUTPUT_Y - TOP).add(recipe.result());
		builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 8 - LEFT, 17 - TOP)
				.add(Items.WATER_BUCKET)
				.add(PotionContents.createItemStack(Items.POTION, Potions.WATER))
				.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("water", CookingPotBlockEntity.MAX_WATER)));
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<CookingPotRecipe> holder, final IFocusGroup focuses) {
		final CookingPotRecipe recipe = holder.value();
		builder.addDrawableWidget(this.gui.drawableBuilder(TEXTURE, 176, 0, 24, 16).buildAnimated(recipe.cookingTime(), IDrawableAnimated.StartDirection.LEFT, false))
				.setPosition(90 - LEFT, 27 - TOP);
		builder.addTooltipArea(47 - LEFT, 54 - TOP, 18, 16).setTooltip(JeiLayout.text("needs_heat"));
		JeiLayout.centeredText(builder, JeiLayout.seconds(recipe.cookingTime()), 78, 0, 34);
		if (recipe.experience() > 0.0F) {
			builder.addCookingExperienceText(recipe.experience(), 32, 10).setPosition(107, 46).setTextAlignment(HorizontalAlignment.RIGHT);
		}
	}

	@Override
	public void draw(final RecipeHolder<CookingPotRecipe> holder, final IRecipeSlotsView slots, final GuiGraphicsExtractor graphics, final double mouseX, final double mouseY) {
		this.background.draw(graphics);
		this.fire.draw(graphics, 47 - LEFT, 54 - TOP);
		this.drop.draw(graphics, 8 - LEFT, 37 - TOP);
	}
}
