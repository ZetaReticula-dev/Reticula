package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.items.custom.client.ToolBeltColumn;

/**
 * Moves the potion effects beside the inventory over, past the tool belt's column. Where that leaves no room for them,
 * {@code canSeeEffects} says so and they show in the corner of the screen as usual.
 */
@Mixin(EffectsInInventory.class)
public abstract class EffectsInInventoryToolBeltMixin {
	@Shadow
	@Final
	private AbstractContainerScreen<?> screen;

	@ModifyExpressionValue(
		method = {"canSeeEffects", "extractRenderState"},
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;imageWidth:I")
	)
	private int reticula$pastToolBelt(final int width) {
		return width + ToolBeltColumn.extraWidth(this.screen);
	}
}
