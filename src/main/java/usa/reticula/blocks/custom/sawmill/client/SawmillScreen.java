package usa.reticula.blocks.custom.sawmill.client;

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
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.sawmill.SawmillMenu;
import usa.reticula.blocks.custom.sawmill.SawmillRecipe;

/**
 * Copied from {@code StonecutterScreen} for {@link SawmillMenu}. Uses the stonecutter's own background and button
 * sprites: the screen is the same layout, so there's nothing to redraw.
 */
public class SawmillScreen extends AbstractContainerScreen<SawmillMenu> {
	private static final Identifier BG_LOCATION = Identifier.withDefaultNamespace("textures/gui/container/stonecutter.png");
	private static final WidgetSprites RECIPE_BUTTON_SPRITES = new WidgetSprites(
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted"));
	private static final Identifier SCROLLER_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller");
	private static final Identifier SCROLLER_DISABLED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/scroller_disabled");
	private static final int RECIPES_COLUMNS = 4;
	private static final int RECIPES_ROWS = 3;
	private static final int RECIPES_IMAGE_SIZE_WIDTH = 16;
	private static final int RECIPES_IMAGE_SIZE_HEIGHT = 18;
	private static final int SCROLLER_WIDTH = 12;
	private static final int SCROLLER_HEIGHT = 15;
	private static final int SCROLL_AREA_WIDTH = 64;
	private static final int SCROLL_AREA_HEIGHT = 54;
	private static final int RECIPES_START_X = 52;
	private static final int RECIPES_START_Y = 15;

	private ItemStack inputStack = ItemStack.EMPTY;
	private @Nullable ScrollableLayout recipeArea;

	public SawmillScreen(final SawmillMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title);
		menu.registerUpdateListener(this::containerChanged);
		this.titleLabelY--;
	}

	@Override
	protected void init() {
		super.init();
		this.recipeArea = this.createScrollableLayout(new FrameLayout());
	}

	@Override
	protected void repositionElements() {
		this.leftPos = (this.width - this.imageWidth) / 2;
		this.topPos = (this.height - this.imageHeight) / 2;
		this.updateSlotWidgets();
		if (this.recipeArea != null) {
			this.recipeArea.setPosition(this.leftPos + RECIPES_START_X, this.topPos + RECIPES_START_Y);
			this.recipeArea.arrangeElements();
		}
	}

	private void initButtons() {
		if (this.recipeArea != null) {
			this.recipeArea.visitWidgets(this::removeWidget);
		}

		final GridLayout layout = new GridLayout();
		final GridLayout.RowHelper rowHelper = layout.createRowHelper(RECIPES_COLUMNS);
		final ContextMap context = SlotDisplayContext.fromLevel(this.minecraft.level);
		final SelectableRecipe.SingleInputSet<SawmillRecipe> visibleRecipes = this.menu.getVisibleRecipes();

		for (int index = 0; index < visibleRecipes.size(); index++) {
			final int currentIndex = index;
			final ItemStack itemStack = visibleRecipes.entries().get(index).recipe().optionDisplay().resolveForFirstStack(context);
			final IconRadioButton recipeButton = new IconRadioButton(
					RECIPES_IMAGE_SIZE_WIDTH,
					RECIPES_IMAGE_SIZE_HEIGHT,
					itemStack.getHoverName(),
					RECIPE_BUTTON_SPRITES,
					new IconRadioButton.ItemIcon(itemStack),
					SoundEvents.UI_STONECUTTER_SELECT_RECIPE,
					button -> {
						if (this.menu.clickMenuButton(this.minecraft.player, currentIndex)) {
							this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, currentIndex);
						}
					},
					defaultNarration -> Component.translatable("narration.recipe", defaultNarration.get()),
					() -> Tooltip.createForItem(getTooltipFromItem(this.minecraft, itemStack), itemStack),
					() -> this.menu.getSelectedRecipeIndex() == currentIndex);
			rowHelper.addChild(recipeButton);
		}

		this.recipeArea = this.createScrollableLayout(layout);
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BG_LOCATION, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
	}

	private ScrollableLayout createScrollableLayout(final Layout layout) {
		final ScrollableLayout scrollableLayout = new ScrollableLayout(
				this.minecraft,
				layout,
				SCROLL_AREA_HEIGHT,
				new AbstractScrollArea.ScrollbarSettings(SCROLLER_SPRITE, SCROLLER_DISABLED_SPRITE, null, SCROLLER_WIDTH, SCROLLER_HEIGHT, RECIPES_IMAGE_SIZE_HEIGHT, false),
				RECIPES_ROWS,
				ScrollableLayout.ReserveStrategy.RIGHT,
				GroupNarration.grid(RECIPES_COLUMNS, "narration.group_navigation.usage.recipe"));
		scrollableLayout.setPosition(this.leftPos + RECIPES_START_X, this.topPos + RECIPES_START_Y);
		scrollableLayout.setMinWidth(SCROLL_AREA_WIDTH);
		scrollableLayout.setMinHeight(SCROLL_AREA_HEIGHT);
		scrollableLayout.arrangeElements();
		scrollableLayout.visitWidgets(this::addRenderableWidget);
		scrollableLayout.setTabGroup(7);
		scrollableLayout.allowTabNavigationInside(false);
		return scrollableLayout;
	}

	private void containerChanged() {
		final ItemStack newInputStack = this.menu.getInputItem();
		if (!ItemStack.isSameItemSameComponents(newInputStack, this.inputStack)) {
			this.initButtons();
		}

		this.inputStack = newInputStack.copy();
	}
}
