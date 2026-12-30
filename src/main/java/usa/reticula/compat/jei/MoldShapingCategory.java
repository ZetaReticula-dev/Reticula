package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.blocks.custom.smelting.Molds;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.forging.ForgePartShape;

/** The ways to shape a mold: clay or fireclay at the tool bench, or an item pressed into clay on a casting table. */
final class MoldShapingCategory extends AbstractRecipeCategory<MoldShapingCategory.Entry> {
	/** {@code pattern} is the part the mold copies, empty for clay at the tool bench, which needs none. */
	record Entry(Identifier id, ForgePartShape shape, ItemStack blank, List<ItemStack> pattern, ItemStack result) {
	}

	MoldShapingCategory(final IRecipeType<Entry> type, final String name) {
		super(type, JeiLayout.title(name), null, 118, 28);
	}

	static List<Entry> toolBenchEntries() {
		final ItemStack clay = new ItemStack(Items.CLAY_BALL);
		final ItemStack fireclay = new ItemStack(ReticulaItems.FIRECLAY_BRICK);
		final List<Entry> entries = new ArrayList<>();
		for (final ForgePartShape shape : ForgePartShape.values()) {
			if (!shape.noClayMold()) {
				entries.add(new Entry(id("tool_bench", shape), shape, clay, List.of(), Molds.imprint(shape)));
			}
		}
		for (final ForgePartShape shape : ForgePartShape.values()) {
			entries.add(new Entry(id("tool_bench/fireclay", shape), shape, fireclay, itemsShaped(stack -> Molds.patternShape(stack) == shape),
					new ItemStack(shape.fireclayMold())));
		}
		return entries;
	}

	static List<Entry> pressingEntries() {
		final ItemStack clay = new ItemStack(Items.CLAY_BALL);
		final List<Entry> entries = new ArrayList<>();
		for (final ForgePartShape shape : ForgePartShape.values()) {
			final List<ItemStack> pressed = itemsShaped(stack -> Molds.pressShape(stack) == shape);
			if (!pressed.isEmpty()) {
				entries.add(new Entry(id("cast_pressing", shape), shape, clay, pressed, Molds.imprint(shape)));
			}
		}
		return entries;
	}

	private static List<ItemStack> itemsShaped(final Predicate<ItemStack> fits) {
		return BuiltInRegistries.ITEM.stream().map(ItemStack::new).filter(fits).toList();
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
		builder.addInputSlot(entry.pattern().isEmpty() ? 19 : 1, 6).setStandardSlotBackground().add(entry.blank());
		if (!entry.pattern().isEmpty()) {
			builder.addInputSlot(37, 6).setStandardSlotBackground().addItemStacks(entry.pattern())
					.addRichTooltipCallback((slot, tooltip) -> tooltip.add(JeiLayout.text("kept")));
		}
		builder.addOutputSlot(97, 6).setOutputSlotBackground().add(entry.result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		if (!entry.pattern().isEmpty()) {
			builder.addRecipePlusSignWidget().setPosition(20, 8);
		}
		builder.addRecipeArrowWidget().setPosition(61, 6);
	}
}
