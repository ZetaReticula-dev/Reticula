package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Vanilla draws the eyes/mouth as part of the inner body model, but the tropical slime's animated inner texture has
 * no eye pixels, so they're drawn here as their own cutout pass with the vanilla slime texture instead.
 */
public class TropicalSlimeEyesLayer extends RenderLayer<SlimeRenderState, SlimeModel> {
	private final SlimeModel model;

	public TropicalSlimeEyesLayer(final RenderLayerParent<SlimeRenderState, SlimeModel> renderer, final EntityModelSet modelSet) {
		super(renderer);
		this.model = new SlimeModel(modelSet.bakeLayer(TropicalSlimeRenderer.EYES_LAYER));
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final SlimeRenderState state,
			final float yRot,
			final float xRot) {
		if (!state.isInvisible) {
			submitNodeCollector.submitModel(this.model, state, poseStack, RenderTypes.entityCutout(SlimeRenderer.SLIME_LOCATION),
					lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
		}
	}
}
