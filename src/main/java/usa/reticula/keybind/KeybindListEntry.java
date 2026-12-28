package usa.reticula.keybind;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.network.chat.Component;

/**
 * A {@link Keybind}'s row in vanilla's Controls > Key Binds list: name, then {@code [Key 1] + [Key 2] [Reset]}, edited
 * in place. Clicking a bound slot unbinds it; clicking an empty one listens, and the next key, mouse button or scroll
 * binds it (Escape cancels), like vanilla's {@code KeyEntry}. The listening is done through
 * {@link ReticulaKeybinds#capture} rather than {@code KeyBindsScreen}, which only captures for its own
 * {@code selectedKey} and never sees the scroll wheel. Positions copy {@code KeyBindsList.KeyEntry}'s: reset button
 * 10px off the scrollbar, 5px between buttons. Added by {@code KeyBindsListReticulaKeybindsMixin}.
 */
public class KeybindListEntry extends KeyBindsList.Entry {
	private static final Component RESET_BUTTON_TITLE = Component.translatable("controls.reset");
	private static final Component PLUS = Component.literal("+");
	private static final int PADDING = 10;
	private static final int SLOT_WIDTH = 75;
	private static final int PLUS_WIDTH = 13;

	private final KeyBindsList list;
	private final Keybind keybind;
	private final Component name;
	private final KeybindSlotButton firstButton;
	private final KeybindSlotButton secondButton;
	private final Button resetButton;
	private Keybind.@Nullable Slot listening;

	public KeybindListEntry(final KeyBindsList list, final Keybind keybind) {
		this.list = list;
		this.keybind = keybind;
		this.name = keybind.title();
		this.firstButton = this.slotButton(Keybind.Slot.FIRST);
		this.secondButton = this.slotButton(Keybind.Slot.SECOND);
		this.resetButton = Button.builder(RESET_BUTTON_TITLE, button -> {
			keybind.resetToDefault();
			this.stopListening();
			ReticulaKeybinds.save();
			this.refreshEntry();
		}).bounds(0, 0, 50, 20).createNarration(defaultNarrationSupplier -> Component.translatable("narrator.controls.reset", this.name)).build();
		this.refreshEntry();
	}

	private KeybindSlotButton slotButton(final Keybind.Slot slot) {
		return new KeybindSlotButton(0, 0, SLOT_WIDTH, this.keybind, slot, () -> this.listening == slot, button -> {
			if (this.keybind.get(slot) != null) {
				this.keybind.set(slot, null);
				this.stopListening();
				ReticulaKeybinds.save();
				this.refreshEntry();
				return;
			}
			this.listening = slot;
			ReticulaKeybinds.capture(input -> {
				this.listening = null;
				if (input != null) {
					this.keybind.set(slot, input);
					ReticulaKeybinds.save();
				}
				this.refreshEntry();
			});
		});
	}

	private void stopListening() {
		if (this.listening != null) {
			this.listening = null;
			ReticulaKeybinds.cancelCapture();
		}
	}

	@Override
	public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
		final int scrollBarX = this.list.getRowRight() + this.list.scrollbarWidth() + 2;
		final int resetButtonX = scrollBarX - this.resetButton.getWidth() - PADDING;
		final int secondX = resetButtonX - 5 - SLOT_WIDTH;
		final int firstX = secondX - PLUS_WIDTH - SLOT_WIDTH;
		final int buttonY = this.getContentY() - 2;
		this.resetButton.setPosition(resetButtonX, buttonY);
		this.resetButton.extractRenderState(graphics);
		this.secondButton.setPosition(secondX, buttonY);
		this.secondButton.extractRenderState(graphics);
		this.firstButton.setPosition(firstX, buttonY);
		this.firstButton.extractRenderState(graphics);
		final Minecraft minecraft = Minecraft.getInstance();
		final int textY = this.getContentYMiddle() - 9 / 2;
		graphics.centeredText(minecraft.font, PLUS, secondX - PLUS_WIDTH / 2, textY, -1);
		graphics.text(minecraft.font, this.name, this.getContentX(), textY, -1);
	}

	@Override
	public List<? extends GuiEventListener> children() {
		return ImmutableList.of(this.firstButton, this.secondButton, this.resetButton);
	}

	@Override
	public List<? extends NarratableEntry> narratables() {
		return ImmutableList.of(this.firstButton, this.secondButton, this.resetButton);
	}

	@Override
	public void refreshEntry() {
		this.resetButton.active = !this.keybind.isDefault();
	}
}
