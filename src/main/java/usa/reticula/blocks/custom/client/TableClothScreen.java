package usa.reticula.blocks.custom.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import usa.reticula.blocks.custom.TableClothBlockEntity;
import usa.reticula.blocks.custom.TableClothMenu;

/**
 * The shop screen, drawn from fills (no texture): each row is goods, price and a Buy button for customers, with the
 * stock and earnings slots added for the owner. Stock and earnings slots are hidden for everyone else, exactly as the
 * server treats them ({@link TableClothMenu}).
 */
public class TableClothScreen extends AbstractContainerScreen<TableClothMenu> {
	private static final int PANEL = 0xFFC6C6C6;
	private static final int SLOT_DARK = 0xFF373737;
	private static final int SLOT_FILL = 0xFF8B8B8B;
	private static final int SLOT_LIGHT = 0xFFFFFFFF;
	private static final int BUTTON_X = 60;
	private static final int BUTTON_WIDTH = 44;

	private final List<SlotWidget> ownerWidgets = new ArrayList<>();
	private final List<Button> buyButtons = new ArrayList<>();

	public TableClothScreen(final TableClothMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, 176, 208);
		this.inventoryLabelY = TableClothMenu.INVENTORY_Y - 11;
	}

	@Override
	protected void init() {
		super.init();
		this.buyButtons.clear();
		for (int offer = 0; offer < TableClothBlockEntity.OFFERS; offer++) {
			final int index = offer;
			final Button button = Button.builder(Component.translatable("container.reticula.table_cloth.buy"), pressed -> {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
			}).bounds(this.leftPos + BUTTON_X, this.topPos + TableClothMenu.ROW_Y + offer * TableClothMenu.ROW_PITCH - 1, BUTTON_WIDTH, 18).build();
			this.buyButtons.add(this.addRenderableWidget(button));
		}
	}

	@Override
	protected void updateSlotWidgets() {
		final List<SlotWidget> widgets = new ArrayList<>();
		this.ownerWidgets.clear();
		for (final Slot slot : this.menu.slots) {
			final SlotWidget widget = new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft));
			if (slot.index < TableClothBlockEntity.SIZE && slot.index % TableClothBlockEntity.SLOTS_PER_OFFER > TableClothBlockEntity.PRICE) {
				this.ownerWidgets.add(widget);
			}
			widgets.add(widget);
		}
		this.setSlotWidgets(widgets);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		final int left = this.leftPos;
		final int top = this.topPos;
		graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, 0xFF000000);
		graphics.fill(left + 1, top + 1, left + this.imageWidth - 1, top + this.imageHeight - 1, SLOT_LIGHT);
		graphics.fill(left + 3, top + 3, left + this.imageWidth - 1, top + this.imageHeight - 1, SLOT_FILL);
		graphics.fill(left + 3, top + 3, left + this.imageWidth - 3, top + this.imageHeight - 3, PANEL);

		final boolean owner = this.menu.isOwner();
		for (final SlotWidget widget : this.ownerWidgets) {
			widget.setVisible(owner);
		}
		for (final Slot slot : this.menu.slots) {
			if (slot.isActive()) {
				slotFrame(graphics, left + slot.x, top + slot.y);
			}
		}

		for (int offer = 0; offer < this.buyButtons.size(); offer++) {
			final Button button = this.buyButtons.get(offer);
			final boolean configured = !this.menu.sellItem(offer).isEmpty() && !this.menu.priceItem(offer).isEmpty();
			button.setVisible(!owner);
			button.active = configured && this.menu.isForSale(offer) && this.menu.canAfford(this.minecraft.player.getInventory(), offer);
			button.setMessage(Component.translatable(!configured ? "container.reticula.table_cloth.empty"
					: this.menu.isForSale(offer) ? "container.reticula.table_cloth.buy" : "container.reticula.table_cloth.sold_out"));
		}
	}

	/** A vanilla slot (dark top-left bevel, white bottom-right, grey corners) around the 16x16 item area at {@code x, y}. */
	private static void slotFrame(final GuiGraphicsExtractor graphics, final int x, final int y) {
		graphics.fill(x - 1, y - 1, x + 16, y, SLOT_DARK);
		graphics.fill(x - 1, y, x, y + 16, SLOT_DARK);
		graphics.fill(x, y + 16, x + 17, y + 17, SLOT_LIGHT);
		graphics.fill(x + 16, y, x + 17, y + 16, SLOT_LIGHT);
		graphics.fill(x + 16, y - 1, x + 17, y, SLOT_FILL);
		graphics.fill(x - 1, y + 16, x, y + 17, SLOT_FILL);
		graphics.fill(x, y, x + 16, y + 16, SLOT_FILL);
	}
}
