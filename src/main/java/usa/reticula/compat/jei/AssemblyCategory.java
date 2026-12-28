package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.items.custom.forging.AssemblyTool;
import usa.reticula.items.custom.forging.ForgeMaterial;
import usa.reticula.items.custom.forging.ForgePartItem;
import usa.reticula.items.custom.forging.HandleWood;
import usa.reticula.items.custom.forging.ToolHandleItem;

/**
 * One page per tool and metal, found by putting real parts through {@link AssemblyTool#assemble}. The part slots trace the
 * tool's shape as on the anvil's screen, and the handle and the result cycle together, since the wood shows on the tool.
 */
final class AssemblyCategory extends AbstractRecipeCategory<AssemblyCategory.Entry> {
	/** The leftmost and topmost part slots of any tool on the anvil's screen (the sword's handle and blade). */
	private static final int LEFT = 66;
	private static final int TOP = 18;

	/** {@code inputs} holds the choices for each part slot; {@code results} has one stack per handle, or just one. */
	record Entry(Identifier id, AssemblyTool tool, List<List<ItemStack>> inputs, List<ItemStack> results) {
	}

	AssemblyCategory() {
		super(JeiTypes.ASSEMBLY, JeiLayout.title("assembly"), null, 116, 52);
	}

	static List<Entry> entries() {
		final List<Entry> entries = new ArrayList<>();
		for (final AssemblyTool tool : AssemblyTool.values()) {
			for (final ForgeMaterial material : ForgeMaterial.values()) {
				final List<List<ItemStack>> inputs = tool.parts().stream().map(part -> choices(part, material)).toList();
				if (inputs.stream().anyMatch(List::isEmpty)) {
					continue;
				}
				final int variants = inputs.stream().mapToInt(List::size).max().orElse(0);
				final List<ItemStack> results = new ArrayList<>();
				for (int i = 0; i < variants; i++) {
					final int variant = i;
					tool.assemble(inputs.stream().map(choices -> choices.get(Math.min(variant, choices.size() - 1))).toList()).ifPresent(results::add);
				}
				if (results.size() == variants) {
					entries.add(new Entry(JeiLayout.hardcodedId("assembly/" + material.getSerializedName() + "_" + tool.name().toLowerCase(Locale.ROOT)), tool, inputs, results));
				}
			}
		}
		return entries;
	}

	private static List<ItemStack> choices(final AssemblyTool.Part part, final ForgeMaterial material) {
		if (part.required() != null) {
			return List.of(new ItemStack(part.required()));
		}
		if (part.shape() == null) {
			final List<ItemStack> handles = new ArrayList<>();
			handles.add(new ItemStack(Items.STICK));
			HandleWood.WOODS.forEach(wood -> handles.add(ToolHandleItem.of(wood)));
			return handles;
		}
		return BuiltInRegistries.ITEM.stream()
				.filter(item -> item instanceof final ForgePartItem forgePart && forgePart.shape() == part.shape())
				.map(ItemStack::new)
				.filter(stack -> ForgeMaterial.ofPart(stack).equals(Optional.of(material)))
				.toList();
	}

	@Override
	public Identifier getIdentifier(final Entry entry) {
		return entry.id();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final Entry entry, final IFocusGroup focuses) {
		final IRecipeSlotBuilder output = builder.addOutputSlot(95, 18).setOutputSlotBackground().addItemStacks(entry.results());
		for (int i = 0; i < entry.inputs().size(); i++) {
			final AssemblyTool.Part part = entry.tool().parts().get(i);
			final IRecipeSlotBuilder slot = builder.addInputSlot(part.x() - LEFT, part.y() - TOP).setStandardSlotBackground().addItemStacks(entry.inputs().get(i));
			if (entry.results().size() > 1 && entry.inputs().get(i).size() == entry.results().size()) {
				builder.createFocusLink(slot, output);
			}
		}
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		builder.addRecipeArrowWidget().setPosition(59, 18);
	}
}
