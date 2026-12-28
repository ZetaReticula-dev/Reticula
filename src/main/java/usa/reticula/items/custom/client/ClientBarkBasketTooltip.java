package usa.reticula.items.custom.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

import usa.reticula.items.custom.BarkBasketItem;
import usa.reticula.items.custom.BarkBasketTooltip;

/** The bark basket's three slots as one row, drawn with the bundle's slot sprites like the tool belt's tooltip. */
public class ClientBarkBasketTooltip implements ClientTooltipComponent {
	private final List<ItemStack> slots = new ArrayList<>();
	private final int selected;

	public ClientBarkBasketTooltip(final BarkBasketTooltip tooltip) {
		this.slots.addAll(tooltip.stacks());
		while (this.slots.size() < BarkBasketItem.SLOTS) {
			this.slots.add(ItemStack.EMPTY);
		}
		this.selected = tooltip.selected();
	}

	@Override
	public int getHeight(final Font font) {
		return ClientToolBeltTooltip.GRID_HEIGHT + ClientToolBeltTooltip.MARGIN_Y;
	}

	@Override
	public int getWidth(final Font font) {
		return ClientToolBeltTooltip.SLOT_SIZE * BarkBasketItem.SLOTS;
	}

	@Override
	public void extractImage(final Font font, final int x, final int y, final int w, final int h, final GuiGraphicsExtractor graphics) {
		ClientToolBeltTooltip.extractSlots(font, graphics, x, y, this.slots, this.selected);
	}
}
