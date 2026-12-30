package usa.reticula.blocks.custom.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.ToolBenchMenu;
import usa.reticula.blocks.custom.smelting.Molds;
import usa.reticula.items.custom.forging.AssemblyTool;
import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * Vanilla's stonecutter screen with two creative-inventory tabs on top, tools and molds ({@link ToolBenchMenu.Page}), made
 * of nothing but vanilla's own textures. Both pages read the same way: what goes in on the left, what to make in the
 * middle, the result on the right.
 *
 * <p>The left column holds one slot per part, centred on the stonecutter's input slot, so its slots' widgets are moved and
 * hidden every frame ({@link SlotWidget} is a positioned widget in 26.4, as in {@code SmelterScreen}, so no mixin is
 * needed). An empty one shows its part faded out and names it in its tooltip.
 */
public class ToolBenchScreen extends AbstractContainerScreen<ToolBenchMenu> {
	private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
	private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
	private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
	private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
	private static final WidgetSprites OPTION_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted"));
	/** The list and scroll bar, where the stonecutter has them. */
	private static final int COLUMNS = 4;
	private static final int VISIBLE_ROWS = 3;
	private static final int OPTION_WIDTH = 16;
	private static final int OPTION_HEIGHT = 18;
	private static final int LIST_X = 52;
	private static final int LIST_Y = 15;
	private static final int LIST_HEIGHT = VISIBLE_ROWS * OPTION_HEIGHT;
	private static final int SCROLLER_X = 119;
	private static final int SCROLLER_WIDTH = 12;
	private static final int SCROLLER_HEIGHT = 15;
	/** Vanilla's creative tabs: each stands 28 px over the window and tucks 4 px behind it, or over its edge when selected. */
	public static final int TAB_WIDTH = 26;
	public static final int TAB_RISE = 28;
	public static final int TAB_SPACING = 27;
	private static final int TAB_HEIGHT = 32;
	private static final int BACKGROUND = 0xFFC6C6C6;
	/** Laid over a ghost part to fade it into the slot, like vanilla's recipe-book ghost items. */
	private static final int GHOST_FADE = 0xA08B8B8B;
	/** How long each ghost shows in a slot that takes more than one thing. */
	private static final int GHOST_MILLIS = 1500;

	private final List<SlotWidget> partWidgets = new ArrayList<>();
	private final List<IconRadioButton> toolButtons = new ArrayList<>();
	private final List<IconRadioButton> moldButtons = new ArrayList<>();
	private ToolBenchMenu.Page page;
	/** What each page had picked, for coming back to it. */
	private int lastTool = AssemblyTool.PICKAXE.id();
	private int lastMold = ToolBenchMenu.MOLD_BUTTON + ForgePartShape.PICKAXE_HEAD.id();
	private int scrollRow;
	private boolean scrolling;

	public ToolBenchScreen(final ToolBenchMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title);
		this.page = menu.page();
		this.titleLabelY--;
	}

	@Override
	protected void init() {
		super.init();
		this.toolButtons.clear();
		this.moldButtons.clear();
		for (final AssemblyTool tool : AssemblyTool.values()) {
			this.toolButtons.add(this.optionButton(tool.displayName(), tool.icon(), tool.id(), () -> this.menu.selectedTool() == tool));
		}
		for (final ForgePartShape shape : ForgePartShape.values()) {
			this.moldButtons.add(this.optionButton(shape.displayName(), shape.icon(), ToolBenchMenu.MOLD_BUTTON + shape.id(),
					() -> this.menu.selectedMold() == shape));
		}
		this.addRenderableWidget(new TabButton(ToolBenchMenu.Page.TOOLS, Component.translatable("container.reticula.tool_bench.tools"), AssemblyTool.PICKAXE.icon()));
		this.addRenderableWidget(new TabButton(ToolBenchMenu.Page.MOLDS, Component.translatable("container.reticula.tool_bench.molds"),
				Molds.imprint(ForgePartShape.PICKAXE_HEAD)));
		this.layoutOptions();
		this.layoutParts();
	}

	private IconRadioButton optionButton(final Component name, final ItemStack icon, final int buttonId, final BooleanSupplier selected) {
		return this.addRenderableWidget(new IconRadioButton(
				OPTION_WIDTH,
				OPTION_HEIGHT,
				name,
				OPTION_SPRITES,
				new IconRadioButton.ItemIcon(icon),
				SoundEvents.UI_STONECUTTER_SELECT_RECIPE,
				button -> this.choose(buttonId),
				defaultNarration -> Component.translatable("narration.recipe", defaultNarration.get()),
				() -> Tooltip.create(name),
				selected::getAsBoolean));
	}

	private void choose(final int buttonId) {
		if (this.menu.clickMenuButton(this.minecraft.player, buttonId)) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
			if (this.menu.page() == ToolBenchMenu.Page.TOOLS) {
				this.lastTool = buttonId;
			} else {
				this.lastMold = buttonId;
			}
			this.syncPage();
		}
	}

	/** After a change of page, starts at the top of its list. */
	private void syncPage() {
		if (this.page != this.menu.page()) {
			this.page = this.menu.page();
			this.scrollRow = 0;
			this.scrolling = false;
			this.layoutOptions();
		}
	}

	private List<IconRadioButton> options() {
		return this.page == ToolBenchMenu.Page.TOOLS ? this.toolButtons : this.moldButtons;
	}

	private int maxScroll() {
		return Math.max(0, Math.ceilDiv(this.options().size(), COLUMNS) - VISIBLE_ROWS);
	}

	/** Places the page's buttons for the current scroll row; the rest are hidden, so they can't be clicked. */
	private void layoutOptions() {
		(this.page == ToolBenchMenu.Page.TOOLS ? this.moldButtons : this.toolButtons).forEach(button -> button.setVisible(false));
		final List<IconRadioButton> options = this.options();
		for (int i = 0; i < options.size(); i++) {
			final IconRadioButton button = options.get(i);
			final int row = i / COLUMNS - this.scrollRow;
			button.setVisible(row >= 0 && row < VISIBLE_ROWS);
			button.setPosition(this.leftPos + LIST_X + i % COLUMNS * OPTION_WIDTH, this.topPos + LIST_Y + row * OPTION_HEIGHT);
		}
	}

	@Override
	protected void updateSlotWidgets() {
		final List<SlotWidget> widgets = new ArrayList<>();
		this.partWidgets.clear();
		for (final Slot slot : this.menu.slots) {
			if (slot.index < ToolBenchMenu.INPUT_SLOTS) {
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
	 * Stacks the slots in use on the left and hides the rest. A slot that isn't used but still holds something (only until
	 * the server hands it back) stays where the menu has it, so it can be emptied.
	 */
	private void layoutParts() {
		for (final SlotWidget widget : this.partWidgets) {
			final Slot slot = widget.slot();
			final int y = this.menu.input(slot.index) == null ? slot.y : this.menu.inputY(slot.index);
			widget.setPosition(this.leftPos + slot.x - 1, this.topPos + y - 1);
			widget.setVisible(slot.isActive());
		}
		// Refreshes the slot groups' bounds (used for keyboard navigation) around the moved widgets.
		this.updateScreenPositions();
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.syncPage();
		// The other tab goes behind the window and the selected one over its edge, as in the creative inventory.
		for (final ToolBenchMenu.Page tab : ToolBenchMenu.Page.values()) {
			if (tab != this.page) {
				this.extractTab(graphics, tab, "unselected");
			}
		}
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
		this.extractTab(graphics, this.page, "selected");

		final int maxScroll = this.maxScroll();
		final int scroll = maxScroll == 0 ? 0 : (LIST_HEIGHT - SCROLLER_HEIGHT) * this.scrollRow / maxScroll;
		graphics.blitSprite(GuiPipeline.TEXTURED, maxScroll == 0 ? SCROLLER_DISABLED_SPRITE : SCROLLER_SPRITE,
				this.leftPos + SCROLLER_X, this.topPos + LIST_Y + scroll, SCROLLER_WIDTH, SCROLLER_HEIGHT);

		this.layoutParts();
		// The stonecutter's own input slot is part of the texture; the slots in use are drawn instead.
		graphics.fill(this.leftPos + ToolBenchMenu.INPUT_X - 1, this.topPos + ToolBenchMenu.INPUT_Y - 1,
				this.leftPos + ToolBenchMenu.INPUT_X + 17, this.topPos + ToolBenchMenu.INPUT_Y + 17, BACKGROUND);
		for (final SlotWidget widget : this.partWidgets) {
			if (!widget.isVisible()) {
				continue;
			}
			graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, widget.getX(), widget.getY(), 18, 18);
			final ToolBenchMenu.Input input = this.menu.input(widget.slot().index);
			if (input != null && !widget.slot().hasItem()) {
				final int x = widget.getX() + 1;
				final int y = widget.getY() + 1;
				graphics.fakeItem(input.ghosts().get((int) (Util.getMillis() / GHOST_MILLIS % input.ghosts().size())), x, y);
				graphics.fill(x, y, x + 16, y + 16, GHOST_FADE);
			}
		}
	}

	private void extractTab(final GuiGraphicsExtractor graphics, final ToolBenchMenu.Page tab, final String state) {
		graphics.blitSprite(GuiPipeline.TEXTURED,
				Identifier.withDefaultNamespace("container/creative_inventory/tab_top_" + state + "_" + (tab.ordinal() + 1)),
				this.leftPos + tab.ordinal() * TAB_SPACING, this.topPos - TAB_RISE, TAB_WIDTH, TAB_HEIGHT);
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse() && this.maxScroll() > 0 && this.inArea(event.x(), event.y(), SCROLLER_X, SCROLLER_WIDTH)) {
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
		if (scrollY != 0 && this.maxScroll() > 0 && this.inArea(x, y, LIST_X, SCROLLER_X + SCROLLER_WIDTH - LIST_X)) {
			this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, this.maxScroll());
			this.layoutOptions();
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** The scroller's centre follows the mouse along its track, snapping to rows (as in {@code SmelterScreen}). */
	private void scrollTo(final double mouseY) {
		final float scroll = Math.clamp(((float) mouseY - this.topPos - LIST_Y - SCROLLER_HEIGHT / 2.0F) / (LIST_HEIGHT - SCROLLER_HEIGHT), 0.0F, 1.0F);
		this.scrollRow = Math.round(scroll * this.maxScroll());
		this.layoutOptions();
	}

	/** Whether the mouse is within the list's height and this stretch of its width. */
	private boolean inArea(final double mouseX, final double mouseY, final int x, final int width) {
		return mouseX >= this.leftPos + x && mouseX < this.leftPos + x + width && mouseY >= this.topPos + LIST_Y && mouseY < this.topPos + LIST_Y + LIST_HEIGHT;
	}

	/** An input slot's widget, placed by {@link #layoutParts} instead of from its slot's position; empty, it names its part. */
	private final class PartSlotWidget extends SlotWidget {
		PartSlotWidget(final Slot slot) {
			super(slot, ToolBenchScreen.this.minecraft, ToolBenchScreen.this.imageWidth, 0, 0,
					SlotWidget.defaultTooltipWithCustomEmpty(ToolBenchScreen.this.minecraft, empty -> {
						final ToolBenchMenu.Input input = ToolBenchScreen.this.menu.input(empty.index);
						return input == null ? null : Tooltip.create(input.name());
					}));
		}

		/** Stays where {@link #layoutParts} put it; vanilla would move it back to its slot's position. */
		@Override
		public void updateX(final int leftPos) {
		}
	}

	/** A tab's icon and click area; the tab itself is part of the background, since the window covers its foot. */
	private final class TabButton extends AbstractButton {
		private final ToolBenchMenu.Page tab;
		private final ItemStack icon;

		TabButton(final ToolBenchMenu.Page tab, final Component name, final ItemStack icon) {
			super(ToolBenchScreen.this.leftPos + tab.ordinal() * TAB_SPACING, ToolBenchScreen.this.topPos - TAB_RISE, TAB_WIDTH, TAB_RISE, name);
			this.tab = tab;
			this.icon = icon;
			this.setTooltip(Tooltip.create(name));
		}

		@Override
		public void onPress(final InputWithModifiers input) {
			if (ToolBenchScreen.this.menu.page() != this.tab) {
				ToolBenchScreen.this.choose(this.tab == ToolBenchMenu.Page.TOOLS ? ToolBenchScreen.this.lastTool : ToolBenchScreen.this.lastMold);
			}
		}

		@Override
		protected void extractContents(final GuiGraphicsExtractor graphics) {
			graphics.fakeItem(this.icon, this.getX() + 5, this.getY() + 9);
		}

		@Override
		protected void updateWidgetNarration(final NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}

	/** Where the tabs stand, above the window: JEI keeps its own buttons off it. */
	public Rect2i tabArea() {
		return new Rect2i(this.leftPos, this.topPos - TAB_RISE, TAB_SPACING + TAB_WIDTH, TAB_RISE);
	}
}
