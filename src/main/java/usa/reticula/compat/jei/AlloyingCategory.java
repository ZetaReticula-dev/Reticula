package usa.reticula.compat.jei;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.smelting.Alloy;
import usa.reticula.blocks.custom.smelting.MeltingRecipe;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterTier;

/** What happens between metals already in a smelter's tank. {@link Alloy}s, plus steel, whose numbers come from {@link SmelterControlBlockEntity}. */
final class AlloyingCategory extends AbstractRecipeCategory<AlloyingCategory.Entry> {
	private static final int WIDTH = 168;
	private static final int INPUT_SPACING = 36;
	private static final int MAX_INPUTS = 3;

	/** {@code time} is 0 for alloys that mix as soon as every metal is in the tank. */
	record Entry(Identifier id, List<Alloy.Part> metals, List<ItemStack> items, Alloy.Part result, List<SmelterTier> tiers, int time) {
		int inputCount() {
			return this.metals.size() + (this.items.isEmpty() ? 0 : 1);
		}

		/** Where the row starts, so that shorter recipes stay centred on a page wide enough for {@link #MAX_INPUTS}. */
		int left() {
			return (MAX_INPUTS - this.inputCount()) * INPUT_SPACING / 2;
		}

		/** Where the part after the inputs starts: the arrow, the result and the smelters. */
		int right() {
			return this.left() + this.inputCount() * INPUT_SPACING;
		}
	}

	AlloyingCategory() {
		super(JeiTypes.ALLOYING, JeiLayout.title("alloying"), null, WIDTH, 42);
	}

	static List<Entry> entries() {
		final List<ItemStack> carburizers = BuiltInRegistries.ITEM.stream()
				.map(ItemStack::new)
				.filter(stack -> stack.is(SmelterControlBlockEntity.STEEL_CARBURIZERS))
				.toList();
		final List<SmelterTier> steelTiers = carburizers.isEmpty() ? List.of() : Arrays.stream(SmelterTier.values())
				.filter(tier -> SmelterControlBlockEntity.carburizes(tier, carburizers.getFirst()))
				.toList();
		final List<Entry> entries = new ArrayList<>();
		for (final Alloy alloy : Alloy.all()) {
			entries.add(new Entry(JeiLayout.hardcodedId("alloying/" + alloy.result().metal().getName()), alloy.inputs(), List.of(), alloy.result(),
					Arrays.stream(SmelterTier.values()).filter(alloy::mixesIn).toList(), 0));
		}
		if (steelTiers.isEmpty()) {
			return entries;
		}
		final int steelTime = Math.max(1, Math.round(MeltingRecipe.defaultTime(MoltenMetal.STEEL, SmelterControlBlockEntity.CARBURIZE_AMOUNT)
				/ steelTiers.getFirst().speed(MoltenMetal.STEEL)));
		entries.addFirst(new Entry(JeiLayout.hardcodedId("alloying/steel"), List.of(new Alloy.Part(MoltenMetal.IRON, SmelterControlBlockEntity.CARBURIZE_AMOUNT)), carburizers,
				new Alloy.Part(MoltenMetal.STEEL, SmelterControlBlockEntity.CARBURIZE_AMOUNT), steelTiers, steelTime));
		return entries;
	}

	@Override
	public Identifier getIdentifier(final Entry entry) {
		return entry.id();
	}

	@Override
	public void setRecipe(final IRecipeLayoutBuilder builder, final Entry entry, final IFocusGroup focuses) {
		int x = entry.left() + 1;
		for (final Alloy.Part pour : entry.metals()) {
			JeiLayout.metal(builder.addInputSlot(x, 6), pour.metal(), pour.amount());
			x += INPUT_SPACING;
		}
		if (!entry.items().isEmpty()) {
			builder.addInputSlot(x, 6).setStandardSlotBackground().addItemStacks(entry.items());
		}
		JeiLayout.metal(builder.addOutputSlot(entry.right() + 18, 6), entry.result().metal(), entry.result().amount());
		final IRecipeSlotBuilder smelters = builder.addSlot(RecipeIngredientRole.RENDER_ONLY, entry.right() + 42, 6);
		entry.tiers().forEach(tier -> smelters.add(JeiLayout.controlBlock(tier)));
	}

	@Override
	public void createRecipeExtras(final IRecipeExtrasBuilder builder, final Entry entry, final IFocusGroup focuses) {
		for (int i = 1; i < entry.inputCount(); i++) {
			builder.addRecipePlusSignWidget().setPosition(entry.left() + i * INPUT_SPACING - 16, 8);
		}
		builder.addRecipeArrowWidget().setPosition(entry.right() - 12, 6);
		final Component speed = entry.time() == 0 ? JeiLayout.text("alloying.instant") : JeiLayout.seconds(entry.time());
		final String amounts = entry.metals().stream().map(pour -> String.valueOf(pour.amount())).collect(Collectors.joining(" + "));
		JeiLayout.centeredText(builder, JeiLayout.text("alloying.details", amounts, entry.result().amount(), speed), 0, 30, WIDTH);
	}
}
