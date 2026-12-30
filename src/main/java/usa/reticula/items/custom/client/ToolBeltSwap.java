package usa.reticula.items.custom.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.custom.ToolBeltItem;
import usa.reticula.items.custom.ToolBeltNetworking;

/**
 * Trading the hotbar with the worn tool belt, as the player sees it: on the HUD the whole bar rolls away with the
 * belt's right behind it, and in a menu, where the slots can't move, the old items drop out of them and the belt's come up
 * in their place. The server does the trade: the drop covers the wait for it, and the roll shows what it should come to.
 */
public final class ToolBeltSwap {
	private static final long ROLL_MILLIS = 150;
	private static final long DROP_MILLIS = 50;
	private static final long RISE_MILLIS = 70;
	/** How long to wait for the new items before showing whatever's there: the two rows may be the same, or the server may say no. */
	private static final long PATIENCE_MILLIS = 400;
	/** Enough to take an item and its count out of a slot. */
	private static final int DISTANCE = 18;
	private static final int BAR_HEIGHT = 22;

	/** The row that's going away, or empty when nothing's moving. */
	private static List<ItemStack> old = List.of();
	/** The row that should be coming, for the HUD to show before the server has sent it. */
	private static List<ItemStack> next = List.of();
	private static long startedAt;
	/** When the new row starts coming up, or -1 while it's still on its way. */
	private static long risesAt;

	private ToolBeltSwap() {}

	public static void start() {
		final Player player = Minecraft.getInstance().player;
		final Inventory inventory = player.getInventory();
		final NonNullList<ItemStack> stored = NonNullList.withSize(Inventory.getSelectionSize(), ItemStack.EMPTY);
		PlayerWornItems.of(player).getItem(PlayerWornItems.BELT).getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(stored);
		final List<ItemStack> hotbar = new ArrayList<>();
		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			hotbar.add(inventory.getItem(i).copy());
			if (!ToolBeltItem.canStore(hotbar.get(i))) {
				stored.set(i, hotbar.get(i));
			}
		}
		old = hotbar;
		next = stored;
		startedAt = Util.getMillis();
		risesAt = -1;
		ClientPlayNetworking.send(ToolBeltNetworking.SwapHotbarPayload.INSTANCE);
	}

	/** Draws the HUD's empty hotbar: twice over while it's rolling, the one going and the one coming. */
	public static void rollBar(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final IntConsumer draw) {
		if (!moving()) {
			draw.accept(y);
			return;
		}
		final int rolled = rolled();
		graphics.enableScissor(x, y, x + width, y + BAR_HEIGHT);
		draw.accept(y + rolled);
		draw.accept(y + rolled - BAR_HEIGHT);
		graphics.disableScissor();
	}

	/** Draws one of the HUD hotbar's items along with {@link #rollBar}. */
	public static void rollItem(final GuiGraphicsExtractor graphics, final int slot, final ItemStack stack, final int x, final int y, final Drawer draw) {
		if (!moving()) {
			draw.at(stack, y);
			return;
		}
		final int rolled = rolled();
		graphics.enableScissor(x - 2, y - 3, x + 18, y - 3 + BAR_HEIGHT);
		if (rolled < BAR_HEIGHT) {
			draw.at(old.get(slot), y + rolled);
		}
		draw.at(next.get(slot), y + rolled - BAR_HEIGHT);
		graphics.disableScissor();
	}

	/** @return how far down the bar has gone, up to its whole height */
	private static int rolled() {
		return (int) Math.round(Math.min((Util.getMillis() - startedAt) / (double) ROLL_MILLIS, 1.0) * BAR_HEIGHT);
	}

	/**
	 * Draws a hotbar slot's item in a menu, wherever it is in the swap.
	 * @param y where the stack is normally drawn
	 * @param draw draws a stack at a given y
	 */
	public static void draw(final GuiGraphicsExtractor graphics, final int slot, final ItemStack stack, final int x, final int y, final Drawer draw) {
		// What can't go in a belt stays in the hotbar.
		if (!moving() || !ToolBeltItem.canStore(old.get(slot))) {
			draw.at(stack, y);
			return;
		}
		final long now = Util.getMillis();
		final double dropped = (now - startedAt) / (double) DROP_MILLIS;
		if (dropped >= 1.0 && risesAt < 0) {
			return;
		}
		final boolean dropping = dropped < 1.0;
		final double below = dropping ? dropped : 1.0 - (now - risesAt) / (double) RISE_MILLIS;
		graphics.enableScissor(x - 1, y - 1, x + 17, y + 17);
		draw.at(dropping ? old.get(slot) : stack, y + (int) Math.round(Math.clamp(below, 0.0, 1.0) * DISTANCE));
		graphics.disableScissor();
	}

	private static boolean moving() {
		if (old.isEmpty()) {
			return false;
		}
		final long now = Util.getMillis();
		if (risesAt < 0 && (now - startedAt >= PATIENCE_MILLIS || arrived())) {
			risesAt = Math.max(now, startedAt + DROP_MILLIS);
		}
		if (risesAt >= 0 && now >= Math.max(risesAt + RISE_MILLIS, startedAt + ROLL_MILLIS)) {
			old = List.of();
			// They've made their entrance: no bounce as if they'd just been picked up.
			final Inventory inventory = Minecraft.getInstance().player.getInventory();
			for (int i = 0; i < Inventory.getSelectionSize(); i++) {
				inventory.getItem(i).setPopTime(0);
			}
		}
		return !old.isEmpty();
	}

	private static boolean arrived() {
		final Inventory inventory = Minecraft.getInstance().player.getInventory();
		for (int i = 0; i < old.size(); i++) {
			if (!ItemStack.matches(old.get(i), inventory.getItem(i))) {
				return true;
			}
		}
		return false;
	}

	@FunctionalInterface
	public interface Drawer {
		void at(ItemStack stack, int y);
	}
}
