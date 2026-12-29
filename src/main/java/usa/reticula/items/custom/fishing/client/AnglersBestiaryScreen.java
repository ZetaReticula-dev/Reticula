package usa.reticula.items.custom.fishing.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.items.custom.fishing.FishBestiary;
import usa.reticula.items.custom.fishing.FishingCatches;

/**
 * The open Angler's Bestiary: every fish on the left page, the chosen one on the right. The wheel, the page arrows and the
 * arrow keys go through them one by one. A fish that was never caught shows only its shadow and where to look for it.
 */
public class AnglersBestiaryScreen extends Screen {
	private static final Identifier BACKGROUND = Reticula.id("textures/gui/guide/anglers_bestiary.png");
	private static final Identifier SLOT = Reticula.id("bestiary/slot");
	private static final Identifier SLOT_SELECTED = Reticula.id("bestiary/slot_selected");
	private static final Identifier FIGHT = Reticula.id("bestiary/fight");
	private static final Identifier FIGHT_EMPTY = Reticula.id("bestiary/fight_empty");

	private static final int WIDTH = 312;
	private static final int HEIGHT = 192;
	private static final int PAGE_WIDTH = 136;
	private static final int LEFT_PAGE_X = 14;
	private static final int RIGHT_PAGE_X = 162;
	private static final int TEXT_INSET = 4;
	private static final int TITLE_Y = 14;

	private static final int COLUMNS = 6;
	private static final int SLOT_SIZE = 20;
	private static final int SLOT_STEP = 22;
	private static final int GRID_X = LEFT_PAGE_X + (PAGE_WIDTH - (COLUMNS - 1) * SLOT_STEP - SLOT_SIZE) / 2;
	private static final int GRID_Y = 44;

	private static final int PICTURE_WIDTH = 120;
	private static final int PICTURE_HEIGHT = 58;
	private static final int PICTURE_Y = 30;
	private static final int FISH_SIZE = 48;
	private static final int FACTS_Y = 93;
	private static final int LINE_HEIGHT = 10;
	private static final int FIGHT_ICONS = 5;

	private static final int TEXT_COLOR = 0xFF3F2A14;
	private static final int TITLE_COLOR = 0xFF2A1A0A;
	private static final int MUTED_COLOR = 0xFF8C7656;
	private static final int DONE_COLOR = 0xFFB26411;
	private static final int RULE_COLOR = 0xFFB59A72;
	private static final int ROW_HOVER = 0x26603E14;
	private static final int WHITE = 0xFFFFFFFF;
	/** Multiplied over a fish's own picture, which leaves just its outline. */
	private static final int SHADOW = 0xFF000000;

	/** The fish the book was left open at. */
	private static int savedSelection;

	private int selected = savedSelection;
	private @Nullable PageButton back;
	private @Nullable PageButton forward;

	public AnglersBestiaryScreen() {
		super(Component.translatable("item.reticula.anglers_bestiary"));
	}

	private int left() {
		return (this.width - WIDTH) / 2;
	}

	private int top() {
		return (this.height - HEIGHT) / 2;
	}

	@Override
	protected void init() {
		this.back = this.addRenderableWidget(new PageButton(this.left() + RIGHT_PAGE_X + 2, this.top() + HEIGHT - 22, false, button -> this.select(this.selected - 1), true));
		this.forward = this.addRenderableWidget(new PageButton(this.left() + RIGHT_PAGE_X + PAGE_WIDTH - 25, this.top() + HEIGHT - 22, true, button -> this.select(this.selected + 1), true));
		this.select(this.selected);
		// Vanilla only sends statistics on request; the counts fill in as soon as the answer arrives.
		if (this.minecraft.getConnection() != null) {
			this.minecraft.getConnection().send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
		}
	}

	private void select(final int index) {
		this.selected = Math.clamp(index, 0, FishBestiary.ENTRIES.size() - 1);
		savedSelection = this.selected;
		if (this.back != null && this.forward != null) {
			this.back.setVisible(this.selected > 0);
			this.forward.setVisible(this.selected < FishBestiary.ENTRIES.size() - 1);
		}
	}

	/** Like {@link #select}, with the page sound the arrow buttons already make themselves. */
	private void flipTo(final int index) {
		final int before = this.selected;
		this.select(index);
		if (this.selected != before) {
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN));
		}
	}

	private int caught(final Item fish) {
		return this.minecraft.player == null ? 0 : FishBestiary.caught(this.minecraft.player.getStats(), fish);
	}

	/** The fish slot under a point, or -1. */
	private int slotAt(final double mouseX, final double mouseY) {
		final int x = Mth.floor(mouseX) - this.left() - GRID_X;
		final int y = Mth.floor(mouseY) - this.top() - GRID_Y;
		if (x < 0 || y < 0 || x % SLOT_STEP >= SLOT_SIZE || y % SLOT_STEP >= SLOT_SIZE || x / SLOT_STEP >= COLUMNS) {
			return -1;
		}
		final int index = y / SLOT_STEP * COLUMNS + x / SLOT_STEP;
		return index < FishBestiary.ENTRIES.size() ? index : -1;
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		final int slot = event.isLeftMouse() ? this.slotAt(event.x(), event.y()) : -1;
		if (slot < 0) {
			return false;
		}
		this.flipTo(slot);
		return true;
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (scrollY == 0.0) {
			return super.mouseScrolled(x, y, scrollX, scrollY);
		}
		this.flipTo(this.selected + (scrollY > 0.0 ? -1 : 1));
		return true;
	}

	@Override
	public boolean keyPressed(final KeyEvent event) {
		final int step = switch (event.key()) {
			case InputConstants.KEY_LEFT, InputConstants.KEY_PAGEUP -> -1;
			case InputConstants.KEY_RIGHT, InputConstants.KEY_PAGEDOWN -> 1;
			case InputConstants.KEY_UP -> -COLUMNS;
			case InputConstants.KEY_DOWN -> COLUMNS;
			default -> 0;
		};
		if (step == 0) {
			return super.keyPressed(event);
		}
		final int target = this.selected + step;
		if (target >= 0 && target < FishBestiary.ENTRIES.size()) {
			this.flipTo(target);
		}
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, this.left(), this.top(), 0.0F, 0.0F, WIDTH, HEIGHT, 512, 256);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		this.drawList(graphics, this.left(), this.top());
		this.drawFish(graphics, FishBestiary.ENTRIES.get(this.selected), this.left() + RIGHT_PAGE_X, this.top());
	}

	private void drawList(final GuiGraphicsExtractor graphics, final int left, final int top) {
		this.drawTitle(graphics, this.title, left + LEFT_PAGE_X, top);
		final int species = this.minecraft.player == null ? 0 : FishBestiary.speciesCaught(this.minecraft.player.getStats());
		final int total = FishBestiary.ENTRIES.size();
		this.drawCentered(graphics, Component.translatable("bestiary.reticula.progress", species, total), left + LEFT_PAGE_X, top + 31,
				species == total ? DONE_COLOR : MUTED_COLOR);

		final int hovered = this.slotAt(graphics.mouseX(), graphics.mouseY());
		for (int i = 0; i < total; i++) {
			final Item fish = FishBestiary.ENTRIES.get(i).fish();
			final int x = left + GRID_X + i % COLUMNS * SLOT_STEP;
			final int y = top + GRID_Y + i / COLUMNS * SLOT_STEP;
			graphics.blitSprite(GuiPipeline.TEXTURED, i == this.selected ? SLOT_SELECTED : SLOT, x, y, SLOT_SIZE, SLOT_SIZE);
			this.drawPicture(graphics, fish, x + 2, y + 2, 16, this.caught(fish) > 0 ? WHITE : SHADOW);
			if (i == hovered) {
				graphics.fill(x + 2, y + 2, x + 18, y + 18, ROW_HOVER);
				graphics.setTooltipForNextFrame(this.font, this.nameOf(fish), graphics.mouseX(), graphics.mouseY());
			}
		}
	}

	private void drawFish(final GuiGraphicsExtractor graphics, final FishBestiary.Entry entry, final int x, final int top) {
		final Item fish = entry.fish();
		final int caught = this.caught(fish);
		this.drawTitle(graphics, this.nameOf(fish), x, top);

		final int pictureX = x + (PAGE_WIDTH - PICTURE_WIDTH) / 2;
		graphics.blitSprite(GuiPipeline.TEXTURED, Reticula.id("bestiary/" + entry.water().sprite()), pictureX, top + PICTURE_Y, PICTURE_WIDTH, PICTURE_HEIGHT);
		this.drawPicture(graphics, fish, pictureX + (PICTURE_WIDTH - FISH_SIZE) / 2, top + PICTURE_Y + (PICTURE_HEIGHT - FISH_SIZE) / 2, FISH_SIZE,
				caught > 0 ? WHITE : SHADOW);

		final int textX = x + TEXT_INSET;
		int y = top + FACTS_Y;
		graphics.text(this.font, caught > 0 ? Component.translatable("bestiary.reticula.caught", caught) : Component.translatable("bestiary.reticula.not_caught"),
				textX, y, caught > 0 ? TEXT_COLOR : MUTED_COLOR, false);
		y += LINE_HEIGHT;

		final Component fight = Component.translatable("bestiary.reticula.fight");
		graphics.text(this.font, fight, textX, y, TEXT_COLOR, false);
		final int filled = Math.clamp(Mth.ceil(FishingCatches.difficulty(fish) * FIGHT_ICONS), 1, FIGHT_ICONS);
		for (int i = 0; i < FIGHT_ICONS; i++) {
			graphics.blitSprite(GuiPipeline.TEXTURED, i < filled ? FIGHT : FIGHT_EMPTY, textX + this.font.width(fight) + 4 + i * 9, y - 1, 8, 8);
		}
		y += LINE_HEIGHT;

		final String key = "bestiary.reticula." + BuiltInRegistries.ITEM.getKey(fish).getPath();
		y = this.drawWrapped(graphics, Component.translatable("bestiary.reticula.where", Component.translatable(key + ".where")), textX, y, TEXT_COLOR);
		final Component notes = caught > 0 ? Component.translatable(key + ".notes") : Component.translatable("bestiary.reticula.unknown_notes");
		this.drawWrapped(graphics, notes.copy().withStyle(ChatFormatting.ITALIC), textX, y + 3, MUTED_COLOR);

		this.drawCentered(graphics, Component.literal(this.selected + 1 + " / " + FishBestiary.ENTRIES.size()), x, top + HEIGHT - 19, MUTED_COLOR);
	}

	private Component nameOf(final Item fish) {
		return this.caught(fish) > 0 ? FishBestiary.name(fish) : Component.translatable("bestiary.reticula.unknown");
	}

	/** An item's flat texture, drawn straight from its file: an item model can't be blacked out. Every fish has one of its own id. */
	private void drawPicture(final GuiGraphicsExtractor graphics, final Item fish, final int x, final int y, final int size, final int color) {
		final Identifier texture = BuiltInRegistries.ITEM.getKey(fish).withPath(path -> "textures/item/" + path + ".png");
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0.0F, 0.0F, size, size, 16, 16, 16, 16, color);
	}

	private void drawTitle(final GuiGraphicsExtractor graphics, final Component text, final int x, final int top) {
		final Component bold = text.copy().withStyle(ChatFormatting.BOLD);
		this.drawCentered(graphics, bold, x, top + TITLE_Y, TITLE_COLOR);
		final int half = Math.min(PAGE_WIDTH / 2 - 8, this.font.width(bold) / 2 + 10);
		graphics.fill(x + PAGE_WIDTH / 2 - half, top + TITLE_Y + 11, x + PAGE_WIDTH / 2 + half, top + TITLE_Y + 12, RULE_COLOR);
	}

	private void drawCentered(final GuiGraphicsExtractor graphics, final Component text, final int x, final int y, final int color) {
		graphics.text(this.font, text, x + (PAGE_WIDTH - this.font.width(text)) / 2, y, color, false);
	}

	private int drawWrapped(final GuiGraphicsExtractor graphics, final Component text, final int x, final int y, final int color) {
		int lineY = y;
		for (final var line : this.font.split(text, PAGE_WIDTH - TEXT_INSET * 2)) {
			graphics.text(this.font, line, x, lineY, color, false);
			lineY += LINE_HEIGHT;
		}
		return lineY;
	}

	@Override
	public Component getNarrationMessage() {
		final Item fish = FishBestiary.ENTRIES.get(this.selected).fish();
		return CommonComponents.joinForNarration(this.getTitle(), this.nameOf(fish));
	}
}
