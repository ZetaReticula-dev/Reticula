package usa.reticula.blocks.custom.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.AssemblyAnvilMenu;
import usa.reticula.items.custom.forging.AssemblyTool;

/**
 * Laid out like Tinkers' Construct's tinker station: the tool buttons on the left (3 wide and 3 rows in view, the rest
 * scrolled to with the wheel or the slim scroll bar beside them, like the stonecutter's list), the assembly panel in the middle, where the part slots trace the
 * selected tool's shape, and the result on the right behind the crafting table's arrow. The part slots' widgets are
 * moved and hidden every frame from {@link AssemblyTool#parts()} ({@link SlotWidget} is a positioned widget in 26.4, as
 * in {@code SmelterScreen}, so no mixin is needed); an empty part slot shows its part faded out, like Tinkers' slot
 * icons, and names it in its tooltip. The background is vanilla's crafting table screen rearranged
 * ({@code dev_textures/assembly_anvil/gui_gen.py}); the part slots are drawn here because they move. Reuses vanilla's
 * stonecutter button sprites, like the tool bench.
 *
 * <p>The texture still has the old panel (x 57-114) and a longer arrow; until {@code gui_gen.py} is updated and its
 * output installed, {@link #extractBackground} paints over them and draws the panel at x 64-119 so the scroll bar fits
 * between it and the buttons.
 */
public class AssemblyAnvilScreen extends AbstractContainerScreen<AssemblyAnvilMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/assembly_anvil.png");
	private static final WidgetSprites TOOL_BUTTON_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted"));
	private static final int TOOL_COLUMNS = 3;
	private static final int VISIBLE_ROWS = 3;
	private static final int BUTTON_WIDTH = 16;
	private static final int BUTTON_HEIGHT = 18;
	private static final int TOOLS_X = 8;
	private static final int TOOLS_Y = 17;
	/** The scroll bar's sunken track, bevel included; the knob runs inside it. */
	private static final int TRACK_X = TOOLS_X + TOOL_COLUMNS * BUTTON_WIDTH + 1;
	private static final int TRACK_Y = TOOLS_Y - 1;
	private static final int TRACK_WIDTH = 6;
	private static final int TRACK_HEIGHT = VISIBLE_ROWS * BUTTON_HEIGHT + 2;
	private static final int KNOB_HEIGHT = 15;
	private static final int PANEL_LEFT = 64;
	private static final int PANEL_RIGHT = 119;
	private static final int PANEL_TOP = 15;
	private static final int PANEL_BOTTOM = 70;
	private static final int BACKGROUND = 0xFFC6C6C6;
	private static final int KNOB_SHADOW = 0xFF555555;
	private static final int SLOT_DARK = 0xFF373737;
	private static final int SLOT_FILL = 0xFF8B8B8B;
	private static final int SLOT_LIGHT = 0xFFFFFFFF;
	/** Laid over a ghost part to fade it into the slot, like vanilla's recipe-book ghost items. */
	private static final int GHOST_FADE = 0xA08B8B8B;

	private final List<SlotWidget> partWidgets = new ArrayList<>();
	private final List<IconRadioButton> toolButtons = new ArrayList<>();
	private final int maxScroll = Math.max(0, Math.ceilDiv(AssemblyTool.values().length, TOOL_COLUMNS) - VISIBLE_ROWS);
	private int scrollRow;
	private boolean scrolling;

	public AssemblyAnvilScreen(final AssemblyAnvilMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title);
		this.titleLabelY--;
	}

	@Override
	protected void init() {
		super.init();
		this.toolButtons.clear();
		for (final AssemblyTool tool : AssemblyTool.values()) {
			this.toolButtons.add(this.addRenderableWidget(new IconRadioButton(
					BUTTON_WIDTH,
					BUTTON_HEIGHT,
					tool.displayName(),
					TOOL_BUTTON_SPRITES,
					new IconRadioButton.ItemIcon(tool.icon()),
					SoundEvents.UI_STONECUTTER_SELECT_RECIPE,
					button -> {
						if (this.menu.clickMenuButton(this.minecraft.player, tool.id())) {
							this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, tool.id());
						}
					},
					defaultNarration -> Component.translatable("narration.recipe", defaultNarration.get()),
					() -> Tooltip.create(tool.displayName()),
					() -> this.menu.selectedTool() == tool)));
		}
		this.layoutTools();
		this.layoutParts();
	}

	/** Places the tool buttons for the current scroll row; rows out of view are hidden, so they can't be clicked. */
	private void layoutTools() {
		for (int i = 0; i < this.toolButtons.size(); i++) {
			final IconRadioButton button = this.toolButtons.get(i);
			final int row = i / TOOL_COLUMNS - this.scrollRow;
			button.setVisible(row >= 0 && row < VISIBLE_ROWS);
			button.setPosition(this.leftPos + TOOLS_X + i % TOOL_COLUMNS * BUTTON_WIDTH, this.topPos + TOOLS_Y + row * BUTTON_HEIGHT);
		}
	}

	@Override
	protected void updateSlotWidgets() {
		final List<SlotWidget> widgets = new ArrayList<>();
		this.partWidgets.clear();
		for (final Slot slot : this.menu.slots) {
			if (slot.index < AssemblyAnvilMenu.INPUT_SLOTS) {
				final PartSlotWidget widget = new PartSlotWidget(slot);
				this.partWidgets.add(widget);
				widgets.add(widget);
			} else {
				widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, SlotWidget.defaultTooltip(this.minecraft)));
			}
		}
		this.setSlotWidgets(widgets);
	}

	/**
	 * Puts each part slot where the selected tool wants it and hides the rest. A slot the tool doesn't use but that still
	 * holds something (only until the server hands it back) stays at its fallback position so it can be emptied.
	 */
	private void layoutParts() {
		for (final SlotWidget widget : this.partWidgets) {
			final Slot slot = widget.slot();
			final AssemblyTool.Part part = this.menu.part(slot.index);
			final int x = part != null ? part.x() : slot.x;
			final int y = part != null ? part.y() : slot.y;
			widget.setPosition(this.leftPos + x - 1, this.topPos + y - 1);
			widget.setVisible(slot.isActive());
		}
		// Refreshes the slot groups' bounds (used for keyboard navigation) around the moved widgets.
		this.updateScreenPositions();
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		// Clears the texture's old panel and the first 5 px of its arrow's shaft (x 116-120), then draws the moved panel.
		graphics.fill(this.leftPos + 57, this.topPos + 14, this.leftPos + 121, this.topPos + 72, BACKGROUND);
		bevel(graphics, this.leftPos + PANEL_LEFT, this.topPos + PANEL_TOP, this.leftPos + PANEL_RIGHT, this.topPos + PANEL_BOTTOM);
		this.extractScrollBar(graphics);
		this.layoutParts();
		for (final SlotWidget widget : this.partWidgets) {
			if (!widget.isVisible()) {
				continue;
			}
			final int x = widget.getX() + 1;
			final int y = widget.getY() + 1;
			slotFrame(graphics, x, y);
			final AssemblyTool.Part part = this.menu.part(widget.slot().index);
			if (part != null && !widget.slot().hasItem()) {
				graphics.fakeItem(part.ghost(), x, y);
				graphics.fill(x, y, x + 16, y + 16, GHOST_FADE);
			}
		}
	}

	/** The sunken track, and while there's anything to scroll, a raised knob at the scroll row's place along it. */
	private void extractScrollBar(final GuiGraphicsExtractor graphics) {
		final int left = this.leftPos + TRACK_X;
		final int top = this.topPos + TRACK_Y;
		bevel(graphics, left, top, left + TRACK_WIDTH - 1, top + TRACK_HEIGHT - 1);
		if (this.maxScroll == 0) {
			return;
		}
		final int knobLeft = left + 1;
		final int knobRight = left + TRACK_WIDTH - 1;
		final int knobTop = top + 1 + (TRACK_HEIGHT - 2 - KNOB_HEIGHT) * this.scrollRow / this.maxScroll;
		final int knobBottom = knobTop + KNOB_HEIGHT;
		graphics.fill(knobLeft, knobTop, knobRight, knobBottom, KNOB_SHADOW);
		graphics.fill(knobLeft, knobTop, knobRight - 1, knobBottom - 1, SLOT_LIGHT);
		graphics.fill(knobLeft + 1, knobTop + 1, knobRight - 1, knobBottom - 1, BACKGROUND);
	}

	/** A sunken box whose outline runs from {@code left, top} to {@code right, bottom} inclusive, in vanilla's slot colours. */
	private static void bevel(final GuiGraphicsExtractor graphics, final int left, final int top, final int right, final int bottom) {
		graphics.fill(left, top, right + 1, bottom + 1, SLOT_FILL);
		graphics.fill(left, top, right, top + 1, SLOT_DARK);
		graphics.fill(left, top, left + 1, bottom, SLOT_DARK);
		graphics.fill(left + 1, bottom, right + 1, bottom + 1, SLOT_LIGHT);
		graphics.fill(right, top + 1, right + 1, bottom, SLOT_LIGHT);
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse() && this.maxScroll > 0 && this.inTrack(event.x(), event.y())) {
			this.scrolling = true;
			this.scrollTo(event.y());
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
		final int left = this.leftPos + TOOLS_X;
		final int top = this.topPos + TRACK_Y;
		final boolean overTools = x >= left && x < this.leftPos + TRACK_X + TRACK_WIDTH && y >= top && y < top + TRACK_HEIGHT;
		if (this.maxScroll > 0 && overTools && scrollY != 0) {
			this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, this.maxScroll);
			this.layoutTools();
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** The knob's centre follows the mouse along the track, snapping to rows (as in {@code SmelterScreen}). */
	private void scrollTo(final double mouseY) {
		final int top = this.topPos + TRACK_Y + 1;
		final float scroll = Math.clamp(((float) mouseY - top - KNOB_HEIGHT / 2.0F) / (TRACK_HEIGHT - 2 - KNOB_HEIGHT), 0.0F, 1.0F);
		this.scrollRow = Math.round(scroll * this.maxScroll);
		this.layoutTools();
	}

	private boolean inTrack(final double mouseX, final double mouseY) {
		final int left = this.leftPos + TRACK_X;
		final int top = this.topPos + TRACK_Y;
		return mouseX >= left && mouseX < left + TRACK_WIDTH && mouseY >= top && mouseY < top + TRACK_HEIGHT;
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

	/** A part slot's widget, placed by {@link #layoutParts} instead of from its slot's position; empty, it names its part. */
	private final class PartSlotWidget extends SlotWidget {
		PartSlotWidget(final Slot slot) {
			super(slot, AssemblyAnvilScreen.this.minecraft, AssemblyAnvilScreen.this.imageWidth, 0, 0,
					SlotWidget.defaultTooltipWithCustomEmpty(AssemblyAnvilScreen.this.minecraft, empty -> {
						final AssemblyTool.Part part = AssemblyAnvilScreen.this.menu.part(empty.index);
						return part == null ? null : Tooltip.create(part.displayName());
					}));
		}

		/** Stays where {@link #layoutParts} put it; vanilla would move it back to its slot's position. */
		@Override
		public void updateX(final int leftPos) {
		}
	}
}
