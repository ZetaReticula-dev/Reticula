package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Whatever the crab has stolen, gripped in its big claw. */
public class CrabHeldItemLayer extends RenderLayer<CritterRenderers.CrabRenderState, CrabModel> {
	public CrabHeldItemLayer(final RenderLayerParent<CritterRenderers.CrabRenderState, CrabModel> parent) {
		super(parent);
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int light,
			final CritterRenderers.CrabRenderState state, final float yRot, final float xRot) {
		if (state.heldItem.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		this.getParentModel().translateToClaw(poseStack);
		// Between the fingers; model space has y pointing down, so the item is turned upright.
		poseStack.translate(-5.0F / 16.0F, 2.0F / 16.0F, -1.5F / 16.0F);
		poseStack.rotateDegrees(Axis.XP, 180.0F);
		poseStack.scale(0.75F, 0.75F, 0.75F);
		state.heldItem.submit(poseStack, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}
}
