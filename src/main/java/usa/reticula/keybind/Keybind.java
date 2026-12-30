package usa.reticula.keybind;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import usa.reticula.Reticula;

/**
 * An action bound to up to two inputs (keys, mouse buttons, or the scroll wheel). Vanilla's {@code KeyMapping} is a
 * single key with no scroll support, so these aren't {@code KeyMapping}s: they're edited in place in the Controls
 * screen's key bind list through {@link KeybindListEntry} and are fed raw input by {@link ReticulaKeybinds}.
 * <p>
 * With both slots bound, the binding fires when either input is pressed while the other is held, in any order (Alt + G
 * and G + Alt both work). The scroll wheel can't be held, so when one slot is the scroll wheel it's always the trigger
 * and the other slot is the held input. With one slot bound, that input alone fires it; with neither, it never fires.
 */
public final class Keybind {
	private static final String SCROLL_ID = Reticula.MOD_ID + ".scroll";
	private static final Component SCROLL_NAME = Component.translatable("keybind.reticula.scroll");
	static final Component UNBOUND_NAME = Component.translatable("keybind.reticula.unbound").withStyle(ChatFormatting.GRAY);
	/** Free-spinning wheels and trackpads send a burst of scroll events per flick; one flick should fire once. */
	private static final long SCROLL_COOLDOWN_MS = 250;

	public enum Slot {
		FIRST, SECOND;

		public Slot other() {
			return this == FIRST ? SECOND : FIRST;
		}
	}

	/** {@code key} is null for the scroll wheel. */
	public record Input(InputConstants.@Nullable Key key) {
		public static final Input SCROLL = new Input(null);

		public static Input key(final String name) {
			return new Input(InputConstants.getKey(name));
		}

		public boolean isScroll() {
			return this.key == null;
		}

		public Component displayName() {
			return this.key == null ? SCROLL_NAME : this.key.getDisplayName();
		}

		String serialize() {
			return this.key == null ? SCROLL_ID : this.key.getName();
		}

		/** Throws {@link IllegalArgumentException} for names that aren't a known key or the scroll wheel. */
		static Input parse(final String name) {
			if (name.equals(SCROLL_ID)) {
				return SCROLL;
			}
			final InputConstants.Key key = InputConstants.getKey(name);
			if (key.equals(InputConstants.UNKNOWN)) {
				throw new IllegalArgumentException("Unknown key " + name);
			}
			return new Input(key);
		}
	}

	private final String name;
	private final @Nullable Input defaultFirst;
	private final @Nullable Input defaultSecond;
	final boolean inMenus;
	private final BooleanSupplier active;
	private final Runnable action;
	private @Nullable Input first;
	private @Nullable Input second;
	private long lastScroll;

	/**
	 * @param inMenus whether it also works in container screens, rather than only with no screen open
	 * @param active checked only once an input matches, e.g. "is a tool belt worn"
	 * @param action run on the client when the binding fires
	 */
	public Keybind(final String name, final @Nullable Input defaultFirst, final @Nullable Input defaultSecond,
			final boolean inMenus, final BooleanSupplier active, final Runnable action) {
		this.name = name;
		this.defaultFirst = defaultFirst;
		this.defaultSecond = defaultSecond;
		this.inMenus = inMenus;
		this.active = active;
		this.action = action;
		this.first = defaultFirst;
		this.second = defaultSecond;
	}

	public String name() {
		return this.name;
	}

	public String translationKey() {
		return "keybind.reticula." + this.name;
	}

	public Component title() {
		return Component.translatable(this.translationKey());
	}

	public @Nullable Input get(final Slot slot) {
		return slot == Slot.FIRST ? this.first : this.second;
	}

	/** Binding the input the other slot already has moves it here, since the same input twice can never fire. */
	public void set(final Slot slot, final @Nullable Input input) {
		if (input != null && input.equals(this.get(slot.other()))) {
			this.put(slot.other(), null);
		}
		this.put(slot, input);
	}

	private void put(final Slot slot, final @Nullable Input input) {
		if (slot == Slot.FIRST) {
			this.first = input;
		} else {
			this.second = input;
		}
	}

	public boolean isDefault() {
		return Objects.equals(this.first, this.defaultFirst) && Objects.equals(this.second, this.defaultSecond);
	}

	public void resetToDefault() {
		this.first = this.defaultFirst;
		this.second = this.defaultSecond;
	}

	public Component displayName() {
		if (this.first != null && this.second != null) {
			return Component.translatable("keybind.reticula.combo", this.first.displayName(), this.second.displayName());
		}
		if (this.first != null) {
			return this.first.displayName();
		}
		return this.second != null ? this.second.displayName() : UNBOUND_NAME;
	}

	/** Returns whether the press fired this binding, in which case the caller swallows it. */
	boolean onPress(final InputConstants.Key key, final Predicate<Input> held) {
		final Input pressed = new Input(key);
		final Slot slot;
		if (pressed.equals(this.first)) {
			slot = Slot.FIRST;
		} else if (pressed.equals(this.second)) {
			slot = Slot.SECOND;
		} else {
			return false;
		}
		final Input other = this.get(slot.other());
		if (other != null && (other.isScroll() || !held.test(other))) {
			return false;
		}
		return this.fire();
	}

	/** Returns whether the scroll matched this binding (even inside the cooldown), in which case it's swallowed. */
	boolean onScroll(final Predicate<Input> held) {
		final Slot slot;
		if (Input.SCROLL.equals(this.first)) {
			slot = Slot.FIRST;
		} else if (Input.SCROLL.equals(this.second)) {
			slot = Slot.SECOND;
		} else {
			return false;
		}
		final Input other = this.get(slot.other());
		if (other != null && !held.test(other)) {
			return false;
		}
		if (!this.active.getAsBoolean()) {
			return false;
		}
		final long now = Util.getMillis();
		if (now - this.lastScroll >= SCROLL_COOLDOWN_MS) {
			this.action.run();
		}
		this.lastScroll = now;
		return true;
	}

	private boolean fire() {
		if (!this.active.getAsBoolean()) {
			return false;
		}
		this.action.run();
		return true;
	}
}
