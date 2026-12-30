package usa.reticula.keybind;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;

import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.BackpackNetworking;
import usa.reticula.items.custom.client.ToolBeltSwap;

public final class ReticulaKeybinds {
	private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve(Reticula.MOD_ID + "_keybinds.properties");
	private static final List<Keybind> KEYBINDS = new ArrayList<>();
	private static final IntSet HELD_MOUSE_BUTTONS = new IntOpenHashSet();
	private static final IntSet HELD_KEYS = new IntOpenHashSet();

	private static @Nullable Capture capture;

	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Reticula.id("keybinds"));

	public static final Keybind TOOL_BELT_SWAP = register(new Keybind("tool_belt_swap",
			Keybind.Input.key("key.keyboard.left.alt"), Keybind.Input.SCROLL, true,
			() -> PlayerWornItems.of(Minecraft.getInstance().player).getItem(PlayerWornItems.BELT).is(ReticulaItems.TOOL_BELT),
			ToolBeltSwap::start));

	public static final Keybind OPEN_BACKPACK = register(new Keybind("open_backpack",
			Keybind.Input.key("key.keyboard.b"), null, false,
			() -> PlayerWornItems.of(Minecraft.getInstance().player).getItem(PlayerWornItems.BACK).is(ReticulaItems.BACKPACK),
			() -> ClientPlayNetworking.send(BackpackNetworking.OpenWornPayload.INSTANCE)));

	private ReticulaKeybinds() {
	}

	private static Keybind register(final Keybind keybind) {
		KEYBINDS.add(keybind);
		return keybind;
	}

	public static void bootstrap() {
	}

	public static List<Keybind> all() {
		return Collections.unmodifiableList(KEYBINDS);
	}

	public static void load() {
		if (!Files.exists(CONFIG)) {
			return;
		}
		final Properties properties = new Properties();
		try (Reader reader = Files.newBufferedReader(CONFIG)) {
			properties.load(reader);
		} catch (final IOException e) {
			Reticula.LOGGER.warn("Couldn't read {}, using default keybinds", CONFIG, e);
			return;
		}
		for (final Keybind keybind : KEYBINDS) {
			for (final Keybind.Slot slot : Keybind.Slot.values()) {
				final String value = properties.getProperty(key(keybind, slot));
				if (value == null) {
					continue;
				}
				try {
					keybind.set(slot, value.isBlank() ? null : Keybind.Input.parse(value));
				} catch (final IllegalArgumentException e) {
					Reticula.LOGGER.warn("Invalid keybind {}={} in {}, keeping the default", key(keybind, slot), value, CONFIG);
				}
			}
		}
	}

	public static void save() {
		final Properties properties = new Properties();
		for (final Keybind keybind : KEYBINDS) {
			for (final Keybind.Slot slot : Keybind.Slot.values()) {
				final Keybind.@Nullable Input input = keybind.get(slot);
				properties.setProperty(key(keybind, slot), input == null ? "" : input.serialize());
			}
		}
		try {
			Files.createDirectories(CONFIG.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG)) {
				properties.store(writer, "Reticula keybinds - key names as in options.txt, " + Reticula.MOD_ID + ".scroll, or empty for unbound");
			}
		} catch (final IOException e) {
			Reticula.LOGGER.warn("Couldn't save {}", CONFIG, e);
		}
	}

	private static String key(final Keybind keybind, final Keybind.Slot slot) {
		return keybind.name() + "." + slot.name().toLowerCase(Locale.ROOT);
	}

	public static void capture(final Consumer<Keybind.@Nullable Input> onInput) {
		capture = new Capture(Minecraft.getInstance().gui.screen(), onInput);
	}

	public static void cancelCapture() {
		capture = null;
	}

	private static boolean captureInput(final long window, final Keybind.@Nullable Input input) {
		final Capture pending = capture;
		final Minecraft minecraft = Minecraft.getInstance();
		if (pending == null || window != minecraft.getWindow().handle()) {
			return false;
		}
		capture = null;
		if (pending.screen() != minecraft.gui.screen()) {
			return false;
		}
		pending.onInput().accept(input);
		return true;
	}

	public static boolean onKey(final long window, final int action, final KeyEvent event) {
		if (action == InputConstants.RELEASE) {
			HELD_KEYS.remove(event.key());
		}
		if (action != InputConstants.PRESS) {
			return false;
		}
		if (window == Minecraft.getInstance().getWindow().handle()) {
			HELD_KEYS.add(event.key());
		}
		if (captureInput(window, event.isEscape() ? null : new Keybind.Input(InputConstants.getKey(event)))) {
			return true;
		}
		// With a menu open, the screen gets a say first: see onMenuKey.
		return Minecraft.getInstance().gui.screen() == null && onPress(window, InputConstants.getKey(event));
	}

	/** A key pressed in a container screen, when nobody's typing in it. */
	public static boolean onMenuKey(final KeyEvent event) {
		return !event.repeat() && onPress(Minecraft.getInstance().getWindow().handle(), InputConstants.getKey(event));
	}

	public static boolean onMouseButton(final long window, final MouseButtonInfo button, final int action) {
		if (action == InputConstants.PRESS) {
			HELD_MOUSE_BUTTONS.add(button.button());
			final InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(button.button());
			return captureInput(window, new Keybind.Input(key)) || onPress(window, key);
		}
		if (action == InputConstants.RELEASE) {
			HELD_MOUSE_BUTTONS.remove(button.button());
		}
		return false;
	}

	public static boolean onScroll(final long window) {
		if (captureInput(window, Keybind.Input.SCROLL)) {
			return true;
		}
		for (final Keybind keybind : KEYBINDS) {
			if (works(keybind, window) && keybind.onScroll(ReticulaKeybinds::isHeld)) {
				return true;
			}
		}
		return false;
	}

	private static boolean onPress(final long window, final InputConstants.Key key) {
		for (final Keybind keybind : KEYBINDS) {
			if (works(keybind, window) && keybind.onPress(key, ReticulaKeybinds::isHeld)) {
				return true;
			}
		}
		return false;
	}

	private static boolean works(final Keybind keybind, final long window) {
		final Minecraft minecraft = Minecraft.getInstance();
		return window == minecraft.getWindow().handle()
				&& minecraft.player != null
				&& (minecraft.gui.screen() == null || keybind.inMenus && minecraft.gui.screen() instanceof AbstractContainerScreen)
				&& minecraft.gui.overlay() == null;
	}

	private static boolean isHeld(final Keybind.Input input) {
		final InputConstants.Key key = input.key();
		if (key == null) {
			return false;
		}
		if (key.getType() == InputConstants.Type.MOUSE) {
			return HELD_MOUSE_BUTTONS.contains(key.getValue());
		}
		final boolean seenDown = HELD_KEYS.contains(key.getValue());
		final boolean sdlDown = InputConstants.isKeyDown(key.getValue());
		if (seenDown != sdlDown) {
			Reticula.LOGGER.info("Keybind held-state mismatch for {}: press/release events say {}, SDL keyboard state says {}",
					key.getName(), seenDown ? "down" : "up", sdlDown ? "down" : "up");
		}
		return seenDown && sdlDown;
	}

	private record Capture(@Nullable Screen screen, Consumer<Keybind.@Nullable Input> onInput) {
	}
}
