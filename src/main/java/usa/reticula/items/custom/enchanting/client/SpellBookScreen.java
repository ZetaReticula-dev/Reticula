package usa.reticula.items.custom.enchanting.client;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.enchanting.SpellBookMenu;
import usa.reticula.items.custom.enchanting.SpellTrial;
import usa.reticula.items.custom.enchanting.SpellTrial.Trial;

/**
 * The spell book's screen: the learned list (pick an enchantment, see its price, begin), then whichever trial the server
 * rolled, then the result. It only draws and forwards clicks as menu buttons; the server judges everything. Animations
 * (needle, echo playback, spark fade) run on the client's own clock from the moment the menu's {@code serial} changes.
 * <p>
 * Everything is blitted from one 512x256 sheet, {@code textures/gui/container/spell_book.png} (made by
 * {@code dev_textures/spell_book/gui_gen.py}, whose docstring maps every sprite). The rune keys, cards and spark sockets are
 * drawn sprites with their own hit boxes rather than vanilla buttons, so they match the page. The runes are letters in
 * vanilla's enchanting-table font ({@code minecraft:alt}), each in its own colour so they're easy to tell apart.
 * <p>
 * Layout: the page's printable area is x 8-208, y 19-176 (the cover, gilt corners and title rule are outside it). Each trial
 * page has its name at y 20 and a one-line rule at y 31, so play starts at y 42. Keep rule lines within {@link #TEXT_WIDTH};
 * {@code dev_textures/spell_book/mock.py} renders every page with the real font to check nothing overlaps.
 */
public class SpellBookScreen extends AbstractContainerScreen<SpellBookMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/spell_book.png");
	private static final int SHEET_WIDTH = 512;
	private static final int SHEET_HEIGHT = 256;
	private static final FontDescription ALT_FONT = new FontDescription.Resource(Identifier.withDefaultNamespace("alt"));
	private static final String RUNE_LETTERS = "abcdef";
	private static final int[] RUNE_COLORS = {0xFFB03030, 0xFF2F5FC0, 0xFF2F9A3F, 0xFFC08A1A, 0xFF8040B0, 0xFF1F9A9A};
	private static final int INK = 0xFF3F2E1E;
	private static final int INK_FAINT = 0xFF8A7656;
	private static final int CRIMSON = 0xFF7E1C29;
	private static final int ARC = 0xFFE0A020;
	private static final int NEEDLE = 0xFF6B1420;
	private static final int HIT = 0xFF2F8A2F;
	private static final int MISS = 0xFFB03030;

	private static final int WIDTH = 220;
	private static final int HEIGHT = 184;
	private static final int CENTER_X = WIDTH / 2;
	private static final int TEXT_WIDTH = 196;
	private static final int TITLE_X = 14;
	private static final int TITLE_Y = 6;
	private static final int HEADER_Y = 20;
	private static final int RULE_Y = 31;
	private static final int PLAY_Y = 42;

	private static final int LIST_X = 8;
	private static final int LIST_Y = 20;
	private static final int LIST_WIDTH = 110;
	private static final int ROW_HEIGHT = 12;
	private static final int VISIBLE_ROWS = 12;
	private static final int SIDE_X = 124;
	private static final int SIDE_WIDTH = 84;
	private static final int BEGIN_Y = 150;

	private static final int RING_Y = PLAY_Y + 54;
	private static final int RING_RADIUS = 46;
	private static final int RING_PLATE = 108;
	private static final int STOP_X = 168;
	private static final int STOP_Y = 132;
	private static final int NEEDLE_PIPS_Y = 155;

	private static final int KEY = 22;
	private static final int KEY_PITCH = 26;
	private static final int KEYS_X = CENTER_X - (SpellTrial.GLYPHS * KEY_PITCH - (KEY_PITCH - KEY)) / 2;
	private static final int CELL = 12;
	private static final int BOARD_X = 68;
	private static final int PEGS_X = BOARD_X + SpellTrial.CODE_LENGTH * CELL + 4;
	private static final int RUNE_KEYS_Y = PLAY_Y + SpellTrial.MAX_GUESSES * CELL + 4;
	private static final int CAST_X = 168;

	private static final int ECHO_WINDOW = 48;
	private static final int ECHO_WINDOW_Y = PLAY_Y + 2;
	private static final int ECHO_STATUS_Y = ECHO_WINDOW_Y + ECHO_WINDOW + 4;
	private static final int ECHO_KEYS_Y = ECHO_STATUS_Y + 13;
	private static final int ECHO_DOTS_Y = ECHO_KEYS_Y + KEY + 6;
	private static final int ECHO_ROUND_Y = ECHO_DOTS_Y + 9;

	private static final int TILE = 28;
	private static final int TILE_PITCH = 30;
	private static final int BOARD_Y = PLAY_Y + 2;
	private static final int STATUS_Y = BOARD_Y + 3 * TILE_PITCH + 6;

	private static final int SEAL_Y = 44;
	private static final int BUTTONS_Y = 152;

	private @Nullable Button beginButton;
	private @Nullable Button stopButton;
	private @Nullable Button eraseButton;
	private @Nullable Button castButton;
	private @Nullable Button againButton;
	private @Nullable Button closeButton;
	private int scrollRow;
	private int seenSerial = -1;
	private long animationStart;
	private boolean stopped;
	private double frozenTicks;
	private final int[] typed = new int[SpellTrial.CODE_LENGTH];
	private int typedCount;
	private int seenGuessCount = -1;

	public SpellBookScreen(final SpellBookMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
		this.titleLabelX = TITLE_X;
		this.titleLabelY = TITLE_Y;
	}

	@Override
	protected void init() {
		super.init();
		this.beginButton = this.addRenderableWidget(Button.builder(Component.translatable("container.reticula.spell_book.begin"),
				pressed -> this.send(SpellBookMenu.START)).bounds(this.leftPos + SIDE_X, this.topPos + BEGIN_Y, SIDE_WIDTH, 20).build());
		this.stopButton = this.addRenderableWidget(Button.builder(Component.translatable("container.reticula.spell_book.stop"),
				pressed -> this.stopNeedle()).bounds(this.leftPos + STOP_X, this.topPos + STOP_Y, 40, 18).build());
		this.castButton = this.addRenderableWidget(Button.builder(Component.translatable("container.reticula.spell_book.cast"),
				pressed -> this.cast()).bounds(this.leftPos + CAST_X, this.topPos + PLAY_Y, 40, 18).build());
		this.eraseButton = this.addRenderableWidget(Button.builder(Component.translatable("container.reticula.spell_book.erase"),
				pressed -> this.erase()).bounds(this.leftPos + CAST_X, this.topPos + PLAY_Y + 22, 40, 18).build());
		this.againButton = this.addRenderableWidget(Button.builder(Component.translatable("container.reticula.spell_book.again"),
				pressed -> this.send(SpellBookMenu.AGAIN)).bounds(this.leftPos + 26, this.topPos + BUTTONS_Y, 80, 20).build());
		this.closeButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, pressed -> this.onClose())
				.bounds(this.leftPos + 114, this.topPos + BUTTONS_Y, 80, 20).build());
	}

	private void send(final int buttonId) {
		if (this.menu.clickMenuButton(this.minecraft.player, buttonId)) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
		}
	}

	private void click() {
		this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
	}

	private static Component runeText(final int rune) {
		return Component.literal(String.valueOf(RUNE_LETTERS.charAt(rune))).withStyle(Style.EMPTY.withFont(ALT_FONT).withColor(RUNE_COLORS[rune] & 0xFFFFFF));
	}

	private static Component levelName(final SpellBookMenu.Entry entry, final int level) {
		final MutableComponent name = entry.enchantment().value().description().copy();
		if (level != 1 || entry.maxLevel() != 1) {
			name.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
		}
		return name;
	}

	private boolean playing(final Trial trial) {
		return this.menu.getState() == SpellBookMenu.STATE_PLAYING && this.menu.getTrial() == trial;
	}

	/** Ticks (fractional) on the client's clock since the last thing the server restarted. */
	private double animationTicks() {
		return (System.nanoTime() - this.animationStart) / 5.0E7;
	}

	private boolean echoPlaying() {
		return this.animationTicks() < SpellTrial.echoPlayTicks(SpellTrial.echoLength(this.menu.getRound()));
	}

	private static boolean within(final double mouseX, final double mouseY, final int x, final int y, final int width, final int height) {
		return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		final int state = this.menu.getState();
		final SpellBookMenu.Entry entry = this.menu.getSelectedEntry();
		if (this.menu.getSerial() != this.seenSerial) {
			this.seenSerial = this.menu.getSerial();
			this.animationStart = System.nanoTime();
			this.stopped = false;
		}
		if (this.menu.getRound() != this.seenGuessCount || !this.playing(Trial.RUNES)) {
			this.seenGuessCount = this.menu.getRound();
			this.typedCount = 0;
		}
		if (this.beginButton != null) {
			this.beginButton.setVisible(state == SpellBookMenu.STATE_PICK);
			this.beginButton.active = entry != null && this.menu.canAfford(entry);
		}
		if (this.stopButton != null) {
			this.stopButton.setVisible(this.playing(Trial.NEEDLE));
			this.stopButton.active = !this.stopped;
		}
		if (this.castButton != null && this.eraseButton != null) {
			this.castButton.setVisible(this.playing(Trial.RUNES));
			this.castButton.active = this.typedCount == SpellTrial.CODE_LENGTH;
			this.eraseButton.setVisible(this.playing(Trial.RUNES));
			this.eraseButton.active = this.typedCount > 0;
		}
		if (this.againButton != null && this.closeButton != null) {
			this.againButton.setVisible(state == SpellBookMenu.STATE_RESULT);
			this.againButton.active = this.minecraft.player.getMainHandItem().is(ReticulaItems.SPELL_BOOK)
					|| this.minecraft.player.getOffhandItem().is(ReticulaItems.SPELL_BOOK);
			this.closeButton.setVisible(state == SpellBookMenu.STATE_RESULT);
		}
		super.extractRenderState(graphics);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.sprite(graphics, this.leftPos, this.topPos, 0, 0, WIDTH, HEIGHT);
		switch (this.menu.getState()) {
			case SpellBookMenu.STATE_PLAYING -> {
				this.extractTrialHeader(graphics);
				switch (this.menu.getTrial()) {
					case NEEDLE -> this.extractNeedle(graphics);
					case RUNES -> this.extractRunes(graphics);
					case ECHO -> this.extractEcho(graphics);
					case PAIRS -> this.extractPairs(graphics);
					case SPARKS -> this.extractSparks(graphics);
				}
			}
			case SpellBookMenu.STATE_RESULT -> this.extractResult(graphics);
			default -> this.extractPick(graphics);
		}
	}

	private void sprite(final GuiGraphicsExtractor graphics, final int x, final int y, final int u, final int v, final int width, final int height) {
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, u, v, width, height, SHEET_WIDTH, SHEET_HEIGHT);
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, INK, false);
	}

	/** Centred text, wrapped to {@code width}, one line per 10 px from {@code y}; returns the y under the last line. */
	private int paragraph(final GuiGraphicsExtractor graphics, final Component text, final int centerX, final int y, final int width, final int color) {
		int lineY = y;
		for (final FormattedCharSequence line : this.font.split(text, width)) {
			graphics.centeredText(this.font, line, centerX, lineY, color);
			lineY += 10;
		}
		return lineY;
	}

	/** Draws a rune at {@code scale}, centred on (cx, cy). */
	private void bigRune(final GuiGraphicsExtractor graphics, final int rune, final int cx, final int cy, final float scale) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(cx, cy);
		graphics.pose().scale(scale, scale);
		graphics.centeredText(this.font, runeText(rune), 0, -4, 0xFFFFFFFF);
		graphics.pose().popMatrix();
	}

	// ---------------------------------------------------------------- pick

	private void extractPick(final GuiGraphicsExtractor graphics) {
		final List<SpellBookMenu.Entry> entries = this.menu.getEntries();
		final int listX = this.leftPos + LIST_X;
		final int listY = this.topPos + LIST_Y;
		this.sprite(graphics, listX - 1, listY - 1, 224, 0, 112, 146);
		final int mouseX = graphics.mouseX();
		final int mouseY = graphics.mouseY();
		for (int row = 0; row < VISIBLE_ROWS; row++) {
			final int index = this.scrollRow + row;
			if (index >= entries.size()) {
				break;
			}
			final int rowY = listY + row * ROW_HEIGHT;
			if (index == this.menu.getSelected()) {
				this.sprite(graphics, listX, rowY, 224, 162, LIST_WIDTH, ROW_HEIGHT);
			} else if (within(mouseX, mouseY, listX, rowY, LIST_WIDTH, ROW_HEIGHT)) {
				this.sprite(graphics, listX, rowY, 224, 148, LIST_WIDTH, ROW_HEIGHT);
			}
			final Component name = entries.get(index).enchantment().value().description();
			final int room = LIST_WIDTH - 8;
			final FormattedCharSequence clipped = this.font.width(name) > room
					? FormattedCharSequence.composite(this.font.split(name, room - this.font.width("...")).getFirst(), FormattedCharSequence.forward("...", Style.EMPTY))
					: name.getVisualOrderText();
			graphics.text(this.font, clipped, listX + 4, rowY + 2, INK, false);
		}

		final SpellBookMenu.Entry entry = this.menu.getSelectedEntry();
		if (entry == null) {
			return;
		}
		final int sideCenter = this.leftPos + SIDE_X + SIDE_WIDTH / 2;
		int lineY = this.paragraph(graphics, entry.enchantment().value().description(), sideCenter, this.topPos + LIST_Y, SIDE_WIDTH, CRIMSON) + 4;
		lineY = this.paragraph(graphics, Component.translatable("container.reticula.spell_book.up_to",
				Component.translatable("enchantment.level." + entry.maxLevel())), sideCenter, lineY, SIDE_WIDTH, INK) + 2;
		lineY = this.paragraph(graphics, Component.translatable("container.reticula.spell_book.cost", SpellTrial.cost(entry.maxLevel())), sideCenter,
				lineY, SIDE_WIDTH, this.menu.canAfford(entry) ? INK : MISS) + 8;
		this.paragraph(graphics, Component.translatable("container.reticula.spell_book.hint"), sideCenter, lineY, SIDE_WIDTH, INK_FAINT);
	}

	// ---------------------------------------------------------------- trials

	/** The trial's name and its one-line rule. */
	private void extractTrialHeader(final GuiGraphicsExtractor graphics) {
		final String key = "container.reticula.spell_book.trial." + this.menu.getTrial().key();
		graphics.centeredText(this.font, Component.translatable(key), this.leftPos + CENTER_X, this.topPos + HEADER_Y, CRIMSON);
		this.paragraph(graphics, Component.translatable(key + ".rule"), this.leftPos + CENTER_X, this.topPos + RULE_Y, TEXT_WIDTH, INK_FAINT);
	}

	/** A row of result pips (needle rounds, sparks): green hit, red miss, empty still to come. */
	private void extractPips(final GuiGraphicsExtractor graphics, final int count, final int y) {
		final int pipsX = this.leftPos + CENTER_X - (count * 10 - 3) / 2;
		for (int i = 0; i < count; i++) {
			final int u = i >= this.menu.getRound() ? 340 : this.menu.wasHit(i) ? 349 : 358;
			this.sprite(graphics, pipsX + i * 10, y, u, 126, 7, 7);
		}
	}

	private void extractNeedle(final GuiGraphicsExtractor graphics) {
		final int round = Math.min(this.menu.getRound(), SpellTrial.ROUNDS - 1);
		final int cx = this.leftPos + CENTER_X;
		final int cy = this.topPos + RING_Y;
		final int zoneStart = this.menu.getTarget();
		final int width = SpellTrial.zoneWidth(round);
		// The plate's groove is centred between its pixels 53 and 54; one pixel left/up of half puts that centre where the dots' rounding does.
		this.sprite(graphics, cx - RING_PLATE / 2 + 1, cy - RING_PLATE / 2 + 1, 340, 0, RING_PLATE, RING_PLATE);
		for (int degrees = 0; degrees < 360; degrees += 4) {
			if (SpellTrial.inZone(degrees, zoneStart, width)) {
				dot(graphics, cx, cy, RING_RADIUS, degrees, 2, ARC);
			}
		}
		final double needle = SpellTrial.angle(this.stopped ? this.frozenTicks : this.animationTicks(), round);
		for (int r = 6; r < RING_RADIUS - 4; r += 3) {
			dot(graphics, cx, cy, r, needle, 1, NEEDLE);
		}
		dot(graphics, cx, cy, RING_RADIUS, needle, 3, NEEDLE);
		this.extractPips(graphics, SpellTrial.ROUNDS, this.topPos + NEEDLE_PIPS_Y);
	}

	private static void dot(final GuiGraphicsExtractor graphics, final int cx, final int cy, final double radius, final double degrees, final int half,
			final int color) {
		final double radians = Math.toRadians(degrees);
		final int x = cx + (int) Math.round(Math.sin(radians) * radius);
		final int y = cy - (int) Math.round(Math.cos(radians) * radius);
		graphics.fill(x - half, y - half, x + half, y + half, color);
	}

	private void stopNeedle() {
		if (this.stopped || !this.playing(Trial.NEEDLE)) {
			return;
		}
		this.frozenTicks = this.animationTicks();
		this.stopped = true;
		this.send(SpellBookMenu.STOP);
	}

	/** The six rune keys in a row at {@code y}: raised parchment tiles, gilt when hovered, flat when they can't be pressed. */
	private void extractRuneKeys(final GuiGraphicsExtractor graphics, final int y, final boolean active) {
		for (int rune = 0; rune < SpellTrial.GLYPHS; rune++) {
			final int x = this.leftPos + KEYS_X + rune * KEY_PITCH;
			final int top = this.topPos + y;
			final int v = !active ? 48 : within(graphics.mouseX(), graphics.mouseY(), x, top, KEY, KEY) ? 24 : 0;
			this.sprite(graphics, x, top, 452, v, KEY, KEY);
			this.bigRune(graphics, rune, x + KEY / 2, top + KEY / 2, 2.0F);
		}
	}

	private int runeKeyAt(final double mouseX, final double mouseY, final int y) {
		for (int rune = 0; rune < SpellTrial.GLYPHS; rune++) {
			if (within(mouseX, mouseY, this.leftPos + KEYS_X + rune * KEY_PITCH, this.topPos + y, KEY, KEY)) {
				return rune;
			}
		}
		return -1;
	}

	private void extractRunes(final GuiGraphicsExtractor graphics) {
		final int boardX = this.leftPos + BOARD_X;
		final int boardY = this.topPos + PLAY_Y;
		final int guesses = this.menu.getRound();
		for (int row = 0; row < SpellTrial.MAX_GUESSES; row++) {
			final int rowY = boardY + row * CELL;
			final boolean current = row == guesses;
			final String number = String.valueOf(row + 1);
			graphics.text(this.font, number, boardX - 4 - this.font.width(number), rowY + 2, current ? INK : INK_FAINT, false);
			for (int col = 0; col < SpellTrial.CODE_LENGTH; col++) {
				final int cellX = boardX + col * CELL;
				this.sprite(graphics, cellX, rowY, current ? 354 : 340, 112, CELL, CELL);
				int rune = -1;
				if (row < guesses) {
					rune = this.menu.getGuess(row)[col];
				} else if (current && col < this.typedCount) {
					rune = this.typed[col];
				}
				if (rune >= 0) {
					graphics.centeredText(this.font, runeText(rune), cellX + CELL / 2, rowY + 2, 0xFFFFFFFF);
				}
			}
			if (row < guesses) {
				final int fb = this.menu.getFeedback(row);
				for (int peg = 0; peg < SpellTrial.CODE_LENGTH; peg++) {
					final int mark = SpellTrial.mark(fb, peg);
					final int u = mark == SpellTrial.MARK_EXACT ? 368 : mark == SpellTrial.MARK_PRESENT ? 374 : 380;
					this.sprite(graphics, this.leftPos + PEGS_X + peg * 6, rowY + 4, u, 112, 4, 4);
				}
			}
		}
		this.extractRuneKeys(graphics, RUNE_KEYS_Y, this.typedCount < SpellTrial.CODE_LENGTH);
	}

	private void type(final int rune) {
		if (this.typedCount < SpellTrial.CODE_LENGTH) {
			this.typed[this.typedCount++] = rune;
		}
	}

	private void erase() {
		if (this.typedCount > 0) {
			this.typedCount--;
		}
	}

	private void cast() {
		if (this.typedCount == SpellTrial.CODE_LENGTH) {
			this.send(SpellBookMenu.GUESS_BASE + SpellTrial.encode(this.typed));
		}
	}

	private void extractEcho(final GuiGraphicsExtractor graphics) {
		final int round = this.menu.getRound();
		final int length = SpellTrial.echoLength(round);
		final int cx = this.leftPos + CENTER_X;
		final int windowY = this.topPos + ECHO_WINDOW_Y;
		this.sprite(graphics, cx - ECHO_WINDOW / 2, windowY, 224, 176, ECHO_WINDOW, ECHO_WINDOW);
		final boolean watching = this.echoPlaying();
		if (watching) {
			final int step = SpellTrial.ECHO_SHOW_TICKS + SpellTrial.ECHO_GAP_TICKS;
			// Nothing for the lead-in, then each rune for its show ticks with a dark gap after.
			final int ticks = (int) this.animationTicks() - SpellTrial.ECHO_LEAD_TICKS;
			final int index = ticks / step;
			if (ticks >= 0 && ticks % step < SpellTrial.ECHO_SHOW_TICKS && index < length) {
				this.bigRune(graphics, this.menu.getCell(index), cx, windowY + ECHO_WINDOW / 2, 4.0F);
			}
		}
		final String status = !watching ? "your_turn" : this.animationTicks() < SpellTrial.ECHO_LEAD_TICKS ? "ready" : "watch";
		graphics.centeredText(this.font, Component.translatable("container.reticula.spell_book.echo." + status), cx,
				this.topPos + ECHO_STATUS_Y, watching ? INK_FAINT : INK);
		this.extractRuneKeys(graphics, ECHO_KEYS_Y, !watching);
		final int dotsX = cx - (length * 6 - 2) / 2;
		for (int i = 0; i < length; i++) {
			this.sprite(graphics, dotsX + i * 6, this.topPos + ECHO_DOTS_Y, i < this.menu.getAux() ? 368 : 380, 112, 4, 4);
		}
		graphics.centeredText(this.font, Component.translatable("container.reticula.spell_book.round", round + 1, SpellTrial.ROUNDS),
				cx, this.topPos + ECHO_ROUND_Y, INK_FAINT);
	}

	/** Top-left of the {@code columns} x 3 board of 28-px tiles used by pairs (4 columns) and sparks (3). */
	private int tileX(final int columns, final int index) {
		return this.leftPos + CENTER_X - (columns * TILE_PITCH - (TILE_PITCH - TILE)) / 2 + (index % columns) * TILE_PITCH;
	}

	private int tileY(final int columns, final int index) {
		return this.topPos + BOARD_Y + (index / columns) * TILE_PITCH;
	}

	private int tileAt(final int columns, final int count, final double mouseX, final double mouseY) {
		for (int i = 0; i < count; i++) {
			if (within(mouseX, mouseY, this.tileX(columns, i), this.tileY(columns, i), TILE, TILE)) {
				return i;
			}
		}
		return -1;
	}

	private void extractPairs(final GuiGraphicsExtractor graphics) {
		final int hovered = this.tileAt(4, SpellTrial.PAIR_CARDS, graphics.mouseX(), graphics.mouseY());
		for (int card = 0; card < SpellTrial.PAIR_CARDS; card++) {
			final int x = this.tileX(4, card);
			final int y = this.tileY(4, card);
			final int rune = this.menu.getCell(card);
			if (rune >= 0) {
				this.sprite(graphics, x, y, 452, 102, TILE, TILE);
				this.bigRune(graphics, rune, x + TILE / 2, y + TILE / 2, 2.0F);
			} else {
				this.sprite(graphics, x, y, card == hovered ? 482 : 452, 72, TILE, TILE);
			}
		}
		graphics.centeredText(this.font, Component.translatable("container.reticula.spell_book.pairs.status", this.menu.getHits(), SpellTrial.PAIRS,
				Math.max(0, SpellTrial.PAIR_MISTAKES - this.menu.getAux())), this.leftPos + CENTER_X, this.topPos + STATUS_Y, INK);
	}

	private void extractSparks(final GuiGraphicsExtractor graphics) {
		final int lit = this.menu.getTarget();
		final double left = lit < 0 ? 0.0 : 1.0 - this.animationTicks() / SpellTrial.sparkWindow(this.menu.getRound());
		for (int cell = 0; cell < SpellTrial.SPARK_CELLS; cell++) {
			final int x = this.tileX(3, cell);
			final int y = this.tileY(3, cell);
			this.sprite(graphics, x, y, 452, 132, TILE, TILE);
			if (cell == lit && left > 0) {
				// The flare is a centre crop of the lit sprite that shrinks as its time runs out; the sprite's bands get
				// brighter inward, so it dims as well as shrinks.
				final int inset = (int) Math.round((1.0 - left) * (TILE / 2.0 - 3));
				this.sprite(graphics, x + inset, y + inset, 482 + inset, 132 + inset, TILE - inset * 2, TILE - inset * 2);
				this.bigRune(graphics, cell % SpellTrial.GLYPHS, x + TILE / 2, y + TILE / 2, 2.0F);
			}
		}
		this.extractPips(graphics, SpellTrial.SPARKS, this.topPos + STATUS_Y);
	}

	// ---------------------------------------------------------------- result

	private void extractResult(final GuiGraphicsExtractor graphics) {
		final SpellBookMenu.Entry entry = this.menu.getSelectedEntry();
		final int level = this.menu.getResult();
		final int cx = this.leftPos + CENTER_X;
		graphics.centeredText(this.font, Component.translatable("container.reticula.spell_book.trial." + this.menu.getTrial().key()), cx,
				this.topPos + HEADER_Y, INK_FAINT);
		final boolean success = entry != null && level > 0;
		this.sprite(graphics, cx - 16, this.topPos + SEAL_Y, success ? 276 : 310, 176, 32, 32);
		int y = this.topPos + SEAL_Y + 40;
		if (success) {
			y = this.paragraph(graphics, Component.translatable("container.reticula.spell_book.success"), cx, y, TEXT_WIDTH, HIT) + 4;
			y = this.paragraph(graphics, levelName(entry, level), cx, y, TEXT_WIDTH, CRIMSON) + 6;
			if (level < entry.maxLevel()) {
				this.paragraph(graphics, Component.translatable("container.reticula.spell_book.partial",
						Component.translatable("enchantment.level." + entry.maxLevel())), cx, y, TEXT_WIDTH, INK_FAINT);
			}
		} else {
			y = this.paragraph(graphics, Component.translatable("container.reticula.spell_book.fizzle"), cx, y, TEXT_WIDTH, MISS) + 4;
			this.paragraph(graphics, Component.translatable("container.reticula.spell_book.fizzle_hint"), cx, y, TEXT_WIDTH, INK_FAINT);
		}
	}

	// ---------------------------------------------------------------- input

	private int rowAt(final double mouseX, final double mouseY) {
		final int x = this.leftPos + LIST_X;
		final int y = this.topPos + LIST_Y;
		if (!within(mouseX, mouseY, x, y, LIST_WIDTH, VISIBLE_ROWS * ROW_HEIGHT)) {
			return -1;
		}
		final int index = this.scrollRow + (int) ((mouseY - y) / ROW_HEIGHT);
		return index < this.menu.getEntries().size() ? index : -1;
	}

	private int maxScroll() {
		return Math.max(0, this.menu.getEntries().size() - VISIBLE_ROWS);
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse() && this.clickPage(event.x(), event.y())) {
			this.click();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	/** Clicks on the drawn parts of the page (list rows, rune keys, cards, sparks); buttons handle themselves. */
	private boolean clickPage(final double mouseX, final double mouseY) {
		if (this.menu.getState() == SpellBookMenu.STATE_PICK) {
			final int index = this.rowAt(mouseX, mouseY);
			if (index >= 0) {
				this.send(index);
				return true;
			}
			return false;
		}
		if (this.playing(Trial.RUNES)) {
			final int rune = this.runeKeyAt(mouseX, mouseY, RUNE_KEYS_Y);
			if (rune >= 0 && this.typedCount < SpellTrial.CODE_LENGTH) {
				this.type(rune);
				return true;
			}
		} else if (this.playing(Trial.ECHO)) {
			final int rune = this.runeKeyAt(mouseX, mouseY, ECHO_KEYS_Y);
			if (rune >= 0 && !this.echoPlaying()) {
				this.send(SpellBookMenu.ECHO_BASE + rune);
				return true;
			}
		} else if (this.playing(Trial.PAIRS)) {
			final int card = this.tileAt(4, SpellTrial.PAIR_CARDS, mouseX, mouseY);
			if (card >= 0 && this.menu.getCell(card) < 0) {
				this.send(SpellBookMenu.PAIRS_BASE + card);
				return true;
			}
		} else if (this.playing(Trial.SPARKS)) {
			final int cell = this.tileAt(3, SpellTrial.SPARK_CELLS, mouseX, mouseY);
			if (cell >= 0) {
				this.send(SpellBookMenu.SPARKS_BASE + cell);
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (this.menu.getState() == SpellBookMenu.STATE_PICK && this.maxScroll() > 0 && scrollY != 0) {
			this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, this.maxScroll());
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** Space stops the needle; in the rune trial keys 1-6 type a rune, Backspace erases and Enter casts; in the echo, 1-6 play a rune. */
	@Override
	public boolean keyPressed(final KeyEvent event) {
		final int key = event.key();
		final boolean runeKey = key >= InputConstants.KEY_1 && key < InputConstants.KEY_1 + SpellTrial.GLYPHS;
		if (this.playing(Trial.NEEDLE) && key == InputConstants.KEY_SPACE) {
			this.stopNeedle();
			return true;
		}
		if (this.playing(Trial.ECHO) && runeKey) {
			if (!this.echoPlaying()) {
				this.send(SpellBookMenu.ECHO_BASE + key - InputConstants.KEY_1);
			}
			return true;
		}
		if (this.playing(Trial.RUNES)) {
			if (runeKey) {
				this.type(key - InputConstants.KEY_1);
				return true;
			}
			if (key == InputConstants.KEY_BACKSPACE) {
				this.erase();
				return true;
			}
			if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
				this.cast();
				return true;
			}
		}
		return super.keyPressed(event);
	}
}
