package usa.reticula.compat.jei;

import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import usa.reticula.blocks.custom.enchanting.InfuserOptions;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;

/**
 * The enchanted gear is drawn but isn't a JEI output: it would put every enchantment's page in front of the real recipe when
 * someone looks up how to make a plain sword. Looking up a sword's uses, or the enchanted book, finds these pages instead.
 */
final class InfusingCategory extends AbstractRecipeCategory<RecipeHolder<InfusingRecipe>> {
	private static final int WIDTH = 146;

	/** Everything the infuser takes. Kept because JEI lays out every page at startup, and only a few hundred items qualify. */
	private final List<ItemStack> gear = BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(InfuserOptions::accepts).toList();

	InfusingCategory() {
		super(JeiTypes.INFUSING, JeiLayout.title("infusing"), null, WIDTH, 66);
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final RecipeHolder<InfusingRecipe> holder, final IFocusGroup focuses) {
		final InfusingRecipe recipe = holder.value();
		final List<ItemStack> takes = this.gear.stream().filter(stack -> InfuserOptions.canTakeEnchantment(stack, recipe.enchantment())).toList();
		final List<ItemStack> enchanted = takes.stream().map(stack -> {
			final ItemStack copy = stack.copy();
			copy.enchant(recipe.enchantment(), recipe.level());
			return copy;
		}).toList();
		final IRecipeSlotBuilder input = builder.addInputSlot(1, 17).setStandardSlotBackground().addItemStacks(takes);
		if (recipe.lapis() > 0) {
			builder.addInputSlot(21, 17).setStandardSlotBackground().add(new ItemStack(Items.LAPIS_LAZULI, recipe.lapis()));
		}
		builder.addInputSlot(41, 17).setStandardSlotBackground().add(new ItemStack(Items.EXPERIENCE_BOTTLE, recipe.experienceBottles()));
		builder.addInputSlot(61, 17).setStandardSlotBackground().add(EnchantmentHelper.createBook(new EnchantmentInstance(recipe.enchantment(), recipe.level())))
				.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("infusing.book")));
		final IRecipeSlotBuilder output = builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 123, 17).setOutputSlotBackground().addItemStacks(enchanted);
		builder.createFocusLink(input, output);
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final RecipeHolder<InfusingRecipe> holder, final IFocusGroup focuses) {
		final InfusingRecipe recipe = holder.value();
		builder.addRecipeArrowWidget().setPosition(86, 17);
		JeiLayout.centeredText(builder, Enchantment.getFullname(recipe.enchantment(), recipe.level()).copy().withStyle(style -> style.withColor(0x404040)), 0, 0, WIDTH);
		JeiLayout.centeredText(builder, JeiLayout.text(recipe.experience() == 1 ? "infusing.level" : "infusing.levels", recipe.experience()), 0, 43, WIDTH);
		JeiLayout.centeredText(builder, JeiLayout.text("infusing.bookshelves", recipe.bookshelves()), 0, 55, WIDTH);
	}
}
