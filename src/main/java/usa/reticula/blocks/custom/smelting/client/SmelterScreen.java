package usa.reticula.blocks.custom.smelting.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterMenu;

/**
 * Every tier shows its molten contents in a gauge, filled from the bottom in pour order (bottom = poured first). Each
 * metal is drawn with its own animated molten texture, tiled in 16-pixel steps up from the gauge's floor like a liquid,
 * so a layer that ends partway up a tile shows only that tile's lower part. Hover a metal for its amount, click it to
 * pour it first.
 *
 * <p>A bloomery lays out like a furnace (three melt slots with a progress bar beside each, a flame over the fuel slot,
 * and the gauge on the right).
 *
 * <p>Tiers 2 and 3 have one tall screen (Tinkers' Construct's smeltery size, 176 x 220), left to right: the melt slots,
 * three to a row, each the bloomery's slot with its progress bar trough on the right (copied from {@code brick_furnace.png}).
 * Up to 3 x 6 they're centred in the grid area (each row on its own, so a short last row sits in the middle) with no
 * scroll bar; past that they fill the area from the top left, six rows in view and the rest scrolled to (wheel, or the
 * scroll bar right against the last column); the molten tank, two molten textures (32 px) wide; the lava bucket slot over
 * the slot its empty bucket goes to, with the flame above them; and the lava fuel gauge on the far right, as tall as the
 * tank. Each bar rises through the bloomery's blue-to-red ramp as its item melts, or is full blue (no heat - no fuel, or
 * too hot a metal for this tier), full red (no room in the tank) or full grey (nothing melts it).
 *
 * <p>The frame and scroll bar are nine-sliced from Tinkers' own MIT-licensed {@code generic.png} (7 px corners and edges,
 * scroll bar pieces), copied into {@code textures/gui/container/tinkers/} for testing; it looks like vanilla's frame. Everything inside the frame is drawn here in vanilla's slot colours.
 * The melt slots' widgets are moved and hidden here as the grid scrolls; {@link SlotWidget} is a positioned widget in
 * 26.4, so no mixin is needed for that.
 */
public class SmelterScreen extends AbstractContainerScreen<SmelterMenu> {
	private static final Identifier FURNACE_TEXTURE = Reticula.id("textures/gui/container/brick_furnace.png");
	private static final Identifier FRAME_TEXTURE = Reticula.id("textures/gui/container/tinkers/generic.png");
	private static final Identifier LIT_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
	private static final SpriteId LAVA_SPRITE = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/lava_still"));
	private static final int TEXTURE_SIZE = 256;
	private static final int PANEL_TEXTURE_SIZE = 64;
	private static final int TILE = 16;
	private static final int WARNING_COLOR = 0xFFAA0000;

	// Bloomery (furnace layout), drawn straight from brick_furnace.png.
	private static final int FURNACE_WIDTH = 176;
	private static final int FURNACE_HEIGHT = 166;
	private static final int FURNACE_GAUGE_X = 117;
	private static final int FURNACE_GAUGE_Y = 17;
	private static final int FURNACE_GAUGE_WIDTH = 16;
	private static final int FURNACE_GAUGE_HEIGHT = 52;
	private static final int FLAME_X = 56;
	private static final int FLAME_Y = 36;
	private static final int FLAME_SIZE = 14;
	/** One colour per pixel row of a 16 px bar, bottom first: cold blue, then yellow, orange and red, ending dark red. */
	private static final int[] BAR_RAMP = {0xFF285AE6, 0xFF3773F5, 0xFF4B91FF, 0xFF6EB4FF, 0xFFAAD7EB, 0xFFF5EB78, 0xFFFFDC3C, 0xFFFFC328,
			0xFFFFA51E, 0xFFFA8719, 0xFFF06914, 0xFFE14B14, 0xFFCD2D19, 0xFFAF1916, 0xFF910F12, 0xFF700810};
	private static final int BAR_HEIGHT = 16;
	/** From a bloomery slot's item position to its bar. */
	private static final int BAR_OFFSET = 18;
	private static final int BAR_WIDTH = 3;

	// Tiers 2 and 3, left to right.
	private static final int GRID_X = 7;
	private static final int GRID_Y = 16;
	private static final int COLUMNS = 3;
	/** The bloomery's slot and the 5 px bar trough right of it, copied from brick_furnace.png (its first melt slot). */
	private static final int UNIT_U = 32;
	private static final int UNIT_V = 16;
	private static final int UNIT_WIDTH = 23;
	private static final int UNIT_HEIGHT = 18;
	private static final int VISIBLE_ROWS = 6;
	/** From a unit's left edge to its slot's item position (past the slot's bevel). */
	private static final int UNIT_ITEM_X = 1;
	private static final int GRID_HEIGHT = VISIBLE_ROWS * UNIT_HEIGHT;
	/** Right against the last column's bar trough. */
	private static final int SCROLL_X = GRID_X + COLUMNS * UNIT_WIDTH;
	private static final int SCROLL_WIDTH = 12;
	/** The whole grid area, scroll bar space included: the slots are centred across this while there's nothing to scroll. */
	private static final int AREA_WIDTH = SCROLL_X + SCROLL_WIDTH - GRID_X;
	/** The molten tank: two molten textures wide, as tall as the slot grid (the space inside its sunken border). */
	private static final int TANK_X = SCROLL_X + SCROLL_WIDTH + 3;
	private static final int TANK_WIDTH = 2 * TILE;
	private static final int FUEL_X = 150;
	private static final int FUEL_WIDTH = TILE;
	private static final int FLAME_TANK_Y = 22;
	private static final int STATUS_NO_HEAT_COLOR = 0xFF4B91FF;
	private static final int STATUS_NO_SPACE_COLOR = 0xFFCD2D19;
	private static final int STATUS_UNMELTABLE_COLOR = 0xFF6F6F6F;
	/** The down arrow between the bucket slot and the output slot. */
	private static final int ARROW_TOP = SmelterMenu.BUCKET_INPUT_Y + 20;
	private static final int ARROW_BOTTOM = SmelterMenu.BUCKET_OUTPUT_Y - 4;
	private static final int BORDER = 7;
	private static final int KNOB_U = 7;
	private static final int KNOB_V = 25;
	private static final int KNOB_WIDTH = 10;
	private static final int KNOB_HEIGHT = 15;
	private static final int SLIDER_U = 43;
	private static final int BACKGROUND = 0xFFC6C6C6;
	private static final int SLOT_DARK = 0xFF373737;
	private static final int SLOT_FILL = 0xFF8B8B8B;
	private static final int SLOT_LIGHT = 0xFFFFFFFF;

	private final List<SlotWidget> meltWidgets = new ArrayList<>();
	/** Shown melt slots' unit positions (screen-relative), in slot order; rows scrolled out of view are left out. */
	private final List<int[]> units = new ArrayList<>();
	private int scrollRow;
	private boolean scrolling;
	private int maxScroll;

	public SmelterScreen(final SmelterMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, menu.tier().usesFuelTanks() ? SmelterMenu.TANK_SCREEN_WIDTH : FURNACE_WIDTH,
				menu.tier().usesFuelTanks() ? SmelterMenu.TANK_SCREEN_HEIGHT : FURNACE_HEIGHT);
		if (menu.tier().usesFuelTanks()) {
			this.inventoryLabelX = SmelterMenu.TANK_INVENTORY_X;
		}
	}

	private boolean furnaceLayout() {
		return !this.menu.tier().usesFuelTanks();
	}

	@Override
	protected void init() {
		super.init();
		this.layout();
	}

	@Override
	protected void updateSlotWidgets() {
		if (this.furnaceLayout()) {
			super.updateSlotWidgets();
			return;
		}
		final List<SlotWidget> widgets = new ArrayList<>();
		this.meltWidgets.clear();
		for (final Slot slot : this.menu.slots) {
			if (slot.index < this.menu.tier().maxMeltSlots()) {
				final MeltSlotWidget widget = new MeltSlotWidget(slot);
				this.meltWidgets.add(widget);
				widgets.add(widget);
			} else {
				widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
			}
		}
		this.setSlotWidgets(widgets);
	}

	/**
	 * Puts the shown melt slots (those in use, plus any still holding an item) three to a row, in slot order: centred in
	 * the grid area while they fit in six rows, otherwise from the top left with the rows scrolled out of view hidden. Run
	 * every frame, since the slot count arrives with the menu data and changes when the
	 * smelter is rebuilt.
	 */
	private void layout() {
		if (this.furnaceLayout()) {
			return;
		}
		final List<SlotWidget> shown = new ArrayList<>();
		for (final SlotWidget widget : this.meltWidgets) {
			widget.setVisible(false);
			if (widget.slot().isActive()) {
				shown.add(widget);
			}
		}
		final int rows = (shown.size() + COLUMNS - 1) / COLUMNS;
		this.maxScroll = Math.max(0, rows - VISIBLE_ROWS);
		this.scrollRow = Math.clamp(this.scrollRow, 0, this.maxScroll);
		final boolean centred = this.maxScroll == 0;
		final int top = GRID_Y + (centred ? (GRID_HEIGHT - rows * UNIT_HEIGHT) / 2 : 0);
		this.units.clear();
		for (int i = 0; i < shown.size(); i++) {
			final int row = i / COLUMNS - this.scrollRow;
			if (row < 0 || row >= VISIBLE_ROWS) {
				continue;
			}
			final int column = i % COLUMNS;
			final int x;
			if (centred) {
				final int inRow = Math.min(COLUMNS, shown.size() - i / COLUMNS * COLUMNS);
				x = GRID_X + (AREA_WIDTH - inRow * UNIT_WIDTH) / 2 + column * UNIT_WIDTH;
			} else {
				x = GRID_X + column * UNIT_WIDTH;
			}
			final int y = top + row * UNIT_HEIGHT;
			final SlotWidget widget = shown.get(i);
			widget.setPosition(this.leftPos + x + UNIT_ITEM_X - 1, this.topPos + y);
			widget.setVisible(true);
			this.units.add(new int[] {widget.slot().index, x, y});
		}
		// Refreshes the slot groups' bounds (used for keyboard navigation) around the moved widgets.
		this.updateScreenPositions();
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		if (this.furnaceLayout()) {
			this.extractFurnace(graphics);
		} else {
			this.layout();
			this.extractTankScreen(graphics);
		}
		for (final Segment segment : this.segments()) {
			final TextureAtlasSprite sprite = this.minecraft.getAtlasManager().get(MoltenGeometry.spriteId(segment.metal));
			tile(graphics, sprite, this.gaugeLeft(), this.gaugeRight(), segment.top, segment.bottom, this.gaugeBottom());
		}
	}

	private void extractFurnace(final GuiGraphicsExtractor graphics) {
		graphics.blit(GuiPipeline.TEXTURED, FURNACE_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, TEXTURE_SIZE,
				TEXTURE_SIZE);
		if (this.menu.fuel() > 0) {
			graphics.blitSprite(GuiPipeline.TEXTURED, LIT_SPRITE, FLAME_SIZE, FLAME_SIZE, 0, 0, this.leftPos + FLAME_X, this.topPos + FLAME_Y, FLAME_SIZE,
					FLAME_SIZE);
		}
		for (int slot = 0; slot < this.menu.tier().maxMeltSlots(); slot++) {
			final Slot menuSlot = this.menu.slots.get(slot);
			// The bar trough beside each slot (drawn in the background texture) fills from the bottom one pixel row at a
			// time, each row its own step of a blue, yellow, orange, red ramp.
			this.extractBar(graphics, slot, this.leftPos + menuSlot.x + BAR_OFFSET, this.topPos + menuSlot.y);
		}
	}

	private void extractTankScreen(final GuiGraphicsExtractor graphics) {
		final int x = this.leftPos;
		final int y = this.topPos;
		this.extractFrame(graphics, x, y, this.imageWidth, this.imageHeight);

		for (final int[] unit : this.units) {
			final int ux = x + unit[1];
			final int uy = y + unit[2];
			graphics.blit(GuiPipeline.TEXTURED, FURNACE_TEXTURE, ux, uy, UNIT_U, UNIT_V, UNIT_WIDTH, UNIT_HEIGHT, TEXTURE_SIZE, TEXTURE_SIZE);
			this.extractBar(graphics, unit[0], ux + UNIT_ITEM_X + BAR_OFFSET, uy + UNIT_ITEM_X);
		}
		// Only once the slots run past six rows; until then the slots are centred over its space instead.
		if (this.maxScroll > 0) {
			final int sliderTop = y + GRID_Y;
			this.panelPiece(graphics, x + SCROLL_X, sliderTop, SLIDER_U, 7, SCROLL_WIDTH, 1);
			this.panelTiled(graphics, x + SCROLL_X, sliderTop + 1, SCROLL_WIDTH, GRID_HEIGHT - 2, SLIDER_U, 8, SCROLL_WIDTH, 30);
			this.panelPiece(graphics, x + SCROLL_X, sliderTop + GRID_HEIGHT - 1, SLIDER_U, 38, SCROLL_WIDTH, 1);
			final int knobY = sliderTop + (GRID_HEIGHT - KNOB_HEIGHT) * this.scrollRow / this.maxScroll;
			this.panelPiece(graphics, x + SCROLL_X + 1, knobY, KNOB_U, KNOB_V, KNOB_WIDTH, KNOB_HEIGHT);
		}

		final int bucketX = x + SmelterMenu.BUCKET_X;
		inset(graphics, bucketX, y + SmelterMenu.BUCKET_INPUT_Y, bucketX + 16, y + SmelterMenu.BUCKET_INPUT_Y + 16);
		inset(graphics, bucketX, y + SmelterMenu.BUCKET_OUTPUT_Y, bucketX + 16, y + SmelterMenu.BUCKET_OUTPUT_Y + 16);
		final int arrowMiddle = bucketX + 8;
		graphics.fill(arrowMiddle - 2, y + ARROW_TOP, arrowMiddle + 2, y + ARROW_BOTTOM - 5, SLOT_FILL);
		for (int row = 0; row < 5; row++) {
			graphics.fill(arrowMiddle - 5 + row, y + ARROW_BOTTOM - 5 + row, arrowMiddle + 5 - row, y + ARROW_BOTTOM - 4 + row, SLOT_FILL);
		}
		if (this.menu.isLit()) {
			graphics.blitSprite(GuiPipeline.TEXTURED, LIT_SPRITE, FLAME_SIZE, FLAME_SIZE, 0, 0, bucketX + 1, y + FLAME_TANK_Y, FLAME_SIZE, FLAME_SIZE);
		}
		for (int row = 0; row < 4; row++) {
			for (int column = 0; column < 9; column++) {
				final int slotX = x + SmelterMenu.TANK_INVENTORY_X + column * 18;
				final int slotY = y + SmelterMenu.TANK_INVENTORY_Y + row * 18 + (row == 3 ? 4 : 0);
				inset(graphics, slotX, slotY, slotX + 16, slotY + 16);
			}
		}

		inset(graphics, this.gaugeLeft(), this.gaugeTop(), this.gaugeRight(), this.gaugeBottom());
		final int fuelLeft = x + FUEL_X;
		final int fuelTop = y + GRID_Y;
		final int floor = fuelTop + GRID_HEIGHT;
		inset(graphics, fuelLeft, fuelTop, fuelLeft + FUEL_WIDTH, floor);
		final int fuelCapacity = this.menu.fuelCapacity();
		if (fuelCapacity > 0 && this.menu.fuel() > 0) {
			final int height = Math.max(1, (int) Math.min(GRID_HEIGHT, (long) this.menu.fuel() * GRID_HEIGHT / fuelCapacity));
			tile(graphics, this.minecraft.getAtlasManager().get(LAVA_SPRITE), fuelLeft, fuelLeft + FUEL_WIDTH, floor - height, floor, floor);
		}
	}

	/** One slot's bar: the ramp rising from the bottom as it melts, or a full bar in a stall's colour (tank tiers only). */
	private void extractBar(final GuiGraphicsExtractor graphics, final int slot, final int barX, final int barY) {
		final int step = this.menu.progressStep(slot);
		final int stall = switch (step) {
			case SmelterControlBlockEntity.STATUS_NO_SPACE -> STATUS_NO_SPACE_COLOR;
			case SmelterControlBlockEntity.STATUS_NO_HEAT -> STATUS_NO_HEAT_COLOR;
			case SmelterControlBlockEntity.STATUS_UNMELTABLE -> STATUS_UNMELTABLE_COLOR;
			default -> 0;
		};
		if (stall != 0) {
			graphics.fill(barX, barY, barX + BAR_WIDTH, barY + BAR_HEIGHT, stall);
			return;
		}
		final int rows = Math.min(SmelterControlBlockEntity.PROGRESS_STEPS, step) * BAR_HEIGHT / SmelterControlBlockEntity.PROGRESS_STEPS;
		for (int row = 0; row < rows; row++) {
			graphics.fill(barX, barY + BAR_HEIGHT - 1 - row, barX + BAR_WIDTH, barY + BAR_HEIGHT - row, BAR_RAMP[row]);
		}
	}

	/** Nine-slices the panel texture round {@code x, y, width, height}: corners, edges repeated along their length, grey inside. */
	private void extractFrame(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height) {
		final int right = x + width - BORDER;
		final int bottom = y + height - BORDER;
		graphics.fill(x + BORDER, y + BORDER, right, bottom, BACKGROUND);
		this.panelPiece(graphics, x, y, 0, 0, BORDER, BORDER);
		this.panelPiece(graphics, x, bottom, 0, 57, BORDER, BORDER);
		this.panelPiece(graphics, right, y, 57, 0, BORDER, BORDER);
		this.panelPiece(graphics, right, bottom, 57, 57, BORDER, BORDER);
		this.panelTiled(graphics, x + BORDER, y, right - x - BORDER, BORDER, 7, 0, 50, BORDER);
		this.panelTiled(graphics, x + BORDER, bottom, right - x - BORDER, BORDER, 7, 57, 50, BORDER);
		this.panelTiled(graphics, x, y + BORDER, BORDER, bottom - y - BORDER, 0, 7, BORDER, 50);
		this.panelTiled(graphics, right, y + BORDER, BORDER, bottom - y - BORDER, 57, 7, BORDER, 50);
	}

	private void panelPiece(final GuiGraphicsExtractor graphics, final int x, final int y, final int u, final int v, final int width, final int height) {
		graphics.blit(GuiPipeline.TEXTURED, FRAME_TEXTURE, x, y, u, v, width, height, PANEL_TEXTURE_SIZE, PANEL_TEXTURE_SIZE);
	}

	/** Fills {@code width x height} with repeats of one panel texture piece (each is uniform along its length, or a repeating brick course). */
	private void panelTiled(final GuiGraphicsExtractor graphics, final int x, final int y, final int width, final int height, final int u, final int v,
			final int pieceWidth, final int pieceHeight) {
		for (int dy = 0; dy < height; dy += pieceHeight) {
			for (int dx = 0; dx < width; dx += pieceWidth) {
				this.panelPiece(graphics, x + dx, y + dy, u, v, Math.min(pieceWidth, width - dx), Math.min(pieceHeight, height - dy));
			}
		}
	}

	/** A sunken trough in vanilla's slot colours around {@code x0..x1, y0..y1}: dark top and left, white bottom and right. */
	private static void inset(final GuiGraphicsExtractor graphics, final int x0, final int y0, final int x1, final int y1) {
		graphics.fill(x0 - 1, y0 - 1, x1, y0, SLOT_DARK);
		graphics.fill(x0 - 1, y0, x0, y1, SLOT_DARK);
		graphics.fill(x0, y1, x1 + 1, y1 + 1, SLOT_LIGHT);
		graphics.fill(x1, y0, x1 + 1, y1, SLOT_LIGHT);
		graphics.fill(x1, y0 - 1, x1 + 1, y0, SLOT_FILL);
		graphics.fill(x0 - 1, y1, x0, y1 + 1, SLOT_FILL);
		graphics.fill(x0, y0, x1, y1, SLOT_FILL);
	}

	/**
	 * Tiles a liquid sprite over {@code left..right, top..bottom}. Tiles line up with {@code floor} and the left edge, not
	 * the layer's own bottom, so stacked layers read as one continuous liquid; each piece samples the part of the sprite
	 * its tile covers.
	 */
	private static void tile(final GuiGraphicsExtractor graphics, final TextureAtlasSprite sprite, final int left, final int right, final int top,
			final int bottom, final int floor) {
		int y1 = bottom;
		while (y1 > top) {
			final int tileTop = floor - ((floor - y1) / TILE + 1) * TILE;
			final int y0 = Math.max(top, tileTop);
			final float v0 = sprite.getV((float) (y0 - tileTop) / TILE);
			final float v1 = sprite.getV((float) (y1 - tileTop) / TILE);
			for (int x0 = left; x0 < right; x0 += TILE) {
				final int x1 = Math.min(right, x0 + TILE);
				graphics.blit(sprite.atlasLocation(), x0, y0, x1, y1, sprite.getU0(), sprite.getU((float) (x1 - x0) / TILE), v0, v1);
			}
			y1 = y0;
		}
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		super.extractLabels(graphics);
		if (this.menu.isStructureValid()) {
			return;
		}
		final Component warning = Component.translatable("container.reticula.smelter.incomplete");
		if (this.furnaceLayout()) {
			graphics.text(this.font, warning, FLAME_X, 6, WARNING_COLOR, false);
		} else {
			graphics.text(this.font, warning, this.imageWidth - 8 - this.font.width(warning), this.titleLabelY, WARNING_COLOR, false);
		}
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		final int mouseX = graphics.mouseX();
		final int mouseY = graphics.mouseY();
		if (!this.furnaceLayout() && this.inFuelGauge(mouseX, mouseY)) {
			graphics.setTooltipForNextFrame(this.font, Component.translatable("container.reticula.smelter.fuel", this.menu.fuel(),
					this.menu.fuelCapacity()), mouseX, mouseY);
			return;
		}
		if (!this.inGauge(mouseX, mouseY)) {
			return;
		}
		final Segment hovered = this.segmentAt(mouseY);
		if (hovered == null) {
			final Component capacity = Component.translatable("container.reticula.smelter.capacity",
					amountText(this.menu.capacity(), MoltenMetal.INGOT, "ingot", MoltenMetal.NUGGET, "nugget"));
			if (this.furnaceLayout() || this.menu.interiorHeight() == 0) {
				graphics.setTooltipForNextFrame(this.font, capacity, mouseX, mouseY);
			} else {
				graphics.setTooltipForNextFrame(this.font, List.of(capacity, Component.translatable("container.reticula.smelter.interior",
						this.menu.interiorAcross(), this.menu.interiorDepth(), this.menu.interiorHeight()).withStyle(ChatFormatting.GRAY)), Optional.empty(),
						mouseX, mouseY);
			}
			return;
		}
		final int amount = this.menu.amount(hovered.metal);
		final Component held = hovered.metal == MoltenMetal.GLASS
				? amountText(amount, MoltenMetal.GLASS_BLOCK, "glass_block", MoltenMetal.GLASS_PANE, "pane")
				: amountText(amount, MoltenMetal.INGOT, "ingot", MoltenMetal.NUGGET, "nugget");
		graphics.setTooltipForNextFrame(this.font, Component.translatable("container.reticula.smelter.metal", hovered.metal.displayName(), held), mouseX,
				mouseY);
	}

	/**
	 * "91 ingots, 6 nuggets": as many of the big unit as fit, then the rest in the small one, leaving out whichever is zero.
	 * Glass can be left part way through a pane by stopping a pour; that rest is shown in mB.
	 */
	private static Component amountText(final int amount, final int bigSize, final String big, final int smallSize, final String small) {
		final List<Component> parts = new ArrayList<>();
		addCount(parts, amount / bigSize, big);
		addCount(parts, amount % bigSize / smallSize, small);
		final int rest = amount % bigSize % smallSize;
		if (rest > 0) {
			parts.add(Component.translatable("container.reticula.smelter.amount.mb", rest));
		}
		if (parts.isEmpty()) {
			return Component.translatable("container.reticula.smelter.amount." + big + "s", 0);
		}
		final MutableComponent text = parts.getFirst().copy();
		for (int i = 1; i < parts.size(); i++) {
			text.append(", ").append(parts.get(i));
		}
		return text;
	}

	private static void addCount(final List<Component> parts, final int count, final String unit) {
		if (count > 0) {
			parts.add(Component.translatable("container.reticula.smelter.amount." + unit + (count == 1 ? "" : "s"), count));
		}
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse() && this.inScrollBar(event.x(), event.y())) {
			this.scrolling = true;
			this.scrollTo(event.y());
			return true;
		}
		final Segment clicked = this.inGauge(event.x(), event.y()) ? this.segmentAt(event.y()) : null;
		if (clicked != null && this.menu.clickMenuButton(this.minecraft.player, clicked.metal.index())) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, clicked.metal.index());
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.scrolling) {
			this.scrollTo(event.y());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		if (this.scrolling && event.isLeftMouse()) {
			this.scrolling = false;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (this.maxScroll > 0 && this.inGrid(x, y) && scrollY != 0) {
			this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, this.maxScroll);
			this.layout();
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** The knob's centre follows the mouse along the scroll bar, snapping to rows. */
	private void scrollTo(final double mouseY) {
		final int top = this.topPos + GRID_Y;
		final float scroll = Math.clamp(((float) mouseY - top - KNOB_HEIGHT / 2.0F) / (GRID_HEIGHT - KNOB_HEIGHT), 0.0F, 1.0F);
		this.scrollRow = Math.round(scroll * this.maxScroll);
		this.layout();
	}

	/** The grid area and its scroll bar, where the wheel scrolls. */
	private boolean inGrid(final double mouseX, final double mouseY) {
		final int left = this.leftPos + GRID_X;
		final int top = this.topPos + GRID_Y;
		return !this.furnaceLayout() && mouseX >= left && mouseX < this.leftPos + SCROLL_X + SCROLL_WIDTH && mouseY >= top && mouseY < top + GRID_HEIGHT;
	}

	private boolean inScrollBar(final double mouseX, final double mouseY) {
		final int left = this.leftPos + SCROLL_X;
		final int top = this.topPos + GRID_Y;
		return !this.furnaceLayout() && this.maxScroll > 0 && mouseX >= left && mouseX < left + SCROLL_WIDTH && mouseY >= top && mouseY < top + GRID_HEIGHT;
	}

	private boolean inFuelGauge(final double mouseX, final double mouseY) {
		final int left = this.leftPos + FUEL_X;
		final int top = this.topPos + GRID_Y;
		return mouseX >= left && mouseX < left + FUEL_WIDTH && mouseY >= top && mouseY < top + GRID_HEIGHT;
	}

	private int gaugeLeft() {
		return this.leftPos + (this.furnaceLayout() ? FURNACE_GAUGE_X : TANK_X);
	}

	private int gaugeRight() {
		return this.gaugeLeft() + (this.furnaceLayout() ? FURNACE_GAUGE_WIDTH : TANK_WIDTH);
	}

	private int gaugeTop() {
		return this.topPos + (this.furnaceLayout() ? FURNACE_GAUGE_Y : GRID_Y);
	}

	private int gaugeBottom() {
		return this.gaugeTop() + (this.furnaceLayout() ? FURNACE_GAUGE_HEIGHT : GRID_HEIGHT);
	}

	private boolean inGauge(final double mouseX, final double mouseY) {
		return mouseX >= this.gaugeLeft() && mouseX < this.gaugeRight() && mouseY >= this.gaugeTop() && mouseY < this.gaugeBottom();
	}

	private @Nullable Segment segmentAt(final double mouseY) {
		for (final Segment segment : this.segments()) {
			if (mouseY >= segment.top && mouseY < segment.bottom) {
				return segment;
			}
		}
		return null;
	}

	/** Gauge layers in pour order from the floor up, each at least 2 px tall so a sliver of metal stays clickable. */
	private List<Segment> segments() {
		final List<MoltenMetal> present = new ArrayList<>();
		for (final MoltenMetal metal : MoltenMetal.all()) {
			if (this.menu.order(metal) >= 0 && this.menu.amount(metal) > 0) {
				present.add(metal);
			}
		}
		present.sort(Comparator.comparingInt(this.menu::order));
		final List<Segment> segments = new ArrayList<>();
		final int capacity = Math.max(1, this.menu.capacity());
		final int gaugeHeight = this.gaugeBottom() - this.gaugeTop();
		int bottom = this.gaugeBottom();
		for (final MoltenMetal metal : present) {
			final int height = Math.max(2, (int) ((long) this.menu.amount(metal) * gaugeHeight / capacity));
			final int top = Math.max(this.gaugeTop(), bottom - height);
			if (top < bottom) {
				segments.add(new Segment(metal, top, bottom));
			}
			bottom = top;
		}
		return segments;
	}

	private record Segment(MoltenMetal metal, int top, int bottom) {
	}

	/** A melt slot's widget in the grid, placed by {@link #layout} instead of from its slot's position. */
	private final class MeltSlotWidget extends SlotWidget {
		MeltSlotWidget(final Slot slot) {
			super(slot, SmelterScreen.this.minecraft, SmelterMenu.TANK_SCREEN_WIDTH, 0, 0, SlotWidget.defaultTooltip(SmelterScreen.this.minecraft));
			this.setVisible(false);
		}

		/** Stays where {@link #layout} put it; vanilla would move it to its slot's position. */
		@Override
		public void updateX(final int leftPos) {
		}
	}
}
