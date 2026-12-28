package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;

import usa.reticula.blocks.custom.FletchingTableMenu;

/** The fletching table's three hardcoded recipes ({@link FletchingTableMenu}), with one page per potion for tipped arrows. */
final class FletchingCategory extends AbstractRecipeCategory<FletchingCategory.Entry> {
	/** The choices for the head, shaft and fletching slots; an empty list leaves that slot empty. */
	record Entry(Identifier id, List<List<ItemStack>> inputs, ItemStack result) {
	}

	FletchingCategory() {
		super(JeiTypes.FLETCHING, JeiLayout.title("fletching"), null, 82, 54);
	}

	static List<Entry> entries(final RegistryAccess registries) {
		final List<Entry> entries = new ArrayList<>();
		entries.add(new Entry(JeiLayout.hardcodedId("fletching/arrow"),
				List.of(List.of(new ItemStack(Items.FLINT)), List.of(new ItemStack(Items.STICK)), List.of(new ItemStack(Items.FEATHER))),
				new ItemStack(Items.ARROW, FletchingTableMenu.ARROW_YIELD)));
		entries.add(new Entry(JeiLayout.hardcodedId("fletching/spectral_arrow"),
				List.of(List.of(new ItemStack(Items.GLOWSTONE_DUST)), List.of(new ItemStack(Items.ARROW, FletchingTableMenu.MAX_SPECTRAL_PER_DUST)), List.of()),
				new ItemStack(Items.SPECTRAL_ARROW, FletchingTableMenu.MAX_SPECTRAL_PER_DUST)));
		registries.lookupOrThrow(Registries.POTION).listElements().forEach(potion -> {
			final List<ItemStack> bottles = Stream.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)
					.map(item -> PotionContents.createItemStack(item, potion))
					.filter(FletchingTableMenu::isTippingPotion)
					.toList();
			if (!bottles.isEmpty()) {
				final Identifier name = potion.key().identifier();
				entries.add(new Entry(JeiLayout.hardcodedId("fletching/tipped/" + name.getNamespace() + "/" + name.getPath()),
						List.of(bottles, List.of(new ItemStack(Items.ARROW, FletchingTableMenu.MAX_TIPPED_PER_POTION)), List.of()),
						PotionContents.createItemStack(Items.TIPPED_ARROW, potion).copyWithCount(FletchingTableMenu.MAX_TIPPED_PER_POTION)));
			}
		});
		return entries;
	}

	@Override
	public Identifier getIdentifier(final Entry entry) {
		return entry.id();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final Entry entry, final IFocusGroup focuses) {
		for (int i = 0; i < entry.inputs().size(); i++) {
			final IRecipeSlotBuilder slot = builder.addInputSlot(1, 1 + i * 18).setStandardSlotBackground();
			slot.addItemStacks(entry.inputs().get(i));
		}
		builder.addOutputSlot(61, 19).setOutputSlotBackground().add(entry.result());
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		builder.addRecipeArrowWidget().setPosition(26, 19);
	}
}
