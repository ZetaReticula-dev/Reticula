package usa.reticula.blocks.custom.enchanting.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.enchanting.EnchantingInfuserMenu;
import usa.reticula.blocks.custom.enchanting.InfuserOptions;
import usa.reticula.blocks.custom.enchanting.InfusingRecipe;

/**
 * The enchanting infuser's screen, laid out after the Enchanting Infuser mod's: the item, lapis and experience bottle slots on the left
 * over a bookshelf/lapis/experience readout, a scrolling list of the shelved enchantments on the right (one row each), and under
 * it a bar that drags between the selected enchantment's levels and an Infuse button. Everything comes from one 512x256 sheet,
 * {@code textures/gui/container/enchanting_infuser.png}: the 176x210 panel at 0,0, the row states (100x18: normal, hovered,
 * selected, disabled) under it, and right of it the level bar, its knob and notches, the Infuse button and the scroll knob.
 * The sprite map is in {@code dev_textures/enchanting/gui_v2.py}.
 */
public class EnchantingInfuserScreen extends AbstractContainerScreen<EnchantingInfuserMenu> {
	private static final Identifier TEXTURE = Reticula.id("textures/gui/container/enchanting_infuser.png");
	private static final int TEXTURE_WIDTH = 512;
	private static final int TEXTURE_HEIGHT = 256;
	/** Where the sprites right of the panel start. */
	private static final int SPRITE_U = 180;
	private static final Identifier ORB_TEXTURE = Identifier.withDefaultNamespace("textures/entity/experience/experience_orb.png");
	private static final int ORB_TEXTURE_SIZE = 64;
	private static final int ORB_U = 32;
	private static final int ORB_V = 16;
	private static final int LIST_X = 56;
	private static final int LIST_Y = 18;
	private static final int ROW_WIDTH = 100;
	private static final int ROW_HEIGHT = 18;
	private static final int VISIBLE_ROWS = 4;
	private static final int ROW_U = 0;
	private static final int ROW_V = 212;
	private static final int SCROLL_X = 158;
	private static final int SCROLL_KNOB_WIDTH = 12;
	private static final int SCROLL_KNOB_HEIGHT = 15;
	private static final int SCROLL_V = 100;
	private static final int DISABLED_SCROLL_U = 194;
	private static final int BAR_X = 56;
	private static final int BAR_Y = 93;
	private static final int BAR_WIDTH = 98;
	private static final int BAR_HEIGHT = 13;
	private static final int FILLED_BAR_V = 14;
	private static final int KNOB_WIDTH = 8;
	private static final int KNOB_V = 28;
	private static final int LIT_KNOB_U = 190;
	private static final int NOTCH_WIDTH = 4;
	private static final int NOTCH_HEIGHT = 5;
	private static final int NOTCH_U = 200;
	private static final int LOCKED_NOTCH_U = 206;
	private static final int NOTCH_V = 28;
	private static final int NUMERAL_CENTER_X = 163;
	private static final int BUTTON_Y = 107;
	private static final int BUTTON_WIDTH = 114;
	private static final int BUTTON_HEIGHT = 16;
	private static final int BUTTON_V = 44;
	private static final int HOVERED_BUTTON_V = 62;
	private static final int DISABLED_BUTTON_V = 80;
	private static final int INFO_X = 6;
	private static final int SHELF_Y = 66;
	private static final int LAPIS_Y = 84;
	private static final int XP_Y = 102;
	/** Vanilla's container label colour. */
	private static final int TITLE_COLOR = 0xFF404040;
	private static final int TEXT_COLOR = 0xFFE7DBFF;
	private static final int DISABLED_COLOR = 0xFF7B6E96;
	private static final int HINT_COLOR = 0xFFA99BC9;
	private static final int OK_COLOR = 0xFF80FF20;
	private static final int BAD_COLOR = 0xFFFF6060;
	/** Vanilla's slot grey, mostly opaque, so what's under it reads as an empty-slot icon. */
	private static final int SLOT_FADE_COLOR = 0xA08B8B8B;
	private static final int NUMERAL_COLOR = 0xFFFAD64A;

	private int scrollRow;
	private boolean scrolling;
	private boolean draggingLevel;
	/** The level under the knob while it's dragged. The server only hears about it on release, so its replies can't tug the knob back. */
	private int dragLevel;
	private @Nullable Button infuseButton;

	public EnchantingInfuserScreen(final EnchantingInfuserMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, 176, 210);
		menu.registerUpdateListener(this::clampScroll);
	}

	@Override
	protected void init() {
		super.init();
		this.infuseButton = this.addRenderableWidget(new InfuseButton(this.leftPos + LIST_X, this.topPos + BUTTON_Y, pressed -> {
			if (this.menu.clickMenuButton(this.minecraft.player, EnchantingInfuserMenu.INFUSE_BUTTON)) {
				this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, EnchantingInfuserMenu.INFUSE_BUTTON);
			}
		}));
	}

	private static void blitSheet(final GuiGraphicsExtractor graphics, final int x, final int y, final int u, final int v, final int width, final int height) {
		graphics.blit(GuiPipeline.TEXTURED, TEXTURE, x, y, u, v, width, height, TEXTURE_WIDTH, TEXTURE_HEIGHT);
	}

	private int maxScroll() {
		return Math.max(0, this.menu.getOptions().size() - VISIBLE_ROWS);
	}

	private void clampScroll() {
		this.scrollRow = Math.clamp(this.scrollRow, 0, this.maxScroll());
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		blitSheet(graphics, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

		final int mouseX = graphics.mouseX();
		final int mouseY = graphics.mouseY();
		final List<InfuserOptions.Option> options = this.menu.getOptions();
		for (int row = 0; row < VISIBLE_ROWS; row++) {
			final int index = this.scrollRow + row;
			if (index >= options.size()) {
				break;
			}
			final InfuserOptions.Option option = options.get(index);
			final int x = this.leftPos + LIST_X;
			final int y = this.topPos + LIST_Y + row * ROW_HEIGHT;
			final boolean usable = option.state() == InfuserOptions.State.AVAILABLE;
			final boolean hovered = mouseX >= x && mouseX < x + ROW_WIDTH && mouseY >= y && mouseY < y + ROW_HEIGHT;
			final int u;
			final int v;
			if (!usable) {
				u = ROW_U + ROW_WIDTH;
				v = ROW_V + ROW_HEIGHT;
			} else if (index == this.menu.getSelected()) {
				u = ROW_U;
				v = ROW_V + ROW_HEIGHT;
			} else if (hovered) {
				u = ROW_U + ROW_WIDTH;
				v = ROW_V;
			} else {
				u = ROW_U;
				v = ROW_V;
			}
			blitSheet(graphics, x, y, u, v, ROW_WIDTH, ROW_HEIGHT);
			final Component name = rowName(option, this.shownLevel(index));
			final FormattedCharSequence clipped = this.font.width(name) > ROW_WIDTH - 8
					? FormattedCharSequence.composite(this.font.split(name, ROW_WIDTH - 8 - this.font.width("...")).getFirst(), FormattedCharSequence.forward("...", Style.EMPTY))
					: name.getVisualOrderText();
			graphics.text(this.font, clipped, x + 4, y + 5, usable ? TEXT_COLOR : DISABLED_COLOR, usable);
		}

		final int knobTravel = VISIBLE_ROWS * ROW_HEIGHT - SCROLL_KNOB_HEIGHT;
		final int knobY = this.maxScroll() == 0 ? 0 : Math.round(knobTravel * this.scrollRow / (float) this.maxScroll());
		blitSheet(graphics, this.leftPos + SCROLL_X, this.topPos + LIST_Y + knobY, this.maxScroll() == 0 ? DISABLED_SCROLL_U : SPRITE_U, SCROLL_V,
				SCROLL_KNOB_WIDTH, SCROLL_KNOB_HEIGHT);

		if (options.isEmpty()) {
			final Component hint;
			if (!this.menu.hasItem()) {
				hint = Component.translatable("container.reticula.enchanting_infuser.place_item");
			} else if (!this.menu.hasShelfBooks()) {
				hint = Component.translatable("container.reticula.enchanting_infuser.no_books");
			} else {
				hint = Component.translatable("container.reticula.enchanting_infuser.nothing_fits");
			}
			int y = this.topPos + LIST_Y + 6;
			for (final FormattedCharSequence line : this.font.split(hint, ROW_WIDTH - 4)) {
				graphics.text(this.font, line, this.leftPos + LIST_X + (ROW_WIDTH - this.font.width(line)) / 2, y, HINT_COLOR, false);
				y += 10;
			}
		}

		this.extractLevelBar(graphics);
		this.extractBottleGhost(graphics);
		this.extractReadout(graphics);
	}

	/** The level the selected enchantment would be infused at, following the knob while it's dragged. */
	private int chosenLevel() {
		return this.draggingLevel ? this.dragLevel : this.menu.getSelectedLevel();
	}

	private @Nullable InfusingRecipe chosenRecipe() {
		final InfuserOptions.Option option = this.menu.getSelectedOption();
		return option == null ? null : option.at(this.chosenLevel());
	}

	private int shownLevel(final int index) {
		return index == this.menu.getSelected() && this.chosenRecipe() != null ? this.chosenLevel() : this.menu.getOptions().get(index).highestLevel();
	}

	/** Whether the selected enchantment leaves a choice of level: more than one on the shelves above what the item has. */
	private boolean canPickLevel() {
		final InfuserOptions.Option option = this.menu.getSelectedOption();
		return option != null && option.recipes().stream().filter(recipe -> option.canInfuse(recipe.level())).count() > 1;
	}

	/** Where the knob's centre sits, from the left of the panel, for one of an option's levels (evenly spaced end to end). */
	private static int notchX(final InfuserOptions.Option option, final int step) {
		return BAR_X + KNOB_WIDTH / 2 + Math.round((BAR_WIDTH - KNOB_WIDTH) * step / (float) (option.recipes().size() - 1));
	}

	private void extractLevelBar(final GuiGraphicsExtractor graphics) {
		final boolean usable = this.canPickLevel();
		final boolean lit = usable && (this.draggingLevel || this.inLevelBar(graphics.mouseX(), graphics.mouseY()));
		final int y = this.topPos + BAR_Y;
		blitSheet(graphics, this.leftPos + BAR_X, y, SPRITE_U, 0, BAR_WIDTH, BAR_HEIGHT);
		final InfuserOptions.Option option = this.menu.getSelectedOption();
		final InfusingRecipe chosen = this.chosenRecipe();
		if (option == null || chosen == null) {
			return;
		}
		if (option.recipes().size() > 1) {
			final int chosenX = notchX(option, option.recipes().indexOf(chosen));
			blitSheet(graphics, this.leftPos + BAR_X, y, SPRITE_U, FILLED_BAR_V, chosenX - BAR_X, BAR_HEIGHT);
			for (int step = 0; step < option.recipes().size(); step++) {
				blitSheet(graphics, this.leftPos + notchX(option, step) - NOTCH_WIDTH / 2, y + (BAR_HEIGHT - NOTCH_HEIGHT) / 2,
						option.canInfuse(option.recipes().get(step).level()) ? NOTCH_U : LOCKED_NOTCH_U, NOTCH_V, NOTCH_WIDTH, NOTCH_HEIGHT);
			}
			blitSheet(graphics, this.leftPos + chosenX - KNOB_WIDTH / 2, y, lit ? LIT_KNOB_U : SPRITE_U, KNOB_V, KNOB_WIDTH, BAR_HEIGHT);
		}
		graphics.centeredText(this.font, levelName(chosen.level()), this.leftPos + NUMERAL_CENTER_X, y + 3, NUMERAL_COLOR);
	}

	private boolean inLevelBar(final double mouseX, final double mouseY) {
		final int x = this.leftPos + BAR_X;
		final int y = this.topPos + BAR_Y;
		return mouseX >= x && mouseX < x + BAR_WIDTH && mouseY >= y && mouseY < y + BAR_HEIGHT;
	}

	/** Snaps the knob to the nearest level that can be infused, skipping the ones the item already has. */
	private void dragLevelTo(final double mouseX) {
		final InfuserOptions.Option option = this.menu.getSelectedOption();
		if (option == null) {
			return;
		}
		double nearest = Double.MAX_VALUE;
		for (int step = 0; step < option.recipes().size(); step++) {
			final int level = option.recipes().get(step).level();
			final double distance = Math.abs(mouseX - this.leftPos - notchX(option, step));
			if (option.canInfuse(level) && distance < nearest) {
				nearest = distance;
				this.dragLevel = level;
			}
		}
	}

	private void sendLevel(final int level) {
		final int button = EnchantingInfuserMenu.LEVEL_BUTTON + level;
		if (level != this.menu.getSelectedLevel() && this.menu.clickMenuButton(this.minecraft.player, button)) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
		}
	}

	private static Component levelName(final int level) {
		return Component.translatable("enchantment.level." + level);
	}

	/** A faded bottle o' enchanting in the empty bottle slot, since vanilla has no empty-slot icon for one. */
	private void extractBottleGhost(final GuiGraphicsExtractor graphics) {
		if (!this.menu.getSlotItem(EnchantingInfuserMenu.BOTTLE_SLOT).isEmpty()) {
			return;
		}
		final int x = this.leftPos + 36;
		final int y = this.topPos + 46;
		graphics.fakeItem(new ItemStack(Items.EXPERIENCE_BOTTLE), x, y);
		graphics.fill(x, y, x + 16, y + 16, SLOT_FADE_COLOR);
	}

	/**
	 * Bookshelves around the infuser, then the lapis and experience the chosen level costs, each against what it needs. The experience
	 * icon is what Infuse would spend: bottles when the slot holds enough, otherwise levels (an experience orb).
	 */
	private void extractReadout(final GuiGraphicsExtractor graphics) {
		final InfusingRecipe recipe = this.chosenRecipe();
		final int x = this.leftPos + INFO_X;
		graphics.fakeItem(new ItemStack(Items.BOOKSHELF), x, this.topPos + SHELF_Y);
		graphics.fakeItem(new ItemStack(Items.LAPIS_LAZULI), x, this.topPos + LAPIS_Y);
		final boolean bottles = recipe != null && this.menu.paysWithBottles(recipe);
		if (bottles) {
			graphics.fakeItem(new ItemStack(Items.EXPERIENCE_BOTTLE), x, this.topPos + XP_Y);
		} else {
			graphics.blit(GuiPipeline.TEXTURED, ORB_TEXTURE, x, this.topPos + XP_Y, ORB_U, ORB_V, 16, 16, ORB_TEXTURE_SIZE, ORB_TEXTURE_SIZE, OK_COLOR);
		}
		final int shelves = this.menu.getBookshelves();
		if (recipe == null) {
			graphics.text(this.font, String.valueOf(shelves), x + 18, this.topPos + SHELF_Y + 4, TEXT_COLOR, true);
			graphics.text(this.font, "-", x + 18, this.topPos + LAPIS_Y + 4, DISABLED_COLOR, true);
			graphics.text(this.font, "-", x + 18, this.topPos + XP_Y + 4, DISABLED_COLOR, true);
			return;
		}
		graphics.text(this.font, shelves + "/" + recipe.bookshelves(), x + 18, this.topPos + SHELF_Y + 4,
				shelves >= recipe.bookshelves() ? OK_COLOR : BAD_COLOR, true);
		final boolean free = this.minecraft.player.hasInfiniteMaterials();
		graphics.text(this.font, String.valueOf(recipe.lapis()), x + 18, this.topPos + LAPIS_Y + 4,
				free || this.menu.getSlotItem(EnchantingInfuserMenu.LAPIS_SLOT).getCount() >= recipe.lapis() ? OK_COLOR : BAD_COLOR, true);
		final boolean enoughXp = bottles || free || this.minecraft.player.experienceLevel >= recipe.experience();
		graphics.text(this.font, String.valueOf(bottles ? recipe.experienceBottles() : recipe.experience()), x + 18, this.topPos + XP_Y + 4, enoughXp ? OK_COLOR : BAD_COLOR, true);
	}

	private static Component rowName(final InfuserOptions.Option option, final int level) {
		final MutableComponent name = option.enchantment().value().description().copy();
		if (level != 1 || option.enchantment().value().getMaxLevel() != 1) {
			name.append(CommonComponents.SPACE).append(levelName(level));
		}
		return name;
	}

	/** The title only: the Infuse button takes the row "Inventory" would sit on. */
	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, TITLE_COLOR, false);
	}

	@Override
	public void extractRenderState(final GuiGraphicsExtractor graphics) {
		final InfuserOptions.Option selected = this.menu.getSelectedOption();
		if (this.infuseButton != null) {
			this.infuseButton.active = selected != null && this.menu.missingFor(selected, this.chosenLevel()) == null;
		}
		super.extractRenderState(graphics);
		final int mouseX = graphics.mouseX();
		final int mouseY = graphics.mouseY();
		final int index = this.rowAt(mouseX, mouseY);
		if (index >= 0) {
			graphics.setTooltipForNextFrame(this.font, this.tooltipFor(this.menu.getOptions().get(index), this.shownLevel(index)), Optional.empty(), mouseX, mouseY);
		}
	}

	private List<Component> tooltipFor(final InfuserOptions.Option option, final int level) {
		final InfusingRecipe recipe = option.at(level);
		final List<Component> lines = new ArrayList<>();
		lines.add(rowName(option, level).copy().withStyle(ChatFormatting.LIGHT_PURPLE));
		switch (option.state()) {
			case ALREADY_HAS -> lines.add(Component.translatable("container.reticula.enchanting_infuser.already_has",
					Component.translatable("enchantment.level." + option.currentLevel())).withStyle(ChatFormatting.GRAY));
			case INCOMPATIBLE -> lines.add(Component.translatable("container.reticula.enchanting_infuser.incompatible").withStyle(ChatFormatting.RED));
			case AVAILABLE -> {
				if (option.currentLevel() > 0) {
					lines.add(Component.translatable("container.reticula.enchanting_infuser.upgrade",
							Component.translatable("enchantment.level." + option.currentLevel())).withStyle(ChatFormatting.GRAY));
				}
			}
		}
		final boolean free = this.minecraft.player.hasInfiniteMaterials();
		final ItemStack lapisIn = this.menu.getSlotItem(EnchantingInfuserMenu.LAPIS_SLOT);
		lines.add(cost("lapis", free || lapisIn.getCount() >= recipe.lapis(), recipe.lapis()));
		lines.add(cost("experience", free || this.menu.paysWithBottles(recipe) || this.minecraft.player.experienceLevel >= recipe.experience(),
				recipe.experience(), recipe.experienceBottles()));
		lines.add(cost("bookshelves", this.menu.getBookshelves() >= recipe.bookshelves(), recipe.bookshelves(), this.menu.getBookshelves()));
		return lines;
	}

	private static Component cost(final String key, final boolean met, final Object... args) {
		return Component.translatable("container.reticula.enchanting_infuser.cost." + key, args)
				.withStyle(met ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	private int rowAt(final double mouseX, final double mouseY) {
		final int x = this.leftPos + LIST_X;
		final int y = this.topPos + LIST_Y;
		if (mouseX < x || mouseX >= x + ROW_WIDTH || mouseY < y || mouseY >= y + VISIBLE_ROWS * ROW_HEIGHT) {
			return -1;
		}
		final int index = this.scrollRow + (int) ((mouseY - y) / ROW_HEIGHT);
		return index < this.menu.getOptions().size() ? index : -1;
	}

	private boolean inScrollBar(final double mouseX, final double mouseY) {
		final int x = this.leftPos + SCROLL_X;
		final int y = this.topPos + LIST_Y;
		return mouseX >= x && mouseX < x + SCROLL_KNOB_WIDTH && mouseY >= y && mouseY < y + VISIBLE_ROWS * ROW_HEIGHT;
	}

	@Override
	public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
		if (event.isLeftMouse()) {
			final int index = this.rowAt(event.x(), event.y());
			if (index >= 0 && this.menu.getOptions().get(index).state() == InfuserOptions.State.AVAILABLE) {
				if (this.menu.clickMenuButton(this.minecraft.player, index)) {
					this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
					this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK));
				}
				return true;
			}
			if (this.canPickLevel() && this.inLevelBar(event.x(), event.y())) {
				this.dragLevel = this.menu.getSelectedLevel();
				this.draggingLevel = true;
				this.dragLevelTo(event.x());
				return true;
			}
			if (this.maxScroll() > 0 && this.inScrollBar(event.x(), event.y())) {
				this.scrolling = true;
				this.scrollTo(event.y());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(final MouseButtonEvent event, final double dx, final double dy) {
		if (this.draggingLevel) {
			this.dragLevelTo(event.x());
			return true;
		}
		if (this.scrolling) {
			this.scrollTo(event.y());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(final MouseButtonEvent event) {
		if (this.draggingLevel && event.isLeftMouse()) {
			this.draggingLevel = false;
			this.sendLevel(this.dragLevel);
			return true;
		}
		if (this.scrolling && event.isLeftMouse()) {
			this.scrolling = false;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
		if (scrollY != 0 && !this.draggingLevel && this.canPickLevel() && this.inLevelBar(x, y)) {
			this.stepLevel((int) Math.signum(scrollY));
			return true;
		}
		if (this.maxScroll() > 0 && scrollY != 0 && (this.rowAt(x, y) >= 0 || this.inScrollBar(x, y))) {
			this.scrollRow = Math.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, this.maxScroll());
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	private void stepLevel(final int direction) {
		final InfuserOptions.Option option = this.menu.getSelectedOption();
		final InfusingRecipe chosen = this.chosenRecipe();
		if (option == null || chosen == null) {
			return;
		}
		final int next = option.recipes().indexOf(chosen) + direction;
		if (next >= 0 && next < option.recipes().size() && option.canInfuse(option.recipes().get(next).level())) {
			this.sendLevel(option.recipes().get(next).level());
		}
	}

	/** The knob's centre follows the mouse, snapping to rows (the smelter screen's scroll bar). */
	private void scrollTo(final double mouseY) {
		final int top = this.topPos + LIST_Y;
		final float scroll = Math.clamp(((float) mouseY - top - SCROLL_KNOB_HEIGHT / 2.0F) / (VISIBLE_ROWS * ROW_HEIGHT - SCROLL_KNOB_HEIGHT), 0.0F, 1.0F);
		this.scrollRow = Math.round(scroll * this.maxScroll());
	}

	/** Vanilla's {@code Button.Plain} with our own art behind the label: its sprites are picked by a final method, so a subclass is the only way in. */
	private static final class InfuseButton extends Button {
		private InfuseButton(final int x, final int y, final Button.OnPress onPress) {
			super(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.translatable("container.reticula.enchanting_infuser.infuse"), onPress, DEFAULT_NARRATION);
		}

		@Override
		protected void extractContents(final GuiGraphicsExtractor graphics) {
			final int v = !this.active ? DISABLED_BUTTON_V : this.isHighlighted() ? HOVERED_BUTTON_V : BUTTON_V;
			blitSheet(graphics, this.getX(), this.getY(), SPRITE_U, v, this.getWidth(), this.getHeight());
			this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
		}
	}
}
