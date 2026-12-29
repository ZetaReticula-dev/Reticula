package usa.reticula.compat.jei;

import java.util.List;

import mezz.jei.api.gui.handlers.IGuiContainerHandler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.renderer.Rect2i;

import usa.reticula.items.custom.client.ToolBeltColumn;
import usa.reticula.mixin.AbstractContainerScreenAccessor;

/** Keeps JEI's item list off the tool belt's tab or open drawer, and off the potion effects that moves over (JEI looks for them where they'd usually be). */
final class ToolBeltArea implements IGuiContainerHandler<AbstractContainerScreen<?>> {
	@Override
	public List<Rect2i> getGuiExtraAreas(final AbstractContainerScreen<?> screen) {
		final Rect2i panel = ToolBeltColumn.panel(screen);
		if (panel == null) {
			return List.of();
		}
		final Minecraft minecraft = Minecraft.getInstance();
		if (!screen.showsActiveEffects() || minecraft.player == null || minecraft.player.getActiveEffects().isEmpty()) {
			return List.of(panel);
		}
		return List.of(panel, new Rect2i(panel.getX() + panel.getWidth(), ((AbstractContainerScreenAccessor) screen).reticula$topPos(),
				EffectsInInventory.SPACING + EffectsInInventory.SPRITE_SQUARE_SIZE, ((AbstractContainerScreenAccessor) screen).reticula$imageHeight()));
	}
}
