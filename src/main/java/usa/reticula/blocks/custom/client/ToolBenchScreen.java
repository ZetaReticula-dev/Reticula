package usa.reticula.blocks.custom.client;

import java.util.Arrays;
import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.narration.GroupNarration;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.ToolBenchMenu;
import usa.reticula.items.custom.forging.ForgePartShape;

/**
 * Copy of {@code StonecutterScreen}: the shape buttons sit in the stonecutter's scrollable 4x3 area (a blank cast
 * offers nine shapes, the seven tool parts plus ingot and nugget). Like Tinkers' Construct's part builder, only the shapes the item
 * in the pattern slot can become are shown ({@link ToolBenchMenu#makes}); the buttons are rebuilt when that set changes,
 * as the stonecutter rebuilds its recipe buttons when its input changes. The menu has no update listener, so the
 * check runs every tick instead. Reuses vanilla's stonecutter sprites until the bench gets its own.
 */
public class ToolBenchScreen extends AbstractContainerScreen<ToolBenchMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/tool_bench.png");
	private static final WidgetSprites SHAPE_BUTTON_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted"));
	private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
	private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
	private static final int SHAPE_COLUMNS = 4;
	private static final int SHAPE_ROWS = 3;
	private static final int SHAPES_X = 52;
	private static final int SHAPES_Y = 15;

	private List<ForgePartShape> shownShapes = List.of();
	private @Nullable ScrollableLayout shapeArea;

	public ToolBenchScreen(final ToolBenchMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title);
		this.titleLabelY--;
	}

	@Override
	protected void init() {
		super.init();
		this.shownShapes = List.of();
		this.shapeArea = this.createScrollableLayout(new FrameLayout());
		this.updateShapeButtons();
	}

	@Override
	protected void repositionElements() {
		this.leftPos = (this.width - this.imageWidth) / 2;
		this.topPos = (this.height - this.imageHeight) / 2;
		this.updateSlotWidgets();
		if (this.shapeArea != null) {
			this.shapeArea.setPosition(this.leftPos + SHAPES_X, this.topPos + SHAPES_Y);
			this.shapeArea.arrangeElements();
		}
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		this.updateShapeButtons();
	}

	private void updateShapeButtons() {
		final ItemStack pattern = this.menu.getSlot(ToolBenchMenu.PATTERN_SLOT).getItem();
		final List<ForgePartShape> shapes = Arrays.stream(ForgePartShape.values()).filter(shape -> ToolBenchMenu.makes(pattern, shape)).toList();
		if (!shapes.equals(this.shownShapes)) {
			this.shownShapes = shapes;
			this.initButtons();
		}
	}

	private void initButtons() {
		if (this.shapeArea != null) {
			this.shapeArea.visitWidgets(this::removeWidget);
		}
		final GridLayout layout = new GridLayout();
		final GridLayout.RowHelper rowHelper = layout.createRowHelper(SHAPE_COLUMNS);
		for (final ForgePartShape shape : this.shownShapes) {
			rowHelper.addChild(new IconRadioButton(
					16,
					18,
					shape.displayName(),
					SHAPE_BUTTON_SPRITES,
					new IconRadioButton.ItemIcon(shape.icon()),
					SoundEvents.UI_STONECUTTER_SELECT_RECIPE,
					button -> {
						if (this.menu.clickMenuButton(this.minecraft.player, shape.id())) {
							this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, shape.id());
						}
					},
					defaultNarration -> Component.translatable("narration.recipe", defaultNarration.get()),
					() -> Tooltip.create(shape.displayName()),
					() -> this.menu.getSelectedShapeId() == shape.id()));
		}
		this.shapeArea = this.createScrollableLayout(layout);
	}

	/** Copied from {@code StonecutterScreen.createScrollableLayout}. */
	private ScrollableLayout createScrollableLayout(final Layout layout) {
		final ScrollableLayout scrollableLayout = new ScrollableLayout(
				this.minecraft,
				layout,
				SHAPE_ROWS * 18,
				new AbstractScrollArea.ScrollbarSettings(SCROLLER_SPRITE, SCROLLER_DISABLED_SPRITE, null, 12, 15, 18, false),
				SHAPE_ROWS,
				ScrollableLayout.ReserveStrategy.RIGHT,
				GroupNarration.grid(SHAPE_COLUMNS, "narration.group_navigation.usage.recipe"));
		scrollableLayout.setPosition(this.leftPos + SHAPES_X, this.topPos + SHAPES_Y);
		scrollableLayout.setMinWidth(SHAPE_COLUMNS * 16);
		scrollableLayout.setMinHeight(SHAPE_ROWS * 18);
		scrollableLayout.arrangeElements();
		scrollableLayout.visitWidgets(this::addRenderableWidget);
		scrollableLayout.setTabGroup(7);
		scrollableLayout.allowTabNavigationInside(false);
		return scrollableLayout;
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}
}
