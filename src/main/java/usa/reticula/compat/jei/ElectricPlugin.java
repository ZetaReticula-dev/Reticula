package usa.reticula.compat.jei;

import usa.reticula.blocks.ReticulaBlocks;
import net.minecraft.world.level.block.Block;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.MachineRecipe;

/** Shows what the winder and the assembler make in JEI, with a page for each. Only JEI itself loads this. */
@JeiPlugin
public final class ElectricPlugin implements IModPlugin {
	private static final Map<MachineKind, Block> MACHINES = new LinkedHashMap<>();

	static {
		MACHINES.put(MachineKind.WINDER, ReticulaBlocks.WINDER);
		MACHINES.put(MachineKind.ASSEMBLER, ReticulaBlocks.ASSEMBLER);
	}

	private static final Map<MachineKind, IRecipeType<MachineRecipe>> TYPES = new LinkedHashMap<>();
	private static final int WIDTH = 130;
	private static final int HEIGHT = 54;
	private static final int COLUMNS = 3;
	private static final int SLOT = 18;
	private static final int TEXT_COLOR = 0xFF808080;
	private static final int TEXT_HEIGHT = 10;
	/** What a dynamo makes from one water wheel, in kW. */
	private static final double WHEEL = 3.4;

	static {
		MACHINES.keySet().forEach(kind -> TYPES.put(kind, IRecipeType.create(Reticula.id(kind.getSerializedName()), MachineRecipe.class)));
	}

	@Override
	public Identifier getPluginUid() {
		return Reticula.id("jei_electric");
	}

	@Override
	public void registerCategories(final IRecipeCategoryRegistration registration) {
		TYPES.forEach((kind, type) -> registration.addRecipeCategories(new Category(kind, type)));
	}

	@Override
	public void registerRecipes(final IRecipeRegistration registration) {
		final Level level = Minecraft.getInstance().level;
		if (level != null) {
			TYPES.forEach((kind, type) -> registration.addRecipes(type, level.registryAccess().lookupOrThrow(MachineRecipe.REGISTRY).listElements()
					.filter(recipe -> recipe.value().isFor(kind))
					.sorted(Comparator.comparing((final Holder.Reference<MachineRecipe> recipe) -> recipe.key().identifier()))
					.map(Holder.Reference::value).toList()));
		}
	}

	@Override
	public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
		TYPES.forEach((kind, type) -> registration.addCraftingStation(type, MACHINES.get(kind)));
	}

	private static Component text(final String name, final Object... values) {
		return Component.translatable("jei.reticula." + name, values);
	}

	private static final class Category extends AbstractRecipeCategory<MachineRecipe> {
		private Category(final MachineKind kind, final IRecipeType<MachineRecipe> type) {
			super(type, text("category." + kind.getSerializedName()), null, WIDTH, HEIGHT);
		}

		@Override
		public void setRecipe(final IRecipeLayoutBuilder builder, final MachineRecipe recipe, final IFocusGroup focuses) {
			for (int i = 0; i < recipe.inputs().size(); i++) {
				final MachineRecipe.Input input = recipe.inputs().get(i);
				builder.addInputSlot(1 + i % COLUMNS * SLOT, 1 + i / COLUMNS * SLOT).setStandardSlotBackground()
						.addItemStacks(input.items().stream().map(item -> new ItemStack(item, input.count())).toList());
			}
			int x = 90;
			for (final MachineRecipe.Output output : recipe.outputs()) {
				final IRecipeSlotBuilder slot = builder.addOutputSlot(x, 10).setStandardSlotBackground().add(output.stack());
				if (output.chance() < 1.0) {
					slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(text("workshop.chance", Math.round(100.0 * output.chance()))));
				}
				x += 20;
			}
		}

		@Override
		public void createRecipeExtras(final IRecipeExtrasBuilder builder, final MachineRecipe recipe, final IFocusGroup focuses) {
			final double seconds = recipe.energy() / WHEEL;
			builder.addAnimatedRecipeArrowWidget((int) (seconds * 20.0)).setPosition(59, 10);
			builder.addText(text("workshop.energy", number(recipe.energy()), text("seconds", number(seconds))), WIDTH, TEXT_HEIGHT).setPosition(0, 43)
					.setTextAlignment(HorizontalAlignment.CENTER).setColor(TEXT_COLOR);
		}

		private static String number(final double value) {
			return String.format(Locale.ROOT, value == Math.rint(value) ? "%.0f" : "%.1f", value);
		}
	}
}
