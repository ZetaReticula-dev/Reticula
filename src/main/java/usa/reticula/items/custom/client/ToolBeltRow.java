package usa.reticula.items.custom.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;

import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.ToolBeltContentSlot;

/**
 * Lengthens the survival inventory's panel downward to hold the worn tool belt's slot row. The
 * {@code container/tool_belt_row} sprite is built from {@code container/inventory.png}'s own edge, bottom border and
 * hotbar slot pixels: it's drawn over the panel's bottom border and replaces it, so the panel reads as one piece with
 * a second hotbar-style row. The slots themselves are ordinary menu slots drawn by the screen; this only draws behind
 * them, and tells {@code AbstractContainerScreenToolBeltMixin} where the row is so clicks on it don't count as outside
 * the screen.
 */
public final class ToolBeltRow {
	private static final Identifier SPRITE = Reticula.id("container/tool_belt_row");
	/** Where the sprite starts: the inventory panel's 7px bottom border, which it paints over. */
	private static final int Y = 166 - 7;
	private static final int WIDTH = 176;
	private static final int HEIGHT = ToolBeltContentSlot.ROW_Y + 18 - 1 + 7 - Y;

	private ToolBeltRow() {}

	public static boolean isShown(final AbstractContainerScreen<?> screen) {
		final Minecraft minecraft = Minecraft.getInstance();
		return screen instanceof InventoryScreen && minecraft.player != null
				&& PlayerWornItems.of(minecraft.player).getItem(PlayerWornItems.BELT).is(ReticulaItems.TOOL_BELT);
	}

	public static boolean contains(final double mouseX, final double mouseY, final int leftPos, final int topPos) {
		final int y = topPos + Y;
		return mouseX >= leftPos && mouseX < leftPos + WIDTH && mouseY >= y && mouseY < y + HEIGHT;
	}

	public static void extract(final GuiGraphicsExtractor graphics, final int leftPos, final int topPos) {
		graphics.blitSprite(GuiPipeline.TEXTURED, SPRITE, leftPos, topPos + Y, WIDTH, HEIGHT);
	}
}
