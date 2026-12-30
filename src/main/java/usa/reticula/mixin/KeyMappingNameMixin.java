package usa.reticula.mixin;

import java.util.function.Supplier;

import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import usa.reticula.keybind.Keybind;
import usa.reticula.keybind.ReticulaKeybinds;

/** Lets {@code Component.keybind} name a {@link Keybind}, which isn't a {@code KeyMapping}, by its translation key. */
@Mixin(KeyMapping.class)
public abstract class KeyMappingNameMixin {
	@Inject(method = "createNameSupplier", at = @At("HEAD"), cancellable = true)
	private static void reticula$nameKeybind(final String name, final CallbackInfoReturnable<Supplier<Component>> cir) {
		for (final Keybind keybind : ReticulaKeybinds.all()) {
			if (name.equals(keybind.translationKey())) {
				cir.setReturnValue(keybind::displayName);
				return;
			}
		}
	}
}
