package usa.reticula.mixin;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.keybind.ReticulaKeybinds;

/**
 * Feeds key presses to {@link ReticulaKeybinds} ahead of {@code keyPress}'s own handling, and cancels it when a binding
 * fires so the key doesn't also trigger whatever vanilla binding shares it (e.g. a hotbar number in an Alt + 1 combo).
 * A mixin because Fabric has no raw in-world key event, and these bindings can't be {@code KeyMapping}s (see
 * {@link usa.reticula.keybind.Keybind}).
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerKeybindMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void reticula$keybindKey(final long window, final int action, final KeyEvent event, final CallbackInfo ci) {
		if (ReticulaKeybinds.onKey(window, action, event)) {
			ci.cancel();
		}
	}
}
