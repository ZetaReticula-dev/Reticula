package usa.reticula.blocks.custom.client;


import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import usa.reticula.items.custom.ToolBeltContentSlot;

/** Backgrounds in Minecraft's own colours, drawn without a texture. */
public final class PlainPanel {
	private static final Identifier SLOT = Identifier.withDefaultNamespace("container/slot");

	private static final int OUTLINE = 0xFF000000;
	private static final int LIGHT = 0xFFFFFFFF;
	private static final int FACE = 0xFFC6C6C6;
	private static final int SHADE = 0xFF555555;
	private static final int SLOT_SHADE = 0xFF373737;
	private static final int EMPTY = 0xFF8B8B8B;

	private PlainPanel() {
	}

	/** The same light grey panel that Minecraft's own screens have, with a frame for each slot. */
	public static void draw(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final List<Slot> slots) {
		draw(graphics, x, y, width, height);
		for (final Slot slot : slots) {
			// The tool belt has a panel of its own (ToolBeltColumn), shown only while a belt is worn.
			if (!(slot instanceof ToolBeltContentSlot)) {
				slot(graphics, x + slot.x, y + slot.y);
			}
		}
	}

	/** Just the panel. */
	public static void draw(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
		final int right = x + width;
		final int bottom = y + height;
		graphics.fill(x + 2, y, right - 2, bottom, OUTLINE);
		graphics.fill(x + 1, y + 1, right - 1, bottom - 1, OUTLINE);
		graphics.fill(x, y + 2, right, bottom - 2, OUTLINE);
		graphics.fill(x + 2, y + 1, right - 2, bottom - 1, FACE);
		graphics.fill(x + 1, y + 2, right - 1, bottom - 2, FACE);
		graphics.fill(x + 2, y + 1, right - 3, y + 3, LIGHT);
		graphics.fill(x + 1, y + 2, x + 3, bottom - 3, LIGHT);
		graphics.fill(x + 3, bottom - 3, right - 2, bottom - 1, SHADE);
		graphics.fill(right - 3, y + 3, right - 1, bottom - 2, SHADE);
	}

	/**
	 * Joins a panel onto the right side of a window that has the usual 3px border, taking out the border between them.
	 * @param edge the window's right edge, which the panel at x, y has to start at least 3px left of
	 */
	public static void widen(final GuiGraphicsExtractor graphics, final int edge, final int windowTop, final int windowBottom, final int x, final int y,
			final int width, final int height) {
		final int bottom = y + height;
		if (y < windowTop) {
			// Sticks out above and below the window, so its left side shows there and only the window's height is opened.
			draw(graphics, x, y, width, height);
			graphics.fill(x, windowTop + 1, x + 1, windowTop + 3, LIGHT);
			graphics.fill(x, windowTop + 3, x + 3, windowBottom - 3, FACE);
			graphics.fill(x, windowBottom - 3, x + 1, windowBottom - 1, SHADE);
			return;
		}
		// Level with the window, its top and bottom run straight on from the window's. Part way up, they start at its outline.
		final int from = y == windowTop ? edge - 3 : edge - 1;
		graphics.enableScissor(from, y, x + width, bottom);
		draw(graphics, from - 3, y, x + width - from + 3, height);
		graphics.disableScissor();
		graphics.fill(edge - 3, y + 1, from, bottom - 1, FACE);
		if (y == windowTop) {
			// The inside of the window's rounded corner.
			graphics.fill(edge - 4, bottom - 4, edge - 3, bottom - 3, FACE);
		}
	}

	/** The frame around a slot whose item is drawn at x, y. */
	public static void slot(final GuiGraphicsExtractor graphics, final int x, final int y) {
		graphics.blitSprite(GuiPipeline.TEXTURED, SLOT, x - 1, y - 1, 18, 18);
	}

	/** Sunk in like a slot. @param part how much of it is full, from 0 to 1 */
	public static void bar(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final double part, final int colour) {
		graphics.fill(x, y, x + width - 1, y + height - 1, SLOT_SHADE);
		graphics.fill(x + 1, y + 1, x + width, y + height, LIGHT);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, EMPTY);
		graphics.fill(x + 1, y + 1, x + 1 + (int) Math.round(Math.clamp(part, 0.0, 1.0) * (width - 2)), y + height - 1, colour);
	}
}
