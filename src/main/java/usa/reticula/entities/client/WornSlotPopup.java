package usa.reticula.entities.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

import org.jspecify.annotations.Nullable;

import usa.reticula.entities.WornItemSlot;
import usa.reticula.mixin.CreativeSlotWrapperAccessor;
import usa.reticula.mixin.GuiGraphicsExtractorAccessor;

/**
 * Pops the hat/back/belt slot open beside the helmet/chestplate/leggings slot it belongs to while that armor slot is
 * hovered, and keeps it open while the mouse stays on the pop-up so the extra slot can be reached. The extra slots are
 * real {@link InventoryMenu} slots placed where the pop-up shows them; this only flips {@link WornItemSlot#shown}, so
 * clicks, dragging, tooltips and syncing are all vanilla's.
 * <p>
 * Drawn on the recipe book's {@code overlay_recipe} panel, the same frame vanilla uses for its recipe pop-up, on its
 * own stratum so it covers the neighbouring armor slots it overlaps; both of its slots' widgets are re-drawn on top. One per
 * screen, owned and driven by {@code AbstractContainerScreenWornSlotsMixin}. Positions are read from the screen's own
 * slots (matched through {@code CreativeSlotWrapperAccessor}), so the creative inventory's re-laid-out copies work the
 * same as the survival inventory's.
 */
public final class WornSlotPopup {
	private static final Identifier PANEL_SPRITE = Identifier.withDefaultNamespace("recipe_book/overlay_recipe");
	private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
	/** {@code overlay_recipe}'s nine-slice border. */
	private static final int PADDING = 4;
	/** Armor slot, then the worn slot that pops out of it. */
	private static final int[][] GROUPS = {
		{InventoryMenu.ARMOR_SLOT_START, WornItemSlot.HAT_MENU_SLOT},
		{InventoryMenu.ARMOR_SLOT_START + 1, WornItemSlot.BACK_MENU_SLOT},
		{InventoryMenu.ARMOR_SLOT_START + 2, WornItemSlot.BELT_MENU_SLOT}
	};

	private int open = -1;
	private @Nullable Slot openArmor;
	private @Nullable Slot openWorn;
	private boolean updated;

	/**
	 * Called each frame before the screen works out its hovered slot. {@code screenMenu} is the screen's menu, whose
	 * slots may be the creative tab's wrappers around {@code inventoryMenu}'s; mouse coordinates are relative to the GUI.
	 */
	public void update(final AbstractContainerMenu screenMenu, final InventoryMenu inventoryMenu, final double mouseX, final double mouseY) {
		if (this.open >= 0) {
			this.openArmor = screenSlot(screenMenu, inventoryMenu.getSlot(GROUPS[this.open][0]));
			this.openWorn = screenSlot(screenMenu, inventoryMenu.getSlot(GROUPS[this.open][1]));
		}
		if (this.open < 0 || !this.inPanel(mouseX, mouseY)) {
			this.open = -1;
			this.openArmor = null;
			this.openWorn = null;
			for (int group = 0; group < GROUPS.length; group++) {
				final Slot armor = screenSlot(screenMenu, inventoryMenu.getSlot(GROUPS[group][0]));
				final Slot worn = screenSlot(screenMenu, inventoryMenu.getSlot(GROUPS[group][1]));
				if (armor != null && worn != null
						&& mouseX >= armor.x - 1 && mouseX < armor.x + 17 && mouseY >= armor.y - 1 && mouseY < armor.y + 17) {
					this.open = group;
					this.openArmor = armor;
					this.openWorn = worn;
					break;
				}
			}
		}
		for (int group = 0; group < GROUPS.length; group++) {
			if (inventoryMenu.getSlot(GROUPS[group][1]) instanceof WornItemSlot worn) {
				worn.shown = group == this.open;
			}
		}
		this.updated = true;
	}

	/** For screens that don't show the player's inventory: nothing open, nothing drawn. */
	public void close() {
		this.open = -1;
		this.openArmor = null;
		this.openWorn = null;
		this.updated = false;
	}

	/**
	 * Whether {@code slot} is covered by the open pop-up at this mouse position, so it shouldn't count as hovered. Checks
	 * the cached slots are still {@code screenMenu}'s, since a creative tab switch replaces them between frames.
	 */
	public boolean covers(final AbstractContainerMenu screenMenu, final Slot slot, final double mouseX, final double mouseY) {
		return this.open >= 0 && this.openArmor != null && this.openWorn != null && screenMenu.slots.contains(this.openArmor)
				&& slot != this.openArmor && slot != this.openWorn && this.inPanel(mouseX, mouseY);
	}

	/** {@code target} itself, or the creative tab's wrapper around it; null when this screen doesn't show it. */
	private static @Nullable Slot screenSlot(final AbstractContainerMenu screenMenu, final Slot target) {
		for (final Slot slot : screenMenu.slots) {
			if (slot == target || slot instanceof CreativeSlotWrapperAccessor wrapper && wrapper.reticula$getTarget() == target) {
				return slot;
			}
		}
		return null;
	}

	private boolean inPanel(final double mouseX, final double mouseY) {
		if (this.openArmor == null || this.openWorn == null) {
			return false;
		}
		final int[] bounds = this.bounds();
		return mouseX >= bounds[0] && mouseX < bounds[2] && mouseY >= bounds[1] && mouseY < bounds[3];
	}

	/** Left, top, right, bottom around both open slots' 18px frames, GUI-relative. */
	private int[] bounds() {
		final Slot armor = this.openArmor;
		final Slot worn = this.openWorn;
		return new int[] {
			Math.min(armor.x, worn.x) - 1 - PADDING,
			Math.min(armor.y, worn.y) - 1 - PADDING,
			Math.max(armor.x, worn.x) + 17 + PADDING,
			Math.max(armor.y, worn.y) + 17 + PADDING
		};
	}

	/**
	 * Draws the open pop-up's panel and slot frames, then has {@code slotExtractor} re-draw both slots on top (their
	 * {@code SlotWidget}s handle the item, highlight and tooltip). While the mouse is on the panel, the tooltip a covered
	 * armor slot already queued is dropped first, since slot tooltips are first-come since 26.4.
	 */
	public void extract(final GuiGraphicsExtractor graphics, final int leftPos, final int topPos, final SlotExtractor slotExtractor) {
		final boolean draw = this.updated && this.open >= 0 && this.openArmor != null && this.openWorn != null;
		this.updated = false;
		if (!draw) {
			return;
		}
		if (this.inPanel(graphics.mouseX() - leftPos, graphics.mouseY() - topPos)) {
			((GuiGraphicsExtractorAccessor) graphics).reticula$setDeferredTooltip(null);
		}
		final int[] bounds = this.bounds();
		final Slot[] slots = {this.openArmor, this.openWorn};
		graphics.nextStratum();
		graphics.pose().pushMatrix();
		graphics.pose().translate(leftPos, topPos);
		graphics.blitSprite(GuiPipeline.TEXTURED, PANEL_SPRITE, bounds[0], bounds[1], bounds[2] - bounds[0], bounds[3] - bounds[1]);
		for (final Slot slot : slots) {
			graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, slot.x - 1, slot.y - 1, 18, 18);
		}
		graphics.pose().popMatrix();
		for (final Slot slot : slots) {
			slotExtractor.extract(slot);
		}
	}

	@FunctionalInterface
	public interface SlotExtractor {
		void extract(Slot slot);
	}
}
