package usa.reticula.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;

import usa.reticula.blocks.custom.power_armor.client.PowerArmorClient;
import usa.reticula.blocks.custom.power_armor.client.PowerArmorLayer;

/** Power armor needs to know who wears it before they're drawn, and to replace their arms in first person. No event does any of it. */
@Mixin(AvatarRenderer.class)
abstract class AvatarRendererArmorMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void espresso_flavored$wearArmor(final Avatar avatar, final AvatarRenderState state, final float partialTicks, final CallbackInfo info) {
		PowerArmorLayer.extract(avatar, state, partialTicks);
	}

	@Inject(method = "submitRightHand", at = @At("HEAD"), cancellable = true)
	private void espresso_flavored$replaceRightArm(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final Identifier skin,
			final boolean hasSleeve, final CallbackInfo info) {
		if (PowerArmorClient.submitArm(poseStack, collector, lightCoords, false)) {
			info.cancel();
		}
	}

	@Inject(method = "submitLeftHand", at = @At("HEAD"), cancellable = true)
	private void espresso_flavored$replaceLeftArm(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final Identifier skin,
			final boolean hasSleeve, final CallbackInfo info) {
		if (PowerArmorClient.submitArm(poseStack, collector, lightCoords, true)) {
			info.cancel();
		}
	}
}
