package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Copy of vanilla's {@code SlimeOuterLayer}, which hardcodes {@code ModelLayers.SLIME_OUTER} and the vanilla slime
 * texture rather than reading them from its parent renderer.
 */
public class TropicalSlimeOuterLayer extends RenderLayer<SlimeRenderState, SlimeModel> {
	private final SlimeModel model;

	public TropicalSlimeOuterLayer(final RenderLayerParent<SlimeRenderState, SlimeModel> renderer, final EntityModelSet modelSet) {
		super(renderer);
		this.model = new SlimeModel(modelSet.bakeLayer(TropicalSlimeRenderer.OUTER_LAYER));
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final SlimeRenderState state,
			final float yRot,
			final float xRot) {
		final boolean appearsGlowingWithInvisibility = state.appearsGlowing() && state.isInvisible;
		if (!state.isInvisible || appearsGlowingWithInvisibility) {
			final int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
			if (appearsGlowingWithInvisibility) {
				submitNodeCollector.order(1).submitModel(this.model, state, poseStack,
						RenderTypes.outline(TropicalSlimeRenderer.OUTER_TEXTURE), lightCoords, overlayCoords, state.outlineColor);
			} else {
				submitNodeCollector.order(1).submitModel(this.model, state, poseStack,
						RenderTypes.entityTranslucent(TropicalSlimeRenderer.OUTER_TEXTURE), lightCoords, overlayCoords, state.outlineColor);
			}
		}
	}
}
