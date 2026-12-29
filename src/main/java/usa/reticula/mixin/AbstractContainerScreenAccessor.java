package usa.reticula.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where a container screen's window is, and its size. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
	@Accessor("leftPos")
	int reticula$leftPos();

	@Accessor("topPos")
	int reticula$topPos();

	@Accessor("imageWidth")
	int reticula$imageWidth();

	@Accessor("imageHeight")
	int reticula$imageHeight();
}
