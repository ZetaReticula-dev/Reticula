package usa.reticula.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import usa.reticula.keybind.ReticulaKeybinds;

/**
 * Lets the bindings that work in menus be keys. Here rather than in {@code KeyboardHandlerKeybindMixin} because it's the
 * screen that knows whether somebody's typing in it.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenKeybindMixin extends Screen {
	protected AbstractContainerScreenKeybindMixin(final Component title) {
		super(title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void reticula$keybindKey(final KeyEvent event, final CallbackInfoReturnable<Boolean> cir) {
		if (!this.isInputCaptured() && ReticulaKeybinds.onMenuKey(event)) {
			cir.setReturnValue(true);
		}
	}
}
