package usa.reticula.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.entities.WornBackpack;
import usa.reticula.entities.WornToolBelt;
import usa.reticula.items.custom.client.BackpackLayer;
import usa.reticula.items.custom.client.GliderLayer;
import usa.reticula.items.custom.client.ToolBeltLayer;

/**
 * Copies {@link WornToolBelt#DISPLAYED} and {@link WornBackpack#DISPLAYED} onto the render state at the end of
 * {@link AvatarRenderer#extractRenderState}, and lets {@link GliderLayer} pose a gliding player, since layers only see the state, never the entity. A mixin because
 * Fabric's render state data has no extraction event of its own.
 */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererToolBeltMixin {
	@Inject(
		method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
		at = @At("TAIL")
	)
	private void reticula$extractToolBelt(final Avatar entity, final AvatarRenderState state, final float partialTicks, final CallbackInfo ci) {
		state.setData(ToolBeltLayer.WORN, entity.hasAttached(WornToolBelt.DISPLAYED));
		state.setData(BackpackLayer.WORN, entity.hasAttached(WornBackpack.DISPLAYED));
		GliderLayer.extract(entity, state);
	}
}
