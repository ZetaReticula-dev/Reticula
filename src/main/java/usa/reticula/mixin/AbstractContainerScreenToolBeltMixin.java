package usa.reticula.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import usa.reticula.items.custom.client.ToolBeltRow;

/**
 * Hosts {@link ToolBeltRow} in the survival inventory: draws it at the head of {@code extractSlots}, after the
 * background and labels and before the slots on top of it, and keeps {@code hasClickedOutside} from counting clicks on
 * it as outside the screen. The row hangs below the panel's bottom edge, so without that vanilla would turn a click on
 * one of its slots into slot -999 and throw the carried item. {@code AbstractRecipeBookScreen}'s override ANDs this
 * result with its own, so it covers the inventory screen too. A mixin because there's no Fabric hook for either.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenToolBeltMixin {
	@Shadow
	protected int leftPos;
	@Shadow
	protected int topPos;

	@Inject(method = "extractSlots", at = @At("HEAD"))
	private void reticula$extractToolBeltRow(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		if (ToolBeltRow.isShown((AbstractContainerScreen<?>) (Object) this)) {
			ToolBeltRow.extract(graphics, this.leftPos, this.topPos);
		}
	}

	@Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true)
	private void reticula$insideToolBeltRow(final double mouseX, final double mouseY, final CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && ToolBeltRow.isShown((AbstractContainerScreen<?>) (Object) this)
				&& ToolBeltRow.contains(mouseX, mouseY, this.leftPos, this.topPos)) {
			cir.setReturnValue(false);
		}
	}
}
