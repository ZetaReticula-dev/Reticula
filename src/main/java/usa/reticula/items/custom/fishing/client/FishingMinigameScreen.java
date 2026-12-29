package usa.reticula.items.custom.fishing.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.fishing.FishingMinigame;
import usa.reticula.items.custom.fishing.FishingMinigameEvents;

/**
 * The fishing minigame's panel, beside the crosshair with the world still visible and running. A screen rather than a HUD
 * element so holding the button to reel can't also swing, place or throw anything. Closing it early lets the catch go.
 */
public class FishingMinigameScreen extends Screen {
	private static final Identifier PANEL = Reticula.id("fishing/panel");
	private static final Identifier NET = Reticula.id("fishing/net");
	private static final Identifier NET_COVERING = Reticula.id("fishing/net_covering");
	private static final Component HINT = Component.translatable("fishing.reticula.hint");

	private static final int PANEL_WIDTH = 44;
	private static final int PANEL_HEIGHT = 136;
	private static final int PANEL_OFFSET = 40;
	private static final int TRACK_X = 9;
	private static final int TRACK_Y = 8;
	private static final int BAR_X = 31;
	private static final int BAR_WIDTH = 5;
	private static final int BAR_LOW = 0xFFD8402F;
	private static final int BAR_MIDDLE = 0xFFE9B115;
	private static final int BAR_HIGH = 0xFF5BB43A;
	private static final int BAR_SHINE = 0x50FFFFFF;

	private final int id;
	private final FishingMinigame game;
	private final ItemStack icon;
	/** Set by any press, so a tap shorter than a tick still counts. */
	private boolean tapped;
	private boolean mouseHeld;
	private boolean keyHeld;
	private boolean resultSent;

	public FishingMinigameScreen(final int id, final FishingMinigame.Setup setup) {
		super(Component.translatable("fishing.reticula." + name(setup.kind())));
		this.id = id;
		this.game = new FishingMinigame(setup);
		this.icon = new ItemStack(icon(setup.kind()));
	}

	/** One stand-in per kind: the client is never told what is actually on the hook. */
	private static Item icon(final FishingMinigame.Kind kind) {
		return switch (kind) {
			case FISH -> ReticulaItems.LARGEMOUTH_BASS;
			case TREASURE -> Items.ENCHANTED_BOOK;
			case TRASH -> Items.LEATHER_BOOTS;
		};
	}

	private static String name(final FishingMinigame.Kind kind) {
		return switch (kind) {
			case FISH -> "fish";
			case TREASURE -> "treasure";
			case TRASH -> "trash";
		};
	}

	public static void open(final FishingMinigameEvents.StartPayload payload) {
		Minecraft.getInstance().gui.setScreen(new FishingMinigameScreen(payload.id(), payload.setup()));
	}

	/** The server already dropped this catch, so there is no result to report. */
	public static void stop(final int id) {
		if (Minecraft.getInstance().gui.screen() instanceof final FishingMinigameScreen screen && screen.id == id) {
			screen.resultSent = true;
			screen.onClose();
		}
	}

	@Override
	public void tick() {
		this.game.tick(this.mouseHeld || this.keyHeld || this.tapped);
		this.tapped = false;
		if (this.game.isOver()) {
			this.sendResult(this.game.isWon());
			this.onClose();
		}
	}

	private void sendResult(final boolean won) {
		if (!this.resultSent) {
			this.resultSent = true;
			ClientPlayNetworking.send(new FishingMinigameEvents.ResultPayload(this.id, won));
		}
	}

	@Override
	public void removed() {
		// Disconnecting removes the screen too, with nobody left to tell.
		if (this.minecraft.getConnection() != null) {
			this.sendResult(false);
		}
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		this.mouseHeld = true;
		this.tapped = true;
		return true;
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		this.mouseHeld = false;
		return true;
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (event.key() == InputConstants.KEY_SPACE) {
			this.keyHeld = true;
			this.tapped = true;
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean keyReleased(final KeyEvent event) {
		if (event.key() == InputConstants.KEY_SPACE) {
			this.keyHeld = false;
			return true;
		}
		return super.keyReleased(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		// No dimming: the bobber should stay in view.
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		final float partialTick = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		final int left = this.width / 2 + PANEL_OFFSET;
		final int top = (this.height - PANEL_HEIGHT) / 2;
		final int trackBottom = top + TRACK_Y + FishingMinigame.TRACK_HEIGHT;
		graphics.blitSprite(GuiPipeline.TEXTURED, PANEL, left, top, PANEL_WIDTH, PANEL_HEIGHT);

		final int netSize = this.game.netSize();
		// Moved through the pose rather than by rounding to whole GUI pixels, so they glide at any GUI scale.
		graphics.pose().pushMatrix();
		graphics.pose().translate(left + TRACK_X, trackBottom - this.game.netPos(partialTick) - netSize);
		graphics.blitSprite(GuiPipeline.TEXTURED, this.game.isCovered() ? NET_COVERING : NET, 0, 0, FishingMinigame.CATCH_SIZE, netSize);
		graphics.pose().popMatrix();
		graphics.pose().pushMatrix();
		graphics.pose().translate(left + TRACK_X, trackBottom - this.game.catchPos(partialTick) - FishingMinigame.CATCH_SIZE);
		graphics.fakeItem(this.icon, 0, 0);
		graphics.pose().popMatrix();

		final float progress = this.game.progress(partialTick);
		final int color = progress < 0.25F ? BAR_LOW : progress < 0.6F ? BAR_MIDDLE : BAR_HIGH;
		// Drawn full height and squashed upward from the bottom, for the same reason.
		graphics.pose().pushMatrix();
		graphics.pose().translate(left + BAR_X, trackBottom);
		graphics.pose().scale(1.0F, progress);
		graphics.fill(0, -FishingMinigame.TRACK_HEIGHT, BAR_WIDTH, 0, color);
		graphics.fill(0, -FishingMinigame.TRACK_HEIGHT, 1, 0, BAR_SHINE);
		graphics.pose().popMatrix();

		graphics.centeredText(this.font, this.title, left + PANEL_WIDTH / 2, top - 12, -1);
		graphics.centeredText(this.font, HINT, left + PANEL_WIDTH / 2, top + PANEL_HEIGHT + 4, -1);
	}
}
