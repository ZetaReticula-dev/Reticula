package usa.reticula.items.custom.client;

import java.util.List;

import net.minecraft.core.NonNullList;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * Draws the tool belt's contents with {@code ClientBundleTooltip}'s slot sprites and spacing (24px slots, items 4px in,
 * highlight back/front around the selected one). Unlike the bundle every slot is drawn, empty or not, as one row in
 * hotbar order, since the belt's slots are positional and swap with the hotbar slot-for-slot.
 */
public class ClientToolBeltTooltip implements ClientTooltipComponent {
	private static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_highlight_back");
	private static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_highlight_front");
	private static final Identifier SLOT_BACKGROUND_SPRITE = Identifier.withDefaultNamespace("container/bundle/slot_background");
	static final int SLOT_SIZE = 24;
	static final int COLUMNS = 9;
	static final int GRID_WIDTH = SLOT_SIZE * COLUMNS;
	static final int GRID_HEIGHT = SLOT_SIZE;
	static final int MARGIN_Y = 4;

	private final NonNullList<ItemStack> items = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);

	public ClientToolBeltTooltip(final ItemContainerContents contents) {
		contents.copyInto(this.items);
	}

	@Override
	public int getHeight(final Font font) {
		return GRID_HEIGHT + MARGIN_Y;
	}

	@Override
	public int getWidth(final Font font) {
		return GRID_WIDTH;
	}

	@Override
	public boolean showTooltipWithItemInHand() {
		return true;
	}

	@Override
	public void extractImage(final Font font, final int x, final int y, final int w, final int h, final GuiGraphicsExtractor graphics) {
		extractSlots(font, graphics, x + (w - GRID_WIDTH) / 2, y, this.items, -1);
	}

	/** {@code highlighted} is the slot index to draw with the bundle's selection sprites, or -1 for none. */
	static void extractSlots(final Font font, final GuiGraphicsExtractor graphics, final int x, final int y, final List<ItemStack> items,
			final int highlighted) {
		for (int i = 0; i < items.size(); i++) {
			final int drawX = x + i % COLUMNS * SLOT_SIZE;
			final int drawY = y + i / COLUMNS * SLOT_SIZE;
			final boolean hasHighlight = i == highlighted;
			graphics.blitSprite(GuiPipeline.TEXTURED, hasHighlight ? SLOT_HIGHLIGHT_BACK_SPRITE : SLOT_BACKGROUND_SPRITE,
					drawX, drawY, SLOT_SIZE, SLOT_SIZE);
			final ItemStack item = items.get(i);
			if (!item.isEmpty()) {
				graphics.item(item, drawX + 4, drawY + 4, i);
				graphics.itemDecorations(font, item, drawX + 4, drawY + 4);
			}
			if (hasHighlight) {
				graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, drawX, drawY, SLOT_SIZE, SLOT_SIZE);
			}
		}
	}
}
