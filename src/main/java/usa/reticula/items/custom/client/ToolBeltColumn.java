package usa.reticula.items.custom.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.Slot;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.client.PlainPanel;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.custom.ToolBeltContentSlot;
import usa.reticula.items.custom.ToolBeltSlots;
import usa.reticula.mixin.AbstractContainerScreenAccessor;

/**
 * The drawer that holds the worn tool belt's slots in a container screen. Closed, it's a tab with the belt on it, on the
 * window's right edge. Clicking that opens a panel over the window's right border, with the border between them
 * opened up so the two read as one, and clicking the panel's right edge puts it away. The slots themselves are ordinary
 * menu slots, which the screen draws while the drawer is open; this draws the rest, and says where it is so that
 * clicks on it don't count as outside the window, and so potion effects and JEI's item list keep off it.
 */
public final class ToolBeltColumn {
	/** Right of the slots, the same as the window has. Clicking it closes the drawer. */
	private static final int HANDLE_WIDTH = 7;
	/** Past the window's right edge, for the tab as well as the open drawer. */
	private static final int EXTRA_WIDTH = 18 - ToolBeltSlots.OVERLAP + HANDLE_WIDTH;
	/** The outline and the bevel inside it. */
	private static final int EDGE = 3;
	/** The least above and below the slots, which on a 166 tall window comes out even with it. */
	private static final int MARGIN = 2;
	/** A window up to this much taller than the column gets one its own height: any less of a step just looks like a mistake. */
	private static final int SMALL_STEP = 8;

	private static final int TAB_HEIGHT = 24;
	/** Down from the top of the drawer or the window, whichever is lower: clear of the window's rounded corner. */
	private static final int TAB_Y = 6;

	private static final int ARROW = 0xFF555555;
	private static final int ARROW_HOVERED = 0xFFFFFFFF;

	/** Kept from one screen to the next. */
	private static boolean open;

	private ToolBeltColumn() {}

	/** @return the first belt slot, or null while there's no column to show */
	private static @Nullable Slot first(final AbstractContainerScreen<?> screen) {
		final int first = ToolBeltSlots.first(screen.getMenu());
		return first >= 0 && screen.getMenu().slots.get(first).isActive() ? screen.getMenu().slots.get(first) : null;
	}

	/** Chests and shulker boxes say they're a pixel taller than what they draw. */
	private static int drawnHeight(final AbstractContainerScreen<?> screen) {
		final int height = ((AbstractContainerScreenAccessor) screen).reticula$imageHeight();
		return screen instanceof ContainerScreen || screen instanceof ShulkerBoxScreen ? height - 1 : height;
	}

	/** Whether the slots are out where they can be used, rather than put away. */
	public static boolean showsSlots(final AbstractContainerScreen<?> screen) {
		return open && first(screen) != null;
	}

	/** @return the open drawer or the tab, relative to the screen, or null without a belt. */
	public static @Nullable Rect2i panel(final AbstractContainerScreen<?> screen) {
		final Slot first = first(screen);
		if (first == null) {
			return null;
		}
		return open ? drawer(screen, first) : tab(screen, first);
	}

	private static Rect2i drawer(final AbstractContainerScreen<?> screen, final Slot first) {
		final AbstractContainerScreenAccessor window = (AbstractContainerScreenAccessor) screen;
		final int windowHeight = drawnHeight(screen);
		final int least = ToolBeltSlots.HEIGHT + 2 * MARGIN;
		final boolean level = windowHeight >= least && windowHeight <= least + SMALL_STEP;
		final int left = ToolBeltSlots.OVERLAP + EDGE;
		return new Rect2i(right(screen) - left, window.reticula$topPos() + (level ? 0 : first.y - 1 - MARGIN), left + EXTRA_WIDTH, level ? windowHeight : least);
	}

	private static Rect2i tab(final AbstractContainerScreen<?> screen, final Slot first) {
		final int top = Math.max(drawer(screen, first).getY(), ((AbstractContainerScreenAccessor) screen).reticula$topPos());
		return new Rect2i(right(screen) - EDGE, top + TAB_Y, EDGE + EXTRA_WIDTH, TAB_HEIGHT);
	}

	/** The window's right edge. */
	private static int right(final AbstractContainerScreen<?> screen) {
		final AbstractContainerScreenAccessor window = (AbstractContainerScreenAccessor) screen;
		return window.reticula$leftPos() + window.reticula$imageWidth();
	}

	/** Whether a click there opens or closes the drawer. */
	private static boolean isOnHandle(final AbstractContainerScreen<?> screen, final double mouseX, final double mouseY) {
		final Rect2i panel = panel(screen);
		return panel != null && panel.contains((int) Math.floor(mouseX), (int) Math.floor(mouseY))
				&& (!open || mouseX >= panel.getX() + panel.getWidth() - HANDLE_WIDTH);
	}

	/** @return whether the click was on the tab, or the open drawer's edge */
	public static boolean click(final AbstractContainerScreen<?> screen, final double mouseX, final double mouseY) {
		if (!isOnHandle(screen, mouseX, mouseY)) {
			return false;
		}
		open = !open;
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
		return true;
	}

	/** @return how much wider the window is with the tab or the drawer, which are the same so nothing beside them jumps */
	public static int extraWidth(final AbstractContainerScreen<?> screen) {
		return first(screen) != null ? EXTRA_WIDTH : 0;
	}

	public static void extract(final GuiGraphicsExtractor graphics, final AbstractContainerScreen<?> screen) {
		final Slot first = first(screen);
		if (first == null) {
			return;
		}
		final boolean hovered = isOnHandle(screen, graphics.mouseX(), graphics.mouseY());
		if (open) {
			extractDrawer(graphics, screen, first, hovered);
		} else {
			final Rect2i tab = tab(screen, first);
			widen(graphics, screen, tab);
			graphics.fakeItem(PlayerWornItems.of(Minecraft.getInstance().player).getItem(PlayerWornItems.BELT), right(screen) + 1, tab.getY() + (TAB_HEIGHT - 16) / 2);
		}
		if (hovered) {
			graphics.setTooltipForNextFrame(Component.translatable(open ? "gui.reticula.tool_belt.close" : "gui.reticula.tool_belt.open"), graphics.mouseX(), graphics.mouseY());
		}
	}

	private static void extractDrawer(final GuiGraphicsExtractor graphics, final AbstractContainerScreen<?> screen, final Slot first, final boolean hovered) {
		final AbstractContainerScreenAccessor window = (AbstractContainerScreenAccessor) screen;
		final Rect2i drawer = drawer(screen, first);
		final int right = drawer.getX() + drawer.getWidth();
		widen(graphics, screen, drawer);
		for (final Slot slot : screen.getMenu().slots) {
			if (slot instanceof ToolBeltContentSlot) {
				PlainPanel.slot(graphics, window.reticula$leftPos() + slot.x, window.reticula$topPos() + slot.y);
			}
		}
		// An arrow pointing back in, on the edge that closes it.
		final int middle = drawer.getY() + drawer.getHeight() / 2;
		for (int i = 0; i < 3; i++) {
			graphics.fill(right - HANDLE_WIDTH + i, middle - i, right - HANDLE_WIDTH + i + 1, middle + i + 1, hovered ? ARROW_HOVERED : ARROW);
		}
	}

	private static void widen(final GuiGraphicsExtractor graphics, final AbstractContainerScreen<?> screen, final Rect2i by) {
		final int top = ((AbstractContainerScreenAccessor) screen).reticula$topPos();
		PlainPanel.widen(graphics, right(screen), top, top + drawnHeight(screen), by.getX(), by.getY(), by.getWidth(), by.getHeight());
	}
}
