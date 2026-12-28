package usa.reticula.keybind;

import java.util.function.BooleanSupplier;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * One slot of a {@link Keybind}: shows the bound input, "Unbind" while hovered over a bound slot, and "Bind" while
 * hovered over an empty one. Clicking does whichever the hover text says (see {@link KeybindListEntry}). Same sprite and
 * label rendering as vanilla's {@code Button.Plain}; only the message is dynamic.
 */
final class KeybindSlotButton extends Button {
	private static final Component UNBIND = Component.translatable("keybind.reticula.unbind").withStyle(ChatFormatting.RED);
	private static final Component BIND = Component.translatable("keybind.reticula.bind");
	private static final Component LISTENING = Component.literal("> ")
			.append(Component.translatable("keybind.reticula.listening"))
			.append(" <")
			.withStyle(ChatFormatting.YELLOW);

	private final Keybind keybind;
	private final Keybind.Slot slot;
	private final BooleanSupplier listening;

	KeybindSlotButton(final int x, final int y, final int width, final Keybind keybind, final Keybind.Slot slot,
			final BooleanSupplier listening, final Button.OnPress onPress) {
		super(x, y, width, DEFAULT_HEIGHT, Component.empty(), onPress, DEFAULT_NARRATION);
		this.keybind = keybind;
		this.slot = slot;
		this.listening = listening;
	}

	@Override
	public Component getMessage() {
		if (this.listening.getAsBoolean()) {
			return LISTENING;
		}
		final Keybind.Input input = this.keybind.get(this.slot);
		if (input == null) {
			return this.isHovered() ? BIND : Keybind.UNBOUND_NAME;
		}
		return this.isHovered() ? UNBIND : input.displayName();
	}

	@Override
	protected void extractContents(final GuiGraphicsExtractor graphics) {
		this.extractDefaultSprite(graphics);
		this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
	}
}
