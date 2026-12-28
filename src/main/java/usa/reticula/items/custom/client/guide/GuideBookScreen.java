package usa.reticula.items.custom.client.guide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.PageButton;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.client.MoltenGeometry;
import usa.reticula.items.ReticulaItems;

/**
 * A data-driven guide book ({@link GuideBook}) read like a vanilla written book: one continuous run of two-page spreads turned with
 * {@code BookViewScreen}'s page-turn arrows. The first spread is the intro and the contents; each chapter (category) then starts on
 * a fresh page with its number, name and description, and its entries run on after it like a printed book's sections: an entry
 * starts a new page only when its heading and picture (or first lines) don't fit under the last one. Paragraphs split across pages
 * keep at least two lines on each side. Contents rows and text links just jump to that page. Each book reopens where it was left.
 */
public class GuideBookScreen extends Screen {
	private static final Identifier BACKGROUND = Reticula.id("textures/gui/guide/book.png");
	private static final int WIDTH = 312;
	private static final int HEIGHT = 192;
	private static final int PAGE_WIDTH = 136;
	private static final int TEXT_INSET = 2;
	private static final int TEXT_WIDTH = PAGE_WIDTH - TEXT_INSET * 2;
	private static final int LEFT_PAGE_X = 14;
	private static final int RIGHT_PAGE_X = 162;
	private static final int CONTENT_TOP = 14;
	private static final int CONTENT_HEIGHT = 156;
	private static final int FOOTER_Y = HEIGHT - 17;

	private static final int TEXT_COLOR = 0xFF3F2A14;
	private static final int TITLE_COLOR = 0xFF2A1A0A;
	private static final int MUTED_COLOR = 0xFF8C7656;
	private static final int RULE_COLOR = 0xFFB59A72;
	private static final int ROW_HOVER = 0x26603E14;
	private static final int PANEL_COLOR = 0x14603E14;
	private static final int SLOT_SHADOW = 0xFF7A6240;
	private static final int SLOT_LIGHT = 0xFFFFF8E6;
	private static final int SLOT_FILL = 0xFFD8C7A1;
	private static final int ARROW_COLOR = 0xFF8B6B45;
	private static final int ERROR_COLOR = 0xFFA02020;
	private static final int ACCENT_COLOR = 0xFF9A4A12;
	private static final int ACCENT_LIGHT = 0xFFE08A3A;

	private final java.util.Map<GuideMultiblock, Turn> turns = new java.util.IdentityHashMap<>();
	private final java.util.List<Hit> turningBoxes = new java.util.ArrayList<>();
	private @Nullable Turn held;
	private static final int MULTIBLOCK_HEIGHT = 96;
	/** A block item's "gui" display angles, turned so a structure's front (south) face is at the lower left. */
	private static final float MULTIBLOCK_YAW = 45.0F;
	private static final float MULTIBLOCK_PITCH = 30.0F;
	private static final int SPOTLIGHT_HEIGHT = 40;
	private static final long RECIPE_FLIP_MILLIS = 2000L;
	/** Lines of text an entry needs room for under its heading before its picture may float to the next page. */
	private static final int FLOAT_MIN_LINES = 4;
	private static final int ROW_WIDGET_HEIGHT = 20;
	private static final int WIDGET_GAP = 6;
	/** Room left under an image for at least a few lines of its text. */
	private static final int IMAGE_MAX_HEIGHT = CONTENT_HEIGHT - 19 - WIDGET_GAP - 3 * GuideText.LINE_HEIGHT;

	/** The spread each book was left open at. */
	private static final Map<Identifier, Integer> SAVED_SPREAD = new HashMap<>();

	private final Identifier bookId;
	private final @Nullable GuideBook book;
	private int spread;
	private List<List<Placed>> pages = List.of();
	/** First page of each category and entry, by id, for contents rows and links. */
	private final Map<Identifier, Integer> pageOf = new HashMap<>();
	private final Map<Identifier, GuideRecipes.View> recipeViews = new HashMap<>();
	private final List<Hit> hits = new ArrayList<>();
	private @Nullable PageButton forward;
	private @Nullable PageButton back;
	private ItemStack hoveredItem = ItemStack.EMPTY;
	private @Nullable Component hoveredText;

	public GuideBookScreen(final Identifier bookId) {
		super(Component.empty());
		this.bookId = bookId;
		this.book = GuideBookLoader.get(bookId);
		this.spread = SAVED_SPREAD.getOrDefault(bookId, 0);
		GuideStacks.clearCache();
	}

	@Override
	public Component getTitle() {
		return this.book == null ? Component.literal(this.bookId.toString()) : Component.translatable(this.book.title());
	}

	private int left() {
		return (this.width - WIDTH) / 2;
	}

	private int top() {
		return (this.height - HEIGHT) / 2;
	}

	private int spreadCount() {
		return Math.max(1, (this.pages.size() + 1) / 2);
	}

	@Override
	protected void init() {
		this.back = this.addRenderableWidget(new PageButton(this.left() + 16, this.top() + HEIGHT - 20, false, button -> this.turn(-1), true));
		this.forward = this.addRenderableWidget(new PageButton(this.left() + WIDTH - 39, this.top() + HEIGHT - 20, true, button -> this.turn(1), true));
		this.layout();
	}

	private void turn(final int delta) {
		this.setSpread(this.spread + delta);
	}

	private void setSpread(final int spread) {
		this.spread = Math.clamp(spread, 0, this.spreadCount() - 1);
		if (this.back != null && this.forward != null) {
			this.back.setVisible(this.spread > 0);
			this.forward.setVisible(this.spread < this.spreadCount() - 1);
		}
	}

	private void jumpTo(final Identifier target) {
		final Integer page = this.pageOf.get(target);
		if (page != null) {
			this.setSpread(page / 2);
		}
	}

	@Override
	public void removed() {
		SAVED_SPREAD.put(this.bookId, this.spread);
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void layout() {
		final Pager pager = new Pager();
		this.pageOf.clear();
		if (this.book == null) {
			pager.add(this.heading(Component.literal(this.bookId.toString()), true));
			this.text(pager, "guide.reticula.missing_book");
		} else {
			pager.add(this.heading(Component.translatable(this.book.title()), true));
			if (this.book.landingText() != null) {
				this.text(pager, this.book.landingText());
			}
			pager.newPage();
			pager.add(this.heading(Component.translatable("guide.reticula.contents"), true));
			for (final GuideCategory category : this.book.categories()) {
				pager.add(new Row(category.icon(), Component.translatable(category.name()), category.id()));
			}
			int chapter = 0;
			for (final GuideCategory category : this.book.categories()) {
				chapter++;
				this.pageOf.put(category.id(), pager.startPage());
				pager.add(new ChapterLabel(Component.translatable("guide.reticula.chapter", chapter)));
				pager.add(this.heading(Component.translatable(category.name()), true));
				if (category.description() != null) {
					this.text(pager, category.description());
				}
				pager.add(new Gap(WIDGET_GAP));
				for (int i = 0; i < category.entries().size(); i++) {
					this.layoutEntry(pager, category.entries().get(i), i > 0);
				}
			}
		}
		this.pages = pager.finish();
		this.setSpread(this.spread);
	}

	/**
	 * Lays an entry out after whatever is already on the page. Each of its pages opens with a group that must not be split: the
	 * entry's heading (first page only), the page's title and its picture, plus room for two lines of text. If that doesn't fit
	 * but the heading and a few lines do, the picture floats like a printed book's figure: the text starts here and the picture
	 * goes to the top of the next page. Otherwise the whole group moves to the next page. A divider is drawn only between
	 * entries sharing a page. A recipe page's rows are separate blocks after the first, so a page of four infusing recipes
	 * (taller than a page under its heading) runs on to the next page instead of off the bottom of this one.
	 */
	private void layoutEntry(final Pager pager, final GuideEntry entry, final boolean divider) {
		for (int i = 0; i < entry.pages().size(); i++) {
			final GuidePage page = entry.pages().get(i);
			final List<Block> opening = new ArrayList<>();
			if (i == 0) {
				opening.add(this.heading(Component.translatable(entry.name()), false));
			}
			if (page.title() != null) {
				opening.add(new Subheading(this.font.split(Component.translatable(page.title()).copy().withStyle(ChatFormatting.BOLD), TEXT_WIDTH)));
			}
			final List<Widget> widgets = this.widgets(page);
			final int widgetHeight = widgets.isEmpty() ? 0 : widgets.getFirst().height();
			if (!widgets.isEmpty()) {
				opening.add(widgets.getFirst());
			}
			final int textNeed = page.text() == null ? 0 : (widgetHeight > 0 ? WIDGET_GAP : 0) + 2 * GuideText.LINE_HEIGHT;
			final @Nullable Block lead = i == 0 && divider ? new Divider() : i > 0 ? new Gap(WIDGET_GAP * 2) : null;
			final int leadHeight = lead == null || pager.isEmpty() ? 0 : lead.height();
			int openingHeight = 0;
			for (final Block block : opening) {
				openingHeight += block.height();
			}
			final boolean floats = widgets.size() == 1 && page.text() != null && !pager.isEmpty()
					&& leadHeight + openingHeight + textNeed > pager.remaining()
					&& leadHeight + openingHeight - widgetHeight + FLOAT_MIN_LINES * GuideText.LINE_HEIGHT <= pager.remaining();
			if (floats) {
				final Block widget = opening.removeLast();
				pager.floatToNextPage(widget, new Gap(WIDGET_GAP));
			}
			final int page0 = pager.keepTogether(opening, floats ? 0 : textNeed, lead);
			if (i == 0) {
				this.pageOf.put(entry.id(), page0);
			}
			for (int w = 1; w < widgets.size(); w++) {
				pager.add(new Gap(WIDGET_GAP));
				pager.add(widgets.get(w));
			}
			if (page.text() != null) {
				if (widgetHeight > 0 && !floats) {
					pager.add(new Gap(WIDGET_GAP));
				}
				this.text(pager, page.text());
			}
			pager.placeFloats();
		}
	}

	/** Adds text a paragraph at a time, so a paragraph split over two pages leaves at least two of its lines on each. */
	private void text(final Pager pager, final String keyOrText) {
		final List<List<Line>> paragraphs = new ArrayList<>();
		List<Line> paragraph = new ArrayList<>();
		for (final GuideText.Piece piece : GuideText.layout(this.font, keyOrText, TEXT_WIDTH, this.bookId.getNamespace())) {
			if (piece.line() == null) {
				paragraphs.add(paragraph);
				paragraph = new ArrayList<>();
			} else {
				paragraph.add(new Line(piece.line()));
			}
		}
		paragraphs.add(paragraph);
		boolean first = true;
		for (final List<Line> lines : paragraphs) {
			if (lines.isEmpty()) {
				continue;
			}
			if (!first) {
				pager.add(new Gap(GuideText.PARAGRAPH_GAP));
			}
			first = false;
			final int fit = pager.remaining() / GuideText.LINE_HEIGHT;
			int split = lines.size();
			if (lines.size() > fit) {
				split = Math.min(fit, lines.size() - 2);
				if (split < 2) {
					split = 0;
				}
			}
			for (int i = 0; i < lines.size(); i++) {
				if (i == split && split > 0) {
					pager.newPage();
				} else if (i == 0 && split == 0) {
					pager.newPage();
				}
				pager.add(lines.get(i));
			}
		}
	}

	/** A wrapped heading: long chapter and entry names take two lines instead of running off the page. */
	private Heading heading(final Component text, final boolean main) {
		return new Heading(this.font.split(text.copy().withStyle(ChatFormatting.BOLD), PAGE_WIDTH - 8), main);
	}

	/** The page's picture as blocks: one per recipe row (see {@link #recipeGroups}), one for any other picture, none for text. */
	private List<Widget> widgets(final GuidePage page) {
		return switch (page) {
			case GuidePage.Text text -> List.of();
			case GuidePage.Recipe recipe -> {
				final List<List<GuideRecipes.View>> groups = this.recipeGroups(recipe);
				final List<Widget> widgets = new ArrayList<>();
				for (int group = 0; group < groups.size(); group++) {
					widgets.add(new Widget(page, groups.get(group).getFirst().height(), group));
				}
				yield widgets;
			}
			case GuidePage.Multiblock multiblock -> List.of(new Widget(page, MULTIBLOCK_HEIGHT, -1));
			case GuidePage.Spotlight spotlight -> List.of(new Widget(page, SPOTLIGHT_HEIGHT, -1));
			case GuidePage.Process process -> List.of(new Widget(page, process.rows().size() * (ROW_WIDGET_HEIGHT + 2) - 2, -1));
			case GuidePage.Bench bench -> List.of(new Widget(page, bench.rows().size() * (ROW_WIDGET_HEIGHT + 2) - 2, -1));
			case GuidePage.Image image -> List.of(new Widget(page, imageSize(image)[1], -1));
		};
	}

	/**
	 * The size an image page draws at: its JSON {@code width}/{@code height} if given, else the PNG's own size. A picture smaller than
	 * the page is scaled up by a whole number (pixel art stays square); a bigger one (a high-resolution render or screenshot) is
	 * scaled down to fit, which is what makes it look sharp.
	 */
	private static int[] imageSize(final GuidePage.Image image) {
		if (image.width() > 0 && image.height() > 0) {
			return new int[] {image.width(), image.height()};
		}
		final float fit = Math.min((float) PAGE_WIDTH / image.fileWidth(), (float) IMAGE_MAX_HEIGHT / image.fileHeight());
		final float scale = fit >= 1.0F ? (float) Math.floor(fit) : fit;
		return new int[] {Math.max(1, Math.round(image.fileWidth() * scale)), Math.max(1, Math.round(image.fileHeight() * scale))};
	}

	private GuideRecipes.View recipe(final Identifier id) {
		return this.recipeViews.computeIfAbsent(id, GuideRecipes::view);
	}

	/**
	 * A recipe page's recipes as drawn: back-to-back crafting recipes share one grid that flips between them (the brick and
	 * mud brick versions of a part, say), so a page of variants costs one grid's height; every other recipe gets its own row.
	 */
	private List<List<GuideRecipes.View>> recipeGroups(final GuidePage.Recipe recipe) {
		final List<List<GuideRecipes.View>> groups = new ArrayList<>();
		for (final Identifier id : recipe.recipes()) {
			final GuideRecipes.View view = this.recipe(id);
			if (view instanceof GuideRecipes.Crafting && !groups.isEmpty() && groups.getLast().getFirst() instanceof GuideRecipes.Crafting) {
				groups.getLast().add(view);
			} else {
				groups.add(new ArrayList<>(List.of(view)));
			}
		}
		return groups;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, this.book != null && this.book.background() != null ? this.book.background() : BACKGROUND, this.left(), this.top(), 0.0F, 0.0F, WIDTH, HEIGHT, 512, 256);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		this.hoveredItem = ItemStack.EMPTY;
		this.hoveredText = null;
		this.hits.clear();
		this.turningBoxes.clear();
		final int mouseX = graphics.mouseX();
		final int mouseY = graphics.mouseY();
		for (int side = 0; side < 2; side++) {
			final int index = this.spread * 2 + side;
			final int x = this.left() + (side == 0 ? LEFT_PAGE_X : RIGHT_PAGE_X);
			if (index < this.pages.size()) {
				for (final Placed placed : this.pages.get(index)) {
					this.drawBlock(graphics, placed.block(), x, this.top() + CONTENT_TOP + placed.y(), mouseX, mouseY);
				}
				if (index > 0) {
					final Component number = Component.literal(String.valueOf(index + 1));
					graphics.text(this.font, number, x + (PAGE_WIDTH - this.font.width(number)) / 2, this.top() + FOOTER_Y, MUTED_COLOR, false);
				}
			}
		}
		if (!this.hoveredItem.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, this.hoveredItem, mouseX, mouseY);
		} else if (this.hoveredText != null) {
			graphics.setTooltipForNextFrame(this.font, this.hoveredText, mouseX, mouseY);
		}
	}

	private void drawBlock(final GuiGraphicsExtractor graphics, final Block block, final int x, final int y, final int mouseX, final int mouseY) {
		switch (block) {
			case Heading heading -> {
				final int centre = x + PAGE_WIDTH / 2;
				int width = 0;
				int lineY = y + 1;
				for (final FormattedCharSequence line : heading.lines()) {
					final int lineWidth = this.font.width(line);
					graphics.text(this.font, line, centre - lineWidth / 2, lineY, TITLE_COLOR, false);
					width = Math.max(width, lineWidth);
					lineY += GuideText.LINE_HEIGHT;
				}
				// The rules sit under the last line; ruleY is where a one-line heading's top would be.
				final int ruleY = lineY - GuideText.LINE_HEIGHT - 1;
				final int half = Math.min(PAGE_WIDTH / 2 - 8, width / 2 + 10);
				graphics.fill(centre - half, ruleY + 12, centre + half, ruleY + 13, RULE_COLOR);
				if (heading.main()) {
					// A chapter title gets a double rule with a rivet in the middle, like a strap across the page.
					graphics.fill(centre - half, ruleY + 14, centre + half, ruleY + 15, RULE_COLOR);
					graphics.fill(centre - 2, ruleY + 11, centre + 2, ruleY + 16, ACCENT_COLOR);
					graphics.fill(centre - 1, ruleY + 12, centre + 1, ruleY + 13, ACCENT_LIGHT);
				}
			}
			case Subheading subheading -> {
				int lineY = y + 1;
				for (final FormattedCharSequence line : subheading.lines()) {
					graphics.text(this.font, line, x + TEXT_INSET, lineY, GuideText.HIGHLIGHT_COLOR, false);
					lineY += GuideText.LINE_HEIGHT;
				}
			}
			case ChapterLabel label -> {
				final int width = this.font.width(label.text());
				graphics.text(this.font, label.text(), x + (PAGE_WIDTH - width) / 2, y + 1, MUTED_COLOR, false);
			}
			case Divider divider -> {
				// Two short rules either side of a little anvil-ish diamond.
				final int centre = x + PAGE_WIDTH / 2;
				final int mid = y + divider.height() / 2;
				graphics.fill(centre - 30, mid, centre - 5, mid + 1, RULE_COLOR);
				graphics.fill(centre + 5, mid, centre + 30, mid + 1, RULE_COLOR);
				for (int i = 0; i < 3; i++) {
					graphics.fill(centre - 3 + i, mid - i, centre + 3 - i, mid + 1 + i, ACCENT_COLOR);
				}
			}
			case Line line -> {
				final GuideText.@Nullable Callout callout = line.line().callout();
				if (callout != null) {
					final int top = y - (line.line().first() ? 3 : 1);
					final int bottom = y + (line.line().last() ? 11 : 9);
					graphics.fill(x, top, x + PAGE_WIDTH, bottom, callout.background);
					graphics.fill(x, top, x + 2, bottom, callout.color);
				}
				final int textX = x + TEXT_INSET + line.line().indent();
				if (line.line().bullet()) {
					graphics.text(this.font, Component.literal("•"), x + TEXT_INSET + 1, y, GuideText.HIGHLIGHT_COLOR, false);
				}
				graphics.text(this.font, line.line().text(), textX, y, TEXT_COLOR, false);
				for (final GuideText.Link link : line.line().links()) {
					final int x0 = textX + link.x0();
					final int x1 = textX + link.x1();
					this.hits.add(new Hit(x0, y - 1, x1, y + 9, () -> this.jumpTo(link.entry())));
					if (within(mouseX, mouseY, x0, y - 1, x1, y + 9) && this.book != null) {
						final GuideEntry entry = this.book.entries().get(link.entry());
						this.hoveredText = entry == null
								? Component.translatable("guide.reticula.missing_entry", link.entry().toString()).withStyle(ChatFormatting.RED)
								: Component.translatable(entry.name());
					}
				}
			}
			case Gap gap -> {
			}
			case Row row -> {
				final boolean hovered = within(mouseX, mouseY, x, y, x + PAGE_WIDTH, y + row.height());
				if (hovered) {
					graphics.fill(x, y, x + PAGE_WIDTH, y + row.height(), ROW_HOVER);
				}
				final ItemStack icon = GuideStacks.first(row.icon());
				if (!icon.isEmpty()) {
					graphics.fakeItem(icon, x + TEXT_INSET + 1, y + 1);
				}
				final Integer page = this.pageOf.get(row.target());
				final Component number = Component.literal(page == null ? "" : String.valueOf(page + 1));
				graphics.text(this.font, number, x + PAGE_WIDTH - TEXT_INSET - this.font.width(number), y + 5, MUTED_COLOR, false);
				// A name too long for the row is cut short with "..." rather than running into the page number.
				final int room = PAGE_WIDTH - TEXT_INSET * 2 - 22 - this.font.width(number) - 4;
				final FormattedCharSequence label = this.font.width(row.label()) <= room ? row.label().getVisualOrderText()
						: FormattedCharSequence.composite(this.font.split(row.label(), room - this.font.width("...")).getFirst(), FormattedCharSequence.forward("...", Style.EMPTY));
				graphics.text(this.font, label, x + TEXT_INSET + 22, y + 5, hovered ? GuideText.LINK_COLOR : TEXT_COLOR, false);
				this.hits.add(new Hit(x, y, x + PAGE_WIDTH, y + row.height(), () -> this.jumpTo(row.target())));
			}
			case Widget widget -> this.drawWidget(graphics, widget, x, y, mouseX, mouseY);
		}
	}

	private void drawWidget(final GuiGraphicsExtractor graphics, final Widget widget, final int x, final int y, final int mouseX, final int mouseY) {
		switch (widget.page()) {
			case GuidePage.Text text -> {
			}
			case GuidePage.Recipe recipe -> {
				final List<GuideRecipes.View> group = this.recipeGroups(recipe).get(widget.group());
				final int shown = (int) (Util.getMillis() / RECIPE_FLIP_MILLIS % group.size());
				this.drawRecipe(graphics, group.get(shown), x, y, mouseX, mouseY);
				if (group.size() > 1) {
					// One dot per recipe in the grid, the one showing filled, so it's clear the grid flips.
					final int dotsX = x + (PAGE_WIDTH - (group.size() * 5 - 2)) / 2;
					for (int i = 0; i < group.size(); i++) {
						graphics.fill(dotsX + i * 5, y + 57, dotsX + i * 5 + 3, y + 60, i == shown ? ACCENT_COLOR : RULE_COLOR);
					}
				}
			}
			case GuidePage.Multiblock multiblock -> this.drawMultiblock(graphics, multiblock.multiblock(), x, y);
			case GuidePage.Spotlight spotlight -> {
				final int boxX = x + (PAGE_WIDTH - 36) / 2;
				this.drawSlotFrame(graphics, boxX, y + 2, 36);
				final ItemStack stack = GuideStacks.current(GuideStacks.resolve(spotlight.item()));
				graphics.pose().pushMatrix();
				graphics.pose().translate(boxX + 2, y + 4);
				graphics.pose().scale(2.0F, 2.0F);
				graphics.fakeItem(stack, 0, 0);
				graphics.pose().popMatrix();
				if (within(mouseX, mouseY, boxX, y + 2, boxX + 36, y + 38) && !stack.isEmpty()) {
					this.hoveredItem = stack;
				}
			}
			case GuidePage.Process process -> {
				int rowY = y;
				for (final GuidePage.ProcessRow row : process.rows()) {
					this.drawCells(graphics, List.of(new SlotCell(GuideStacks.resolve(row.from())), new IconCell(GuideStacks.first(row.at())), new ArrowCell(),
							new SlotCell(GuideStacks.resolve(row.to()))), x, rowY, mouseX, mouseY);
					rowY += ROW_WIDGET_HEIGHT + 2;
				}
			}
			case GuidePage.Bench bench -> {
				int rowY = y;
				for (final GuidePage.BenchRow row : bench.rows()) {
					final List<Cell> cells = new ArrayList<>();
					cells.add(new SlotCell(GuideStacks.resolve(row.pattern())));
					if (row.material() != null) {
						cells.add(new SlotCell(GuideStacks.resolve(row.material())));
					}
					cells.add(new IconCell(new ItemStack(ReticulaItems.TOOL_BENCH)));
					cells.add(new ArrowCell());
					cells.add(new SlotCell(GuideStacks.resolve(row.result())));
					this.drawCells(graphics, cells, x, rowY, mouseX, mouseY);
					rowY += ROW_WIDGET_HEIGHT + 2;
				}
			}
			case GuidePage.Image image -> {
				final int[] size = imageSize(image);
				graphics.blit(GuiPipeline.TEXTURED, image.texture(), x + (PAGE_WIDTH - size[0]) / 2, y, 0.0F, 0.0F, size[0], size[1], size[0], size[1]);
			}
		}
	}

	private void drawRecipe(final GuiGraphicsExtractor graphics, final GuideRecipes.View view, final int x, final int y, final int mouseX, final int mouseY) {
		switch (view) {
			case GuideRecipes.Crafting crafting -> {
				// 3x3 grid, arrow, then a large result slot, centred as one group like the crafting table screen.
				final int gridX = x + (PAGE_WIDTH - (54 + 6 + 22 + 6 + 26)) / 2;
				for (int i = 0; i < 9; i++) {
					this.drawSlot(graphics, crafting.grid().get(i), gridX + i % 3 * 18, y + 1 + i / 3 * 18, mouseX, mouseY);
				}
				this.drawArrow(graphics, gridX + 60, y + 20);
				if (crafting.shapeless() && within(mouseX, mouseY, gridX + 60, y + 20, gridX + 82, y + 36)) {
					this.hoveredText = Component.translatable("guide.reticula.shapeless");
				}
				final int resultX = gridX + 88;
				this.drawSlotFrame(graphics, resultX, y + 15, 26);
				this.drawItem(graphics, GuideStacks.current(crafting.result()), resultX + 5, y + 20, mouseX, mouseY);
			}
			case GuideRecipes.Smelting smelting -> this.drawCells(graphics,
					List.of(new SlotCell(smelting.input()), new IconCell(smelting.station()), new ArrowCell(), new SlotCell(smelting.result())), x, y, mouseX, mouseY);
			case GuideRecipes.Casting casting -> {
				final List<Cell> cells = new ArrayList<>();
				if (!casting.cast().isEmpty()) {
					cells.add(new SlotCell(casting.cast()));
				}
				cells.add(new MetalCell(casting.metal(), casting.amount()));
				cells.add(new IconCell(casting.station()));
				cells.add(new ArrowCell());
				cells.add(new SlotCell(casting.result()));
				this.drawCells(graphics, cells, x, y, mouseX, mouseY);
			}
			case GuideRecipes.Infusing infusing -> {
				this.drawCells(graphics, List.of(new SlotCell(List.of(infusing.lapis())), new SlotCell(List.of(infusing.bottles())), new IconCell(infusing.station()),
						new ArrowCell(), new SlotCell(List.of(infusing.result()))), x, y, mouseX, mouseY);
				final Component cost = Component.translatable("guide.reticula.infusing_cost", infusing.experience(), infusing.bookshelves());
				graphics.text(this.font, cost, x + (PAGE_WIDTH - this.font.width(cost)) / 2, y + 21, MUTED_COLOR, false);
			}
			case GuideRecipes.Pot pot -> {
				// Ingredients two across and three down, like the pot's own screen; station over the arrow, bowl or bottle under it.
				final int gridX = x + (PAGE_WIDTH - (36 + 6 + 22 + 6 + 26)) / 2;
				for (int i = 0; i < 6; i++) {
					this.drawSlot(graphics, i < pot.ingredients().size() ? pot.ingredients().get(i) : List.of(), gridX + i % 2 * 18, y + 1 + i / 2 * 18, mouseX,
							mouseY);
				}
				this.drawItem(graphics, pot.station(), gridX + 45, y + 2, mouseX, mouseY);
				this.drawArrow(graphics, gridX + 42, y + 20);
				if (!pot.container().isEmpty()) {
					this.drawSlot(graphics, pot.container(), gridX + 44, y + 37, mouseX, mouseY);
				}
				final int resultX = gridX + 70;
				this.drawSlotFrame(graphics, resultX, y + 15, 26);
				this.drawItem(graphics, GuideStacks.current(pot.result()), resultX + 5, y + 20, mouseX, mouseY);
			}
			case GuideRecipes.Cutting cutting -> {
				final List<Cell> cells = new ArrayList<>(List.of(new SlotCell(cutting.input()), new IconCell(cutting.station()), new ArrowCell()));
				for (final ItemStack result : cutting.results()) {
					cells.add(new SlotCell(List.of(result)));
				}
				this.drawCells(graphics, cells, x, y, mouseX, mouseY);
			}
			case GuideRecipes.Missing missing -> graphics.text(this.font,
					Component.translatable("guide.reticula.missing_recipe", missing.id().toString()), x + TEXT_INSET, y, ERROR_COLOR, false);
		}
	}

	/** One row of slots, icons and arrows, centred on the page; every cell is 18 px tall, drawn 1 px down in a 20 px row. */
	private void drawCells(final GuiGraphicsExtractor graphics, final List<Cell> cells, final int x, final int y, final int mouseX, final int mouseY) {
		int width = -4;
		for (final Cell cell : cells) {
			width += cell.width() + 4;
		}
		int cellX = x + (PAGE_WIDTH - width) / 2;
		for (final Cell cell : cells) {
			switch (cell) {
				case SlotCell slot -> this.drawSlot(graphics, slot.stacks(), cellX, y + 1, mouseX, mouseY);
				case IconCell icon -> this.drawItem(graphics, icon.stack(), cellX, y + 2, mouseX, mouseY);
				case ArrowCell arrow -> this.drawArrow(graphics, cellX, y + 2);
				case MetalCell metal -> {
					this.drawSlotFrame(graphics, cellX, y + 1, 18);
					// The molten texture is 20 animation frames stacked vertically; step through them at its own 4 ticks a frame.
					final int frame = (int) (Util.getMillis() / 200L % 20L);
					graphics.blit(GuiPipeline.TEXTURED, MoltenGeometry.textureId(metal.metal()).withPath(path -> "textures/" + path + ".png"), cellX + 1, y + 2,
							0.0F, frame * 16.0F, 16, 16, 16, 320);
					if (within(mouseX, mouseY, cellX, y + 1, cellX + 18, y + 19)) {
						this.hoveredText = Component.translatable("guide.reticula.molten_amount", metal.metal().displayName(), metal.amount());
					}
				}
			}
			cellX += cell.width() + 4;
		}
	}

	/** A fixed-angle 3D picture of the structure from its real block models, sized to fit the box. */
	private void drawMultiblock(final GuiGraphicsExtractor graphics, final GuideMultiblock multiblock, final int x, final int y) {
		final int boxBottom = y + MULTIBLOCK_HEIGHT;
		graphics.fill(x, y, x + PAGE_WIDTH, boxBottom, PANEL_COLOR);
		final float footprint = (float) Math.sqrt(multiblock.sizeX() * multiblock.sizeX() + multiblock.sizeZ() * multiblock.sizeZ());
		final float pitch = (float) Math.toRadians(MULTIBLOCK_PITCH);
		final float tall = multiblock.sizeY() * (float) Math.cos(pitch) + footprint * (float) Math.sin(pitch);
		final float scale = 0.92F * Math.min((PAGE_WIDTH - 4) / Math.max(1.0F, footprint), (MULTIBLOCK_HEIGHT - 4) / Math.max(1.0F, tall));
		final Turn turn = multiblock.turns() ? this.turns.computeIfAbsent(multiblock, key -> new Turn()) : null;
		if (turn != null) {
			turn.advance();
			this.turningBoxes.add(new Hit(x, y, x + PAGE_WIDTH, boxBottom, () -> this.held = turn));
		}
		graphics.guiRenderState.addPicturesInPictureState(new MultiblockRenderState(multiblock.blocks(), multiblock.sizeX() / 2.0F,
				multiblock.sizeY() / 2.0F, multiblock.sizeZ() / 2.0F, turn == null ? MULTIBLOCK_YAW : turn.yaw, turn == null ? MULTIBLOCK_PITCH : turn.pitch, x + 1, y + 1, x + PAGE_WIDTH - 1, boxBottom - 1, scale));
	}

	private void drawSlot(final GuiGraphicsExtractor graphics, final List<ItemStack> stacks, final int x, final int y, final int mouseX, final int mouseY) {
		this.drawSlotFrame(graphics, x, y, 18);
		this.drawItem(graphics, GuideStacks.current(stacks), x + 1, y + 1, mouseX, mouseY);
	}

	/** An inset slot like vanilla's (shadow top-left, highlight bottom-right), in the page's paper tones. */
	private void drawSlotFrame(final GuiGraphicsExtractor graphics, final int x, final int y, final int size) {
		graphics.fill(x, y, x + size, y + size, SLOT_FILL);
		graphics.fill(x, y, x + size - 1, y + 1, SLOT_SHADOW);
		graphics.fill(x, y, x + 1, y + size - 1, SLOT_SHADOW);
		graphics.fill(x + 1, y + size - 1, x + size, y + size, SLOT_LIGHT);
		graphics.fill(x + size - 1, y + 1, x + size, y + size, SLOT_LIGHT);
	}

	private void drawItem(final GuiGraphicsExtractor graphics, final ItemStack stack, final int x, final int y, final int mouseX, final int mouseY) {
		if (stack.isEmpty()) {
			return;
		}
		graphics.fakeItem(stack, x, y);
		graphics.itemDecorations(this.font, stack, x, y);
		if (within(mouseX, mouseY, x, y, x + 16, y + 16)) {
			this.hoveredItem = stack;
		}
	}

	/** A 22x16 arrow: a 2 px shaft and a 6 px head, drawn from fills so it stays crisp at any GUI scale. */
	private void drawArrow(final GuiGraphicsExtractor graphics, final int x, final int y) {
		graphics.fill(x + 2, y + 7, x + 16, y + 9, ARROW_COLOR);
		for (int i = 0; i < 6; i++) {
			graphics.fill(x + 15 + i, y + 2 + i, x + 16 + i, y + 14 - i, ARROW_COLOR);
		}
	}

	private static boolean within(final double mouseX, final double mouseY, final int x0, final int y0, final int x1, final int y1) {
		return mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1;
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.isLeftMouse()) {
			for (final Hit box : this.turningBoxes) {
				if (within(event.x(), event.y(), box.x0(), box.y0(), box.x1(), box.y1())) {
					box.action().run();
					return true;
				}
			}
			for (final Hit hit : List.copyOf(this.hits)) {
				if (within(event.x(), event.y(), hit.x0(), hit.y0(), hit.x1(), hit.y1())) {
					hit.action().run();
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double byX, final double byY) {
		if (this.held != null) {
			this.held.drag(byX, byY);
			return true;
		}
		return super.mouseDragged(event, byX, byY);
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		this.held = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (scrollY != 0.0) {
			this.turn(scrollY > 0.0 ? -1 : 1);
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** Page Up / Page Down turn pages, as in vanilla's {@code BookViewScreen}. */
	@Override
	public boolean keyPressed(final KeyEvent event) {
		if (event.key() == InputConstants.KEY_PAGEUP) {
			this.turn(-1);
			return true;
		}
		if (event.key() == InputConstants.KEY_PAGEDOWN) {
			this.turn(1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public Component getNarrationMessage() {
		return CommonComponents.joinForNarration(this.getTitle(), Component.literal(String.valueOf(this.spread * 2 + 1)));
	}

	private record Hit(int x0, int y0, int x1, int y1, Runnable action) {
	}

	/** How a picture that turns is being looked at. It goes round slowly until someone drags it. */
	private static final class Turn {
		private static final float DEGREES_PER_SECOND = 14.0F;
		private static final float DEGREES_PER_PIXEL = 1.2F;

		private float yaw = MULTIBLOCK_YAW;
		private float pitch = MULTIBLOCK_PITCH;
		private boolean dragged;
		private long lastMillis = Util.getMillis();

		private void advance() {
			final long now = Util.getMillis();
			if (!this.dragged) {
				this.yaw = (this.yaw + (now - this.lastMillis) / 1000.0F * DEGREES_PER_SECOND) % 360.0F;
			}
			this.lastMillis = now;
		}

		private void drag(final double byX, final double byY) {
			this.dragged = true;
			this.yaw = (this.yaw + (float) byX * DEGREES_PER_PIXEL) % 360.0F;
			this.pitch = Math.clamp(this.pitch + (float) byY * DEGREES_PER_PIXEL, -90.0F, 90.0F);
		}
	}

	private sealed interface Block {
		int height();
	}

	private record Heading(List<FormattedCharSequence> lines, boolean main) implements Block {
		@Override
		public int height() {
			return (this.main ? 19 : 16) + (this.lines.size() - 1) * GuideText.LINE_HEIGHT;
		}
	}

	private record Subheading(List<FormattedCharSequence> lines) implements Block {
		@Override
		public int height() {
			return 12 + (this.lines.size() - 1) * GuideText.LINE_HEIGHT;
		}
	}

	/** "Chapter 3", small and muted above a chapter's title. */
	private record ChapterLabel(Component text) implements Block {
		@Override
		public int height() {
			return 11;
		}
	}

	/** The ornament between two entries sharing a page. */
	private record Divider() implements Block {
		@Override
		public int height() {
			return 12;
		}
	}

	private record Line(GuideText.Line line) implements Block {
		@Override
		public int height() {
			return GuideText.LINE_HEIGHT;
		}
	}

	private record Gap(int height) implements Block {
	}

	/** A contents line: icon, name, and the page it starts on; click to jump there. */
	private record Row(@Nullable JsonElement icon, Component label, Identifier target) implements Block {
		@Override
		public int height() {
			return 18;
		}
	}

	/** A page's picture, or for a recipe page one row of it ({@code group}; -1 otherwise). */
	private record Widget(GuidePage page, int height, int group) implements Block {
	}

	private record Placed(int y, Block block) {
	}

	private sealed interface Cell {
		int width();
	}

	private record SlotCell(List<ItemStack> stacks) implements Cell {
		@Override
		public int width() {
			return 18;
		}
	}

	private record IconCell(ItemStack stack) implements Cell {
		@Override
		public int width() {
			return 16;
		}
	}

	private record ArrowCell() implements Cell {
		@Override
		public int width() {
			return 22;
		}
	}

	private record MetalCell(MoltenMetal metal, int amount) implements Cell {
		@Override
		public int width() {
			return 18;
		}
	}

	/** Stacks blocks down a page, starting a new page when the next block doesn't fit; gaps never start a page. */
	private static final class Pager {
		private final List<List<Placed>> pages = new ArrayList<>();
		private final List<Block> floating = new ArrayList<>();
		private List<Placed> current = new ArrayList<>();
		private int y;

		Pager() {
			this.pages.add(this.current);
		}

		void add(final Block block) {
			if (block instanceof Gap && this.current.isEmpty()) {
				return;
			}
			if (this.y + block.height() > CONTENT_HEIGHT && !this.current.isEmpty()) {
				this.newPage();
				if (block instanceof Gap) {
					return;
				}
			}
			this.current.add(new Placed(this.y, block));
			this.y += block.height();
		}

		void newPage() {
			if (this.current.isEmpty()) {
				return;
			}
			this.current = new ArrayList<>();
			this.pages.add(this.current);
			this.y = 0;
			final List<Block> floats = List.copyOf(this.floating);
			this.floating.clear();
			for (final Block block : floats) {
				this.add(block);
			}
		}

		boolean isEmpty() {
			return this.current.isEmpty();
		}

		/** Holds {@code blocks} back until the next page starts, then puts them at its top. */
		void floatToNextPage(final Block... blocks) {
			this.floating.addAll(List.of(blocks));
		}

		/** Places anything still floating: here if it fits under what's on the page, else at the top of the next page. */
		void placeFloats() {
			if (this.floating.isEmpty()) {
				return;
			}
			int height = 0;
			for (final Block block : this.floating) {
				height += block.height();
			}
			if (this.current.isEmpty() || this.y + WIDGET_GAP + height <= CONTENT_HEIGHT) {
				final List<Block> floats = List.copyOf(this.floating);
				this.floating.clear();
				this.add(new Gap(WIDGET_GAP));
				for (final Block block : floats) {
					if (!(block instanceof Gap)) {
						this.add(block);
					}
				}
			} else {
				this.newPage();
			}
		}

		int remaining() {
			return CONTENT_HEIGHT - this.y;
		}

		/**
		 * Adds {@code group} on one page, with {@code after} more pixels free under it: on this page if it fits (preceded by
		 * {@code lead} when the page already has something on it), else at the top of the next. Returns the page it starts on.
		 */
		int keepTogether(final List<Block> group, final int after, final @Nullable Block lead) {
			int height = after;
			for (final Block block : group) {
				height += block.height();
			}
			final int leadHeight = lead == null ? 0 : lead.height();
			if (!this.current.isEmpty() && this.y + leadHeight + height > CONTENT_HEIGHT) {
				this.newPage();
			}
			if (lead != null && !this.current.isEmpty()) {
				this.add(lead);
			}
			final int page = this.pages.size() - 1;
			for (final Block block : group) {
				this.add(block);
			}
			return page;
		}

		/** Moves to a fresh page and returns its index. */
		int startPage() {
			this.newPage();
			return this.pages.size() - 1;
		}

		List<List<Placed>> finish() {
			if (this.current.isEmpty() && this.pages.size() > 1) {
				this.pages.removeLast();
			}
			return List.copyOf(this.pages);
		}
	}
}
