package usa.reticula.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;

import usa.reticula.blocks.custom.power_armor.client.PowerArmorLayer;

/** Nobody can see who's inside shut power armor, and elbows would stick out of it. Making them invisible would also take their shadow. */
@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererArmorMixin {
	@Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
	private void espresso_flavored$hideWearer(final LivingEntityRenderState state, final boolean isBodyVisible, final boolean forceTransparent,
			final boolean appearGlowing, final CallbackInfoReturnable<RenderType> info) {
		if (PowerArmorLayer.hides(state)) {
			info.setReturnValue(null);
		}
	}
}
