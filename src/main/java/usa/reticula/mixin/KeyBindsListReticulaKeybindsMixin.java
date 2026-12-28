package usa.reticula.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

import usa.reticula.keybind.Keybind;
import usa.reticula.keybind.KeybindListEntry;
import usa.reticula.keybind.ReticulaKeybinds;

/**
 * Appends a "Reticula" section to vanilla's Controls > Key Binds list ({@code KeyBindsList}'s constructor TAIL),
 * with a {@link KeybindListEntry} per {@link ReticulaKeybinds} binding. The list is built only from
 * {@code options.keyMappings}, and these two-slot bindings aren't {@code KeyMapping}s, so without this they'd be
 * reachable only through the tool belt's sneak + use.
 */
@Mixin(KeyBindsList.class)
public abstract class KeyBindsListReticulaKeybindsMixin extends ContainerObjectSelectionList<KeyBindsList.Entry> {
	protected KeyBindsListReticulaKeybindsMixin(final Minecraft minecraft, final int width, final int height, final int y, final int itemHeight) {
		super(minecraft, width, height, y, itemHeight);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void reticula$addReticulaKeybinds(final KeyBindsScreen keyBindsScreen, final Minecraft minecraft, final CallbackInfo ci) {
		final KeyBindsList list = (KeyBindsList) (Object) this;
		this.addEntry(list.new CategoryEntry(ReticulaKeybinds.CATEGORY));
		for (final Keybind keybind : ReticulaKeybinds.all()) {
			this.addEntry(new KeybindListEntry(list, keybind));
		}
	}
}
