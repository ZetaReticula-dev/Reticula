package usa.reticula.blocks.custom.blast_furnace.client;

import java.util.Locale;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceBlockEntity.Status;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceMenu;
import usa.reticula.blocks.custom.blast_furnace.ElectricBlastFurnaceStructure.Problem;
import usa.reticula.blocks.custom.blast_furnace.FurnaceTier;

/**
 * A dark readout panel, like the controllers of the big tech mods: what the furnace is doing, or, while it isn't built
 * right, which block is wrong and where. The panel is vanilla's popup background.
 */
public class ElectricBlastFurnaceScreen extends AbstractContainerScreen<ElectricBlastFurnaceMenu> {
	private static final Identifier PANEL = Identifier.withDefaultNamespace("popup/background");
	private static final String KEY = "container.reticula.electric_blast_furnace.";
	private static final int WIDTH = 200;
	private static final int HEIGHT = 116;
	private static final int MARGIN = 12;
	private static final int BAR_HEIGHT = 8;

	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREY = 0xFFA8A8A8;
	private static final int GREEN = 0xFF6FD66F;
	private static final int AMBER = 0xFFF0B040;
	private static final int RED = 0xFFFF6B5E;
	private static final int RED_BAR = 0xFFD8362A;
	private static final int FRAME = 0xFF373737;
	private static final int EMPTY = 0xFF1B1B1B;

	public ElectricBlastFurnaceScreen(final ElectricBlastFurnaceMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blitSprite(GuiPipeline.TEXTURED, PANEL, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, MARGIN, MARGIN, WHITE, false);
		final Problem problem = this.menu.problem();
		if (problem != null) {
			graphics.text(this.font, Component.translatable(KEY + "incomplete"), MARGIN, 30, RED, false);
			graphics.textWithWordWrap(this.font, describe(problem, this.menu.tier(), this.menu.problemSpot()), MARGIN, 44, WIDTH - 2 * MARGIN, WHITE, false);
			return;
		}
		if (this.menu.temperature() <= 0) {
			// The first data packet hasn't arrived, or the structure hasn't been scanned yet.
			return;
		}
		final Status status = this.menu.status();
		graphics.text(this.font, Component.translatable(KEY + "status." + name(status)), MARGIN, 30, color(status), false);
		graphics.text(this.font, Component.translatable(KEY + "temperature", this.menu.temperature()), MARGIN, 42, GREY, false);
		bar(graphics, 56, this.menu.progress(), 100, AMBER);
		graphics.text(this.font, Component.translatable(KEY + "energy", this.menu.energy(), this.menu.energyCapacity()), MARGIN, 70, GREY, false);
		bar(graphics, 81, this.menu.energy(), this.menu.energyCapacity(), RED_BAR);
		if (this.menu.usage() > 0.0) {
			graphics.text(this.font, Component.translatable(KEY + "usage", String.format(Locale.ROOT, "%.1f", this.menu.usage())), MARGIN, 94, GREY, false);
		}
	}

	/** Drawn with plain fills, so it needs no texture. */
	private static void bar(final GuiGraphicsExtractor graphics, final int y, final int amount, final int capacity, final int color) {
		final int right = WIDTH - MARGIN;
		graphics.fill(MARGIN, y, right, y + BAR_HEIGHT, FRAME);
		graphics.fill(MARGIN + 1, y + 1, right - 1, y + BAR_HEIGHT - 1, EMPTY);
		final int room = right - MARGIN - 2;
		final int filled = capacity <= 0 ? 0 : Math.clamp((long) amount * room / capacity, 0, room);
		graphics.fill(MARGIN + 1, y + 1, MARGIN + 1 + filled, y + BAR_HEIGHT - 1, color);
	}

	private static Component describe(final Problem problem, final FurnaceTier tier, final int spot) {
		final Component needed = switch (problem) {
			case CASING -> tier.casing().getName();
			case COIL -> tier.coil().getName();
			case NO_INPUT -> tier.inputHatch().getName();
			case NO_OUTPUT -> tier.outputHatch().getName();
			case NO_ENERGY -> tier.energyHatch().getName();
			case CORE, UNLOADED -> Component.empty();
		};
		final String key = KEY + "problem." + name(problem);
		if (!problem.hasSpot()) {
			return Component.translatable(key, needed);
		}
		return Component.translatable(key, Component.translatable(KEY + "layer." + spot / 9), Component.translatable(KEY + "spot." + spot % 9), needed);
	}

	private static String name(final Enum<?> value) {
		return value.name().toLowerCase(Locale.ROOT);
	}

	private static int color(final Status status) {
		return switch (status) {
			case IDLE -> GREY;
			case WORKING -> GREEN;
			case NO_POWER, OUTPUT_FULL, TOO_COLD -> AMBER;
		};
	}
}
