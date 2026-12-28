package usa.reticula.blocks.custom.electric.client;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.inventory.IconRadioButton;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.electric.ElectricBlockEntity;
import usa.reticula.blocks.custom.electric.ElectricBlockEntity.Status;
import usa.reticula.blocks.custom.electric.ElectricMenu;
import usa.reticula.blocks.custom.machine.MachineRecipe;
import usa.reticula.blocks.custom.client.PlainPanel;

/** A row of everything the machine can make, its slots with ghosts of what's missing, and two bars. Drawn without a texture of its own. */
public final class ElectricScreen extends AbstractContainerScreen<ElectricMenu> {
	/** The stonecutter's, which is where players know them from. */
	private static final WidgetSprites CHOICE = new WidgetSprites(
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_selected"),
			Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted"));
	private static final String KEY = "container.reticula.electric.";
	private static final int HEIGHT = 198;
	private static final int CHOICE_X = 8;
	private static final int CHOICE_Y = 19;
	private static final int CHOICE_WIDTH = 16;
	private static final int CHOICE_HEIGHT = 18;

	private static final int PROGRESS_X = 78;
	private static final int PROGRESS_WIDTH = 40;
	private static final int PROGRESS_Y = 57;
	private static final int POWER_X = 8;
	private static final int POWER_Y = 86;
	private static final int POWER_WIDTH = 62;
	private static final int BAR_HEIGHT = 8;
	private static final int STATUS_X = 76;

	private static final int GREEN = 0xFF4FA83D;
	private static final int RED = 0xFFD8362A;
	private static final int TEXT = 0xFF404040;
	private static final int GHOST_UNDER = 0x30FF0000;
	private static final int GHOST_OVER = 0x80C6C6C6;
	private static final int TOO_FEW = 0xFFD8362A;
	private static final long GHOST_MILLIS = 1000L;

	public ElectricScreen(final ElectricMenu menu, final Inventory inventory, final Component title) {
		super(menu, inventory, title, DEFAULT_IMAGE_WIDTH, HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		final List<MachineRecipe> choices = this.menu.choices();
		for (int i = 0; i < choices.size(); i++) {
			final int index = i;
			final MachineRecipe recipe = choices.get(i);
			final ItemStack made = recipe.outputs().getFirst().stack();
			final IconRadioButton button = new IconRadioButton(CHOICE_WIDTH, CHOICE_HEIGHT, made.getHoverName(), CHOICE, new IconRadioButton.ItemIcon(made),
					SoundEvents.UI_STONECUTTER_SELECT_RECIPE, pressed -> this.choose(index), narration -> Component.translatable("narration.recipe", narration.get()),
					() -> Tooltip.createForItem(describe(recipe), made), () -> this.menu.chosen() == index);
			button.setPosition(this.leftPos + CHOICE_X + i * CHOICE_WIDTH, this.topPos + CHOICE_Y);
			this.addRenderableWidget(button);
		}
	}

	private void choose(final int index) {
		if (this.menu.clickMenuButton(this.minecraft.player, index)) {
			this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, index);
		}
	}

	/** Its name, what goes in, and how much power that takes. */
	private static List<Component> describe(final MachineRecipe recipe) {
		final List<Component> lines = new ArrayList<>();
		final MachineRecipe.Output made = recipe.outputs().getFirst();
		lines.add(count(made.count(), made.stack()));
		recipe.inputs().forEach(input -> lines.add(count(input.count(), first(input)).copy().withStyle(ChatFormatting.GRAY)));
		lines.add(Component.translatable(KEY + "energy", number(recipe.energy())).withStyle(ChatFormatting.GRAY));
		return lines;
	}

	private static Component count(final int count, final ItemStack stack) {
		return count == 1 ? stack.getHoverName() : Component.translatable(KEY + "count", count, stack.getHoverName());
	}

	private static ItemStack first(final MachineRecipe.Input input) {
		return input.items().stream().findFirst().map(item -> new ItemStack(item, 1)).orElse(ItemStack.EMPTY);
	}

	/** Several things may fit, so it goes through them. */
	private static ItemStack ghost(final MachineRecipe.Input input) {
		final int size = input.items().size();
		return size == 0 ? ItemStack.EMPTY : new ItemStack(input.items().get((int) (Util.getMillis() / GHOST_MILLIS % size)), 1);
	}

	/** An empty slot says what belongs in it. */
	@Override
	protected void updateSlotWidgets() {
		final SlotWidget.TooltipProvider tooltips = SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this::wanted);
		final List<SlotWidget> widgets = new ArrayList<>();
		for (final Slot slot : this.menu.slots) {
			widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, tooltips));
		}
		this.setSlotWidgets(widgets);
	}

	private @Nullable Tooltip wanted(final Slot slot) {
		final MachineRecipe.Input input = slot.index < ElectricBlockEntity.INPUTS ? this.menu.input(slot.index) : null;
		return input == null ? null : Tooltip.create(Component.translatable(KEY + "needs", count(input.count(), ghost(input))));
	}

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		PlainPanel.draw(graphics, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, this.menu.slots);
		PlainPanel.bar(graphics, this.leftPos + PROGRESS_X, this.topPos + PROGRESS_Y, PROGRESS_WIDTH, BAR_HEIGHT, this.menu.progress(), GREEN);
		PlainPanel.bar(graphics, this.leftPos + POWER_X, this.topPos + POWER_Y, POWER_WIDTH, BAR_HEIGHT, this.menu.power() / this.menu.kind().kilowatts(1), RED);
		for (int i = 0; i < ElectricBlockEntity.INPUTS; i++) {
			final MachineRecipe.Input input = this.menu.input(i);
			final Slot slot = this.menu.slots.get(i);
			if (input != null && !slot.hasItem()) {
				final int x = this.leftPos + slot.x;
				final int y = this.topPos + slot.y;
				graphics.fill(x, y, x + 16, y + 16, GHOST_UNDER);
				graphics.fakeItem(ghost(input), x, y);
				graphics.fill(x, y, x + 16, y + 16, GHOST_OVER);
				graphics.itemDecorations(this.font, ghost(input), x, y, input.count() == 1 ? null : String.valueOf(input.count()));
			}
		}
	}

	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		super.extractLabels(graphics);
		final Status status = this.menu.status();
		final Component text = status == Status.WORKING ? Component.translatable(KEY + "working", number(this.menu.power()))
				: Component.translatable(KEY + status.name().toLowerCase(Locale.ROOT));
		graphics.text(this.font, text, STATUS_X, POWER_Y, TEXT, false);
		// There's something in it already, but not enough for one more.
		for (int i = 0; i < ElectricBlockEntity.INPUTS; i++) {
			final MachineRecipe.Input input = this.menu.input(i);
			final Slot slot = this.menu.slots.get(i);
			if (input != null && slot.hasItem() && slot.getItem().getCount() < input.count()) {
				graphics.fill(slot.x - 1, slot.y + 16, slot.x + 17, slot.y + 17, TOO_FEW);
			}
		}
	}

	private static String number(final double value) {
		return String.format(Locale.ROOT, value == Math.rint(value) ? "%.0f" : "%.1f", value);
	}
}
