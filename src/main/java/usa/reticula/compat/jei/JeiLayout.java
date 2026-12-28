package usa.reticula.compat.jei;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.SmelterTier;
import usa.reticula.items.ReticulaItems;

/** Pieces the recipe pages share. */
final class JeiLayout {
	private static final int TEXT_COLOR = 0xFF808080;
	private static final int TEXT_HEIGHT = 10;

	static Component title(final String name) {
		return Component.translatable("jei.reticula.category." + name);
	}

	static Component text(final String name, final Object... args) {
		return Component.translatable("jei.reticula." + name, args);
	}

	static Component seconds(final int ticks) {
		return text("seconds", new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT)).format(ticks / 20.0));
	}

	/** JEI skips ids starting with a slash when it looks for a matching data pack recipe, which hardcoded recipes don't have. */
	static Identifier hardcodedId(final String path) {
		return Reticula.id("/jei/" + path);
	}

	/** Molten metal amounts are mB everywhere in the mod, but JEI counts fluids in Fabric's droplets on this loader. */
	static IRecipeSlotBuilder metal(final IRecipeSlotBuilder slot, final MoltenMetal metal, final int milliBuckets) {
		final long droplets = milliBuckets * FluidConstants.BUCKET / MoltenMetal.BUCKET;
		return slot.setStandardSlotBackground()
				.add(metal.liquidBlock().defaultBlockState().getFluidState().getType(), droplets)
				.setFluidRenderer(droplets, false, 16, 16);
	}

	static void centeredText(final IRecipeExtrasBuilder builder, final Component text, final int x, final int y, final int width) {
		builder.addText(text, width, TEXT_HEIGHT).setPosition(x, y).setTextAlignment(HorizontalAlignment.CENTER).setColor(TEXT_COLOR);
	}

	static List<SmelterTier> smeltersFor(final MoltenMetal metal) {
		return Arrays.stream(SmelterTier.values()).filter(tier -> tier.canMelt(metal)).toList();
	}

	static Item controlBlock(final SmelterTier tier) {
		return switch (tier) {
			case BRICK -> ReticulaItems.BRICK_FURNACE;
			case MUD_BRICK -> ReticulaItems.MUD_BRICK_FURNACE;
			case FIRECLAY -> ReticulaItems.FIRECLAY_SMELTER;
			case CINDER -> ReticulaItems.CINDER_SMELTER;
		};
	}

	private JeiLayout() {
	}
}
