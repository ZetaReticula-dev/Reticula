package usa.reticula.blocks.custom.smelting.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.loader.api.FabricLoader;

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
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;
import usa.reticula.blocks.custom.smelting.SmelterMenu;

/**
 * Every tier shows its molten contents twice: in a tank, filled from the bottom in pour order (bottom = poured first), and
 * in a list beside it, one button per metal with its ingot and how many ingots there are. The list stacks up from the
 * bottom like the tank, so the lowest button, drawn pressed in, is what pours next. Clicking another one (or its layer in
 * the tank) makes it pour first.
 *
 * <p>A melting item has a bar like a worn tool's, going from cold blue to red. One that is stuck has a badge instead, and
 * its tooltip says why.
 *
 * <p>A bloomery lays out like a furnace: melt slots, flame and fuel, arrow, tank. Its tank has a mark every 3 px, which is
 * exactly one ingot. Tiers 2 and 3 have a bigger screen: the lava gauge between the bucket slots, melt slots four to a row and
 * six rows in view (the rest are scrolled to), and a tank with a long mark for every block of the interior's height.
 *
 * <p>The backgrounds come from {@code dev_textures/smelter_gui_v2/gen.py}. The melt slots' widgets are moved and hidden here
 * as the grid scrolls; {@link SlotWidget} is a positioned widget in 26.4, so no mixin is needed for that.
 */
public class SmelterScreen extends AbstractContainerScreen<SmelterMenu> {
	private static final Identifier FURNACE_TEXTURE = Reticula.id("textures/gui/container/brick_furnace.png");
	private static final Identifier TANK_TEXTURE = Reticula.id("textures/gui/container/smelter.png");
	private static final Identifier LIT_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
	private static final Identifier ARROW_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
	private static final Identifier ERROR_SPRITE = Identifier.withDefaultNamespace("container/smithing/error");
	private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
	private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
	private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
	private static final Identifier METAL_SPRITE = Reticula.id("container/smelter/metal");
	private static final Identifier METAL_HIGHLIGHTED_SPRITE = Reticula.id("container/smelter/metal_highlighted");
	private static final Identifier METAL_NEXT_SPRITE = Reticula.id("container/smelter/metal_next");
	private static final Identifier NO_HEAT_SPRITE = Reticula.id("container/smelter/no_heat");
	private static final Identifier NO_ROOM_SPRITE = Reticula.id("container/smelter/no_room");
	private static final Identifier CANT_MELT_SPRITE = Reticula.id("container/smelter/cant_melt");
	private static final SpriteId LAVA_SPRITE = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/lava_still"));
	private static final int TEXTURE_SIZE = 256;
	private static final int TILE = 16;
	private static final int SLOT_SIZE = 18;
	private static final int WARNING_COLOR = 0xFFAA0000;
	private static final int TEXT_COLOR = 0xFF404040;
	private static final int MARK_COLOR = 0xFF373737;
	private static final int MARK_LENGTH = 4;
	private static final int LONG_MARK_LENGTH = 10;

	// Bloomery. Tank and list positions are the space inside their borders.
	private static final int FLAME_X = 27;
	private static final int FLAME_Y = 37;
	private static final int FLAME_SIZE = 14;
	private static final int ARROW_X = 64;
	private static final int ARROW_Y = 36;
	private static final int ARROW_WIDTH = 24;
	private static final int ARROW_HEIGHT = 16;
	private static final int ERROR_WIDTH = 28;
	private static final int ERROR_HEIGHT = 21;
	private static final Area FURNACE_TANK = new Area(92, 17, 32, 54);
	private static final Area FURNACE_LIST = new Area(128, 17, 40, 54);
	/** The bloomery's tank holds 18 ingots in 54 px. */
	private static final int INGOT_HEIGHT = 3;
	private static final int INGOTS_PER_BLOCK = 9;

	// Tiers 2 and 3, left to right.
	private static final Area LAVA = new Area(8, 37, 16, 66);
	/** The slots' borders included. */
	private static final Area GRID = new Area(29, 16, 72, 108);
	private static final int COLUMNS = 4;
	private static final int VISIBLE_ROWS = 6;
	private static final Area SCROLL = new Area(103, 17, 12, 106);
	private static final int KNOB_HEIGHT = 15;
	private static final Area TANK = new Area(122, 17, 48, 106);
	private static final Area LIST = new Area(176, 17, 46, 106);
	private static final int ROW_HEIGHT = 18;

	/** One colour per step of a melting item's bar: cold blue, then yellow, orange and red. */
	private static final int[] BAR_RAMP = {0xFF3773F5, 0xFF4B91FF, 0xFF6EB4FF, 0xFFF5EB78, 0xFFFFDC3C, 0xFFFFC328, 0xFFFFA51E, 0xFFFA8719, 0xFFF06914,
			0xFFE14B14, 0xFFCD2D19, 0xFFCD2D19};
	/** The same place and size as an item's durability bar. */
	private static final int BAR_WIDTH = 13;
	private static final int BADGE_SIZE = 7;

	private final Map<MoltenMetal, ItemStack> icons = new HashMap<>();
	private final List<SlotWidget> meltWidgets = new ArrayList<>();
	private int scrollRow;
	private int maxScroll;
	private boolean scrolling;
	/** How many metals are scrolled out below the list. */
	private int listScroll;

	public SmelterScreen(final SmelterMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, menu.tier().usesFuelTanks() ? SmelterMenu.TANK_SCREEN_WIDTH : SmelterMenu.FURNACE_SCREEN_WIDTH,
				menu.tier().usesFuelTanks() ? SmelterMenu.TANK_SCREEN_HEIGHT : SmelterMenu.FURNACE_SCREEN_HEIGHT);
		if (menu.tier().usesFuelTanks()) {
			this.inventoryLabelX = SmelterMenu.TANK_INVENTORY_X;
		}
	}

	private boolean furnaceLayout() {
		return !this.menu.tier().usesFuelTanks();
	}

	private Area tankArea() {
		return this.furnaceLayout() ? FURNACE_TANK : TANK;
	}

	private Area listArea() {
		return this.furnaceLayout() ? FURNACE_LIST : LIST;
	}

	@Override
	protected void init() {
		super.init();
		this.layout();
	}

	@Override
	protected void updateSlotWidgets() {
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
	 * Puts the melt slots where they belong. A bloomery's stay put. Bigger smelters' (those in use, plus any still holding an
	 * item) go four to a row, with the rows scrolled out of view hidden. Run every frame, since the slot count arrives with the
	 * menu data and changes when the smelter is rebuilt.
	 */
	private void layout() {
		if (this.furnaceLayout()) {
			for (final SlotWidget widget : this.meltWidgets) {
				widget.setPosition(this.leftPos + widget.slot().x - 1, this.topPos + widget.slot().y - 1);
			}
			this.updateScreenPositions();
			return;
		}
		final List<SlotWidget> shown = new ArrayList<>();
		for (final SlotWidget widget : this.meltWidgets) {
			widget.setVisible(false);
			if (widget.slot().isActive()) {
				shown.add(widget);
			}
		}
		this.maxScroll = Math.max(0, Mth.positiveCeilDiv(shown.size(), COLUMNS) - VISIBLE_ROWS);
		this.scrollRow = Math.clamp(this.scrollRow, 0, this.maxScroll);
		for (int i = 0; i < shown.size(); i++) {
			final int row = i / COLUMNS - this.scrollRow;
			if (row < 0 || row >= VISIBLE_ROWS) {
				continue;
			}
			final SlotWidget widget = shown.get(i);
			widget.setPosition(this.leftPos + GRID.x + i % COLUMNS * SLOT_SIZE, this.topPos + GRID.y + row * SLOT_SIZE);
			widget.setVisible(true);
		}
		// Refreshes the slot groups' bounds (used for keyboard navigation) around the moved widgets.
		this.updateScreenPositions();
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.layout();
		graphics.blit(GuiPipeline.TEXTURED, this.furnaceLayout() ? FURNACE_TEXTURE : TANK_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth,
				this.imageHeight, TEXTURE_SIZE, TEXTURE_SIZE);
		if (this.furnaceLayout()) {
			this.extractFurnace(graphics);
		} else {
			this.extractGridAndLava(graphics);
		}
		final Area tank = this.tankArea();
		for (final Segment segment : this.segments()) {
			final TextureAtlasSprite sprite = this.minecraft.getAtlasManager().get(MoltenGeometry.spriteId(segment.metal));
			this.tile(graphics, sprite, tank, segment.top, segment.bottom);
		}
		this.extractMarks(graphics);
		this.extractList(graphics);
	}

	private void extractFurnace(final GuiGraphicsExtractor graphics) {
		if (this.menu.fuel() > 0) {
			// As in AbstractFurnaceScreen: the flame burns down with the fuel.
			final float left = this.menu.fuelCapacity() > 0 ? Math.min(1.0F, (float) this.menu.fuel() / this.menu.fuelCapacity()) : 1.0F;
			final int height = Mth.ceil(left * (FLAME_SIZE - 1)) + 1;
			graphics.blitSprite(GuiPipeline.TEXTURED, LIT_SPRITE, FLAME_SIZE, FLAME_SIZE, 0, FLAME_SIZE - height, this.leftPos + FLAME_X,
					this.topPos + FLAME_Y + FLAME_SIZE - height, FLAME_SIZE, height);
		}
		if (!this.menu.isStructureValid()) {
			graphics.blitSprite(GuiPipeline.TEXTURED, ERROR_SPRITE, this.leftPos + ARROW_X - 2, this.topPos + ARROW_Y - 2, ERROR_WIDTH, ERROR_HEIGHT);
			return;
		}
		// The arrow follows whichever item is furthest along.
		int step = 0;
		for (int slot = 0; slot < this.menu.tier().maxMeltSlots(); slot++) {
			final int slotStep = this.menu.progressStep(slot);
			if (slotStep <= SmelterControlBlockEntity.PROGRESS_STEPS) {
				step = Math.max(step, slotStep);
			}
		}
		final int width = step * ARROW_WIDTH / SmelterControlBlockEntity.PROGRESS_STEPS;
		if (width > 0) {
			graphics.blitSprite(GuiPipeline.TEXTURED, ARROW_SPRITE, ARROW_WIDTH, ARROW_HEIGHT, 0, 0, this.leftPos + ARROW_X, this.topPos + ARROW_Y, width,
					ARROW_HEIGHT);
		}
	}

	private void extractGridAndLava(final GuiGraphicsExtractor graphics) {
		for (final SlotWidget widget : this.meltWidgets) {
			if (widget.isVisible()) {
				graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, widget.getX(), widget.getY(), SLOT_SIZE, SLOT_SIZE);
			}
		}
		final int knobY = this.maxScroll == 0 ? 0 : (SCROLL.height - KNOB_HEIGHT) * this.scrollRow / this.maxScroll;
		graphics.blitSprite(GuiPipeline.TEXTURED, this.maxScroll == 0 ? SCROLLER_DISABLED_SPRITE : SCROLLER_SPRITE, this.leftPos + SCROLL.x,
				this.topPos + SCROLL.y + knobY, SCROLL.width, KNOB_HEIGHT);
		final int capacity = this.menu.fuelCapacity();
		if (capacity > 0 && this.menu.fuel() > 0) {
			final int height = Math.max(1, (int) Math.min(LAVA.height, (long) this.menu.fuel() * LAVA.height / capacity));
			final int floor = this.topPos + LAVA.y + LAVA.height;
			this.tile(graphics, this.minecraft.getAtlasManager().get(LAVA_SPRITE), LAVA, floor - height, floor);
		}
	}

	/** Up the tank's left side: an ingot apart with a long one per block in a bloomery, otherwise a long one per interior block and a short one halfway. */
	private void extractMarks(final GuiGraphicsExtractor graphics) {
		if (!this.menu.isStructureValid()) {
			return;
		}
		final Area tank = this.tankArea();
		final int left = this.leftPos + tank.x;
		final int floor = this.topPos + tank.y + tank.height;
		final int count = this.furnaceLayout() ? tank.height / INGOT_HEIGHT : 2 * this.menu.interiorHeight();
		final int perLong = this.furnaceLayout() ? INGOTS_PER_BLOCK : 2;
		for (int mark = 1; mark < count; mark++) {
			final int y = floor - Math.round((float) mark * tank.height / count);
			graphics.fill(left, y, left + (mark % perLong == 0 ? LONG_MARK_LENGTH : MARK_LENGTH), y + 1, MARK_COLOR);
		}
	}

	private void extractList(final GuiGraphicsExtractor graphics) {
		final Area list = this.listArea();
		final List<MoltenMetal> metals = this.metals();
		this.listScroll = Math.clamp(this.listScroll, 0, Math.max(0, metals.size() - this.visibleMetals()));
		final int hovered = this.rowAt(graphics.mouseX(), graphics.mouseY());
		for (int i = this.listScroll; i < metals.size() && i < this.listScroll + this.visibleMetals(); i++) {
			final MoltenMetal metal = metals.get(i);
			final int x = this.leftPos + list.x;
			final int y = this.rowTop(i);
			graphics.blitSprite(GuiPipeline.TEXTURED, i == 0 ? METAL_NEXT_SPRITE : i == hovered ? METAL_HIGHLIGHTED_SPRITE : METAL_SPRITE, x, y, list.width, ROW_HEIGHT);
			final ItemStack icon = this.icon(metal);
			if (icon.isEmpty()) {
				final TextureAtlasSprite sprite = this.minecraft.getAtlasManager().get(MoltenGeometry.spriteId(metal));
				graphics.blitSprite(GuiPipeline.TEXTURED, sprite, x + 2, y + 3, 12, 12);
			} else {
				graphics.fakeItem(icon, x, y + 1);
			}
			final String amount = shortAmount(metal, this.menu.amount(metal));
			graphics.text(this.font, amount, x + list.width - 2 - this.font.width(amount), y + 5, i == 0 ? 0xFFFFFFFF : TEXT_COLOR, i == 0);
		}
	}

	/** The metal's ingot, found through the common tags so other mods' metals have one too; empty if there is none. */
	private ItemStack icon(final MoltenMetal metal) {
		return this.icons.computeIfAbsent(metal, key -> {
			if (key == MoltenMetal.GLASS) {
				return new ItemStack(Items.GLASS);
			}
			if (key == MoltenMetal.DEBRIS) {
				return new ItemStack(Items.NETHERITE_SCRAP);
			}
			final TagKey<Item> ingots = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ingots/" + key.getName()));
			for (final Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(ingots)) {
				return new ItemStack(item);
			}
			return ItemStack.EMPTY;
		});
	}

	/**
	 * For a list button, which is narrow: "91+6" is 91 ingots and 6 nuggets (blocks and panes for glass), just "91" if
	 * there are none left over. The tooltip spells it out. From a thousand ingots up there's only room for the ingots.
	 */
	private static String shortAmount(final MoltenMetal metal, final int amount) {
		final boolean glass = metal == MoltenMetal.GLASS;
		final int big = glass ? MoltenMetal.GLASS_BLOCK : MoltenMetal.INGOT;
		final int whole = amount / big;
		final int rest = amount % big / (glass ? MoltenMetal.GLASS_PANE : MoltenMetal.NUGGET);
		return rest == 0 || whole >= 1000 ? Integer.toString(whole) : whole + "+" + rest;
	}

	/** "91 ingots, 6 nuggets", or blocks and panes for glass. */
	private static Component heldText(final MoltenMetal metal, final int amount) {
		return metal == MoltenMetal.GLASS ? amountText(amount, MoltenMetal.GLASS_BLOCK, "glass_block", MoltenMetal.GLASS_PANE, "pane")
				: amountText(amount, MoltenMetal.INGOT, "ingot", MoltenMetal.NUGGET, "nugget");
	}

	/**
	 * As many of the big unit as fit, then the rest in the small one, leaving out whichever is zero. Glass can be left part
	 * way through a pane by stopping a pour; that rest is shown in mB.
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

	/**
	 * Tiles a liquid sprite over {@code top..bottom} of {@code area}. Tiles line up with the area's floor, not the layer's own
	 * bottom, so stacked layers read as one continuous liquid; each piece samples the part of the sprite its tile covers.
	 */
	private void tile(final GuiGraphicsExtractor graphics, final TextureAtlasSprite sprite, final Area area, final int top, final int bottom) {
		final int left = this.leftPos + area.x;
		final int right = left + area.width;
		final int floor = this.topPos + area.y + area.height;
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
		if (!this.furnaceLayout() && !this.menu.isStructureValid()) {
			final Component warning = Component.translatable("container.reticula.smelter.incomplete");
			graphics.text(this.font, warning, this.imageWidth - 8 - this.font.width(warning), this.titleLabelY, WARNING_COLOR, false);
		}
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		if (!this.menu.getCarried().isEmpty()) {
			return;
		}
		final List<Component> tooltip = this.tooltipAt(graphics.mouseX(), graphics.mouseY());
		if (!tooltip.isEmpty()) {
			graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), graphics.mouseX(), graphics.mouseY());
		}
	}

	private List<Component> tooltipAt(final double mouseX, final double mouseY) {
		if (this.furnaceLayout()) {
			if (!this.menu.isStructureValid() && this.isHovering(ARROW_X, ARROW_Y, ARROW_WIDTH, ARROW_HEIGHT, mouseX, mouseY)) {
				return List.of(Component.translatable("container.reticula.smelter.incomplete"));
			}
		} else if (this.over(LAVA, mouseX, mouseY)) {
			final Component lava = Component.translatable("container.reticula.smelter.fuel", this.menu.fuel(), this.menu.fuelCapacity());
			// JEI opens its melting page from here (see ReticulaJeiPlugin); its own tooltip would cover this one.
			return FabricLoader.getInstance().isModLoaded("jei")
					? List.of(lava, Component.translatable("container.reticula.smelter.recipes").withStyle(ChatFormatting.GRAY)) : List.of(lava);
		}
		final MoltenMetal metal = this.metalAt(mouseX, mouseY);
		if (metal != null) {
			final int amount = this.menu.amount(metal);
			return List.of(Component.translatable("container.reticula.smelter.metal", metal.displayName(), heldText(metal, amount)),
					Component.translatable("container.reticula.smelter." + (this.menu.order(metal) == 0 ? "pours_next" : "pour_first"))
							.withStyle(ChatFormatting.GRAY));
		}
		if (!this.over(this.tankArea(), mouseX, mouseY)) {
			return List.of();
		}
		final Component capacity = Component.translatable("container.reticula.smelter.capacity",
				amountText(this.menu.capacity(), MoltenMetal.INGOT, "ingot", MoltenMetal.NUGGET, "nugget"));
		return this.furnaceLayout() || this.menu.interiorHeight() == 0 ? List.of(capacity)
				: List.of(capacity, Component.translatable("container.reticula.smelter.interior", this.menu.interiorAcross(), this.menu.interiorDepth(),
						this.menu.interiorHeight()).withStyle(ChatFormatting.GRAY));
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse() && !this.furnaceLayout() && this.maxScroll > 0 && this.over(SCROLL, event.x(), event.y())) {
			this.scrolling = true;
			this.scrollTo(event.y());
			return true;
		}
		final MoltenMetal clicked = this.metalAt(event.x(), event.y());
		if (clicked != null && this.menu.clickMenuButton(this.minecraft.player, clicked.index())) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, clicked.index());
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
		final int step = (int) Math.signum(scrollY);
		if (step != 0 && !this.furnaceLayout() && this.maxScroll > 0 && (this.over(GRID, x, y) || this.over(SCROLL, x, y))) {
			this.scrollRow = Math.clamp(this.scrollRow - step, 0, this.maxScroll);
			this.layout();
			return true;
		}
		// The list grows upwards, so scrolling up shows the metals above; extractList keeps it in range.
		if (step != 0 && this.over(this.listArea(), x, y)) {
			this.listScroll = Math.clamp(this.listScroll + step, 0, Math.max(0, this.metals().size() - this.visibleMetals()));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** The knob's centre follows the mouse along the scroll bar, snapping to rows. */
	private void scrollTo(final double mouseY) {
		final float scroll = Math.clamp(((float) mouseY - this.topPos - SCROLL.y - KNOB_HEIGHT / 2.0F) / (SCROLL.height - KNOB_HEIGHT), 0.0F, 1.0F);
		this.scrollRow = Math.round(scroll * this.maxScroll);
		this.layout();
	}

	private boolean over(final Area area, final double mouseX, final double mouseY) {
		final double x = mouseX - this.leftPos - area.x;
		final double y = mouseY - this.topPos - area.y;
		return x >= 0 && x < area.width && y >= 0 && y < area.height;
	}

	private int visibleMetals() {
		return this.listArea().height / ROW_HEIGHT;
	}

	/** The screen position of the list row for the metal at {@code index} in pour order; row 0 sits on the list's floor. */
	private int rowTop(final int index) {
		final Area list = this.listArea();
		return this.topPos + list.y + list.height - (index - this.listScroll + 1) * ROW_HEIGHT;
	}

	/** The index in {@link #metals} of the list row under the mouse, or -1. */
	private int rowAt(final double mouseX, final double mouseY) {
		if (!this.over(this.listArea(), mouseX, mouseY)) {
			return -1;
		}
		for (int i = this.listScroll; i < Math.min(this.metals().size(), this.listScroll + this.visibleMetals()); i++) {
			final int top = this.rowTop(i);
			if (mouseY >= top && mouseY < top + ROW_HEIGHT) {
				return i;
			}
		}
		return -1;
	}

	/** The metal under the mouse, in the list or in the tank. */
	private @Nullable MoltenMetal metalAt(final double mouseX, final double mouseY) {
		final int row = this.rowAt(mouseX, mouseY);
		if (row >= 0) {
			return this.metals().get(row);
		}
		if (this.over(this.tankArea(), mouseX, mouseY)) {
			for (final Segment segment : this.segments()) {
				if (mouseY >= segment.top && mouseY < segment.bottom) {
					return segment.metal;
				}
			}
		}
		return null;
	}

	/** What's in the tank, in pour order. */
	private List<MoltenMetal> metals() {
		final List<MoltenMetal> present = new ArrayList<>();
		for (final MoltenMetal metal : MoltenMetal.all()) {
			if (this.menu.order(metal) >= 0 && this.menu.amount(metal) > 0) {
				present.add(metal);
			}
		}
		present.sort(Comparator.comparingInt(this.menu::order));
		return present;
	}

	/** Tank layers in pour order from the floor up, each at least 2 px tall so a sliver of metal stays clickable. */
	private List<Segment> segments() {
		final Area tank = this.tankArea();
		final int ceiling = this.topPos + tank.y;
		final List<Segment> segments = new ArrayList<>();
		final int capacity = Math.max(1, this.menu.capacity());
		int bottom = ceiling + tank.height;
		for (final MoltenMetal metal : this.metals()) {
			final int height = Math.max(2, (int) ((long) this.menu.amount(metal) * tank.height / capacity));
			final int top = Math.max(ceiling, bottom - height);
			if (top < bottom) {
				segments.add(new Segment(metal, top, bottom));
			}
			bottom = top;
		}
		return segments;
	}

	/** Relative to the screen's corner. */
	private record Area(int x, int y, int width, int height) {
	}

	private record Segment(MoltenMetal metal, int top, int bottom) {
	}

	/** A melt slot, placed by {@link #layout}, with its melting bar or badge drawn over the item. */
	private final class MeltSlotWidget extends SlotWidget {
		MeltSlotWidget(final Slot slot) {
			super(slot, SmelterScreen.this.minecraft, SmelterScreen.this.imageWidth, 0, 0, SlotWidget.defaultTooltip(SmelterScreen.this.minecraft));
			this.setVisible(SmelterScreen.this.furnaceLayout());
		}

		/** Stays where {@link #layout} put it; vanilla would move it to its slot's position. */
		@Override
		public void updateX(final int leftPos) {
		}

		@Override
		protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
			super.extractWidgetRenderState(graphics);
			if (!this.slot().hasItem()) {
				return;
			}
			final int x = this.getX() + 1;
			final int y = this.getY() + 1;
			final int step = SmelterScreen.this.menu.progressStep(this.slot().index);
			final Identifier badge = switch (step) {
				case SmelterControlBlockEntity.STATUS_NO_SPACE -> NO_ROOM_SPRITE;
				case SmelterControlBlockEntity.STATUS_NO_HEAT -> NO_HEAT_SPRITE;
				case SmelterControlBlockEntity.STATUS_UNMELTABLE -> CANT_MELT_SPRITE;
				default -> null;
			};
			if (badge != null) {
				graphics.blitSprite(GuiPipeline.TEXTURED, badge, x + 16 - BADGE_SIZE, y, BADGE_SIZE, BADGE_SIZE);
			} else if (step > 0) {
				final int width = Math.max(1, Math.round((float) step * BAR_WIDTH / SmelterControlBlockEntity.PROGRESS_STEPS));
				graphics.fill(x + 2, y + 13, x + 2 + BAR_WIDTH, y + 15, 0xFF000000);
				graphics.fill(x + 2, y + 13, x + 2 + width, y + 14, BAR_RAMP[step - 1]);
			}
		}

		/** The item's own tooltip, with the reason it isn't melting under its name. */
		@Override
		protected void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
			final Component reason = this.stallReason();
			if (reason == null || !this.isHovered() || !SmelterScreen.this.menu.getCarried().isEmpty()) {
				super.extractTooltipForNextRenderPass(graphics);
				return;
			}
			final ItemStack stack = this.slot().getItem();
			final List<Component> lines = new ArrayList<>(getTooltipFromItem(this.minecraft, stack));
			lines.add(Math.min(1, lines.size()), reason);
			graphics.setTooltipForNextFrame(SmelterScreen.this.font, lines, stack.getTooltipImage(), graphics.mouseX(), graphics.mouseY());
		}

		private @Nullable Component stallReason() {
			if (!this.slot().hasItem()) {
				return null;
			}
			final String reason = switch (SmelterScreen.this.menu.progressStep(this.slot().index)) {
				case SmelterControlBlockEntity.STATUS_NO_SPACE -> "no_room";
				case SmelterControlBlockEntity.STATUS_NO_HEAT -> SmelterScreen.this.menu.fuel() > 0 ? "too_hot" : "no_fuel";
				case SmelterControlBlockEntity.STATUS_UNMELTABLE ->
					this.slot().getItem().is(SmelterControlBlockEntity.STEEL_CARBURIZERS) ? "needs_iron" : "cant_melt";
				default -> null;
			};
			return reason == null ? null : Component.translatable("container.reticula.smelter." + reason).withStyle(ChatFormatting.RED);
		}
	}
}
