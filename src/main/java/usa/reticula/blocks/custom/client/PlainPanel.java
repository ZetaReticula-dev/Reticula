package usa.reticula.blocks.custom.client;


import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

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
		for (final Slot slot : slots) {
			graphics.blitSprite(GuiPipeline.TEXTURED, SLOT, x + slot.x - 1, y + slot.y - 1, 18, 18);
		}
	}

	/** Sunk in like a slot. @param part how much of it is full, from 0 to 1 */
	public static void bar(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final double part, final int colour) {
		graphics.fill(x, y, x + width - 1, y + height - 1, SLOT_SHADE);
		graphics.fill(x + 1, y + 1, x + width, y + height, LIGHT);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, EMPTY);
		graphics.fill(x + 1, y + 1, x + 1 + (int) Math.round(Math.clamp(part, 0.0, 1.0) * (width - 2)), y + height - 1, colour);
	}
}
