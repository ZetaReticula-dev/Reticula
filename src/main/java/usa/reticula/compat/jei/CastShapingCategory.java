package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.ToolBenchMenu;
import usa.reticula.blocks.custom.smelting.Casts;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.forging.ForgePartShape;

/** The two ways to shape a blank cast: picking the shape at the tool bench, or pressing an item into it on a casting table. */
final class CastShapingCategory extends AbstractRecipeCategory<CastShapingCategory.Entry> {
	/** {@code pressed} is empty at the tool bench, which needs nothing but the blank cast. */
	record Entry(Identifier id, ItemStack blank, List<ItemStack> pressed, ItemStack result) {
	}

	CastShapingCategory(final IRecipeType<Entry> type, final String name) {
		super(type, JeiLayout.title(name), null, 118, 28);
	}

	static List<Entry> toolBenchEntries() {
		final ItemStack blank = new ItemStack(ReticulaItems.BLANK_SAND_CAST);
		final List<Entry> entries = new ArrayList<>();
		for (final ForgePartShape shape : ForgePartShape.values()) {
			if (ToolBenchMenu.makes(blank, shape)) {
				entries.add(new Entry(id("tool_bench", shape), blank, List.of(), Casts.imprint(blank, shape)));
			}
		}
		return entries;
	}

	static List<Entry> pressingEntries() {
		final ItemStack blank = new ItemStack(ReticulaItems.BLANK_SAND_CAST);
		final List<Entry> entries = new ArrayList<>();
		for (final ForgePartShape shape : ForgePartShape.values()) {
			final List<ItemStack> pressed = BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(stack -> Casts.pressShape(stack) == shape).toList();
			if (!pressed.isEmpty()) {
				entries.add(new Entry(id("cast_pressing", shape), blank, pressed, Casts.imprint(blank, shape)));
			}
		}
		return entries;
	}

	private static Identifier id(final String station, final ForgePartShape shape) {
		return JeiLayout.hardcodedId(station + "/" + shape.name().toLowerCase(Locale.ROOT));
	}

	@Override
	public Identifier getIdentifier(final Entry entry) {
		return entry.id();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final Entry entry, final IFocusGroup focuses) {
		builder.addInputSlot(entry.pressed().isEmpty() ? 19 : 1, 6).setStandardSlotBackground().add(entry.blank());
		if (!entry.pressed().isEmpty()) {
			builder.addInputSlot(37, 6).setStandardSlotBackground().addItemStacks(entry.pressed())
					.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("kept")));
		}
		builder.addOutputSlot(97, 6).setOutputSlotBackground().add(entry.result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		if (!entry.pressed().isEmpty()) {
			builder.addRecipePlusSignWidget().setPosition(20, 8);
		}
		builder.addRecipeArrowWidget().setPosition(61, 6);
	}
}
