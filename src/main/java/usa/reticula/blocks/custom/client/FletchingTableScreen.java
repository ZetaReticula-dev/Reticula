package usa.reticula.blocks.custom.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.FletchingTableMenu;

/** Copies {@code SmithingScreen}'s empty-slot onboarding tooltips, without its armor stand preview or error icon. */
public class FletchingTableScreen extends ItemCombinerScreen<FletchingTableMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/fletching_table.png");
	private static final Component HEAD_TOOLTIP = Component.translatable("container.reticula.fletching_table.head_tooltip");
	private static final Component SHAFT_TOOLTIP = Component.translatable("container.reticula.fletching_table.shaft_tooltip");
	private static final Component FLETCHING_TOOLTIP = Component.translatable("container.reticula.fletching_table.fletching_tooltip");
	private static final int TOOLTIP_WIDTH = 115;

	public FletchingTableScreen(final FletchingTableMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, TEXTURE);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		final Component tooltip = this.emptySlotTooltip();
		if (tooltip != null) {
			graphics.setTooltipForNextFrame(this.font, this.font.split(tooltip, TOOLTIP_WIDTH), graphics.mouseX(), graphics.mouseY());
		}
	}

	private @Nullable Component emptySlotTooltip() {
		final SlotWidget hoveredSlot = this.getHoveredSlot();
		if (hoveredSlot == null || hoveredSlot.slot().hasItem()) {
			return null;
		}
		return switch (hoveredSlot.slot().index) {
			case FletchingTableMenu.HEAD_SLOT -> HEAD_TOOLTIP;
			case FletchingTableMenu.SHAFT_SLOT -> SHAFT_TOOLTIP;
			case FletchingTableMenu.FLETCHING_SLOT -> FLETCHING_TOOLTIP;
			default -> null;
		};
	}

	@Override
	protected void extractErrorIcon(final GuiGraphicsExtractor graphics, final int xo, final int yo) {
	}
}
