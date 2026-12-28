package usa.reticula.mixin;

import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.keybind.ReticulaKeybinds;

/**
 * Feeds mouse buttons and the scroll wheel to {@link ReticulaKeybinds}, cancelling vanilla's handling when a binding
 * fires - for the tool belt's default Alt + Scroll that's what keeps the scroll from also moving the selected hotbar
 * slot in {@code onScroll}. Every button event is seen, even with a screen open, so held mouse buttons used as one
 * half of a combo stay tracked. A mixin for the same reason as {@code KeyboardHandlerKeybindMixin}.
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerKeybindMixin {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void reticula$keybindButton(final long window, final MouseButtonInfo button, final int action, final CallbackInfo ci) {
		if (ReticulaKeybinds.onMouseButton(window, button, action)) {
			ci.cancel();
		}
	}

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void reticula$keybindScroll(final long window, final double xoffset, final double yoffset, final CallbackInfo ci) {
		if (yoffset != 0.0 && ReticulaKeybinds.onScroll(window)) {
			ci.cancel();
		}
	}
}
