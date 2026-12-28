package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import usa.reticula.blocks.custom.ClayFurnaceBlockEntity;
import usa.reticula.blocks.custom.ClaySmeltingRecipe;

/**
 * The clay furnace runs its own recipes first, then the ordinary smelting ones for the few things it accepts. Adding it to
 * JEI's smelting page would claim it can smelt iron, so it gets a page with just what it really takes.
 */
final class ClayFurnaceCategory extends AbstractRecipeCategory<ClayFurnaceCategory.Entry> {
	/** {@code inputs} is the recipe's ingredient without the items the clay furnace refuses. */
	record Entry(RecipeHolder<? extends AbstractCookingRecipe> holder, List<ItemStack> inputs) {
	}

	ClayFurnaceCategory() {
		super(JeiTypes.CLAY_FURNACE, JeiLayout.title("clay_furnace"), null, 94, 44);
	}

	static List<Entry> entries(final List<RecipeHolder<ClaySmeltingRecipe>> clay, final List<RecipeHolder<SmeltingRecipe>> smelting) {
		final List<Entry> entries = new ArrayList<>();
		for (final RecipeHolder<ClaySmeltingRecipe> holder : clay) {
			add(entries, holder, accepted(holder.value()));
		}
		for (final RecipeHolder<SmeltingRecipe> holder : smelting) {
			add(entries, holder, accepted(holder.value()).stream()
					.filter(stack -> clay.stream().noneMatch(own -> own.value().input().test(stack)))
					.toList());
		}
		return entries;
	}

	private static void add(final List<Entry> entries, final RecipeHolder<? extends AbstractCookingRecipe> holder, final List<ItemStack> inputs) {
		if (!inputs.isEmpty()) {
			entries.add(new Entry(holder, inputs));
		}
	}

	private static List<ItemStack> accepted(final AbstractCookingRecipe recipe) {
		return recipe.input().items().map(ItemStack::new)
				.filter(stack -> stack.has(DataComponents.FOOD) || stack.is(ClayFurnaceBlockEntity.SMELTABLES))
				.toList();
	}

	@Override
	public Identifier getIdentifier(final Entry entry) {
		return entry.holder().id().identifier();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final Entry entry, final IFocusGroup focuses) {
		builder.addInputSlot(1, 6).setStandardSlotBackground().addItemStacks(entry.inputs());
		builder.addOutputSlot(73, 6).setOutputSlotBackground().add(entry.holder().value().display().getFirst().result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		final AbstractCookingRecipe recipe = entry.holder().value();
		builder.addAnimatedRecipeArrowWidget(recipe.cookingTime()).setPosition(32, 6);
		builder.addAnimatedRecipeFlameWidget(300).setPosition(2, 27);
		JeiLayout.centeredText(builder, JeiLayout.seconds(recipe.cookingTime()), 20, 32, 30);
		if (recipe.experience() > 0.0F) {
			builder.addCookingExperienceText(recipe.experience(), 42, 10).setPosition(52, 32).setTextAlignment(HorizontalAlignment.RIGHT);
		}
	}
}
