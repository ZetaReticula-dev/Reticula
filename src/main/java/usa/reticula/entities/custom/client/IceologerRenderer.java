package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.resources.Identifier;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Iceologer;

/**
 * Copy of vanilla's {@code EvokerRenderer} (held item only shown while casting) using {@link IceologerModel} for the
 * hood and cape. {@code EvokerRenderer} itself can't be extended for this since it bakes the evoker's model layer.
 */
public class IceologerRenderer extends IllagerRenderer<Iceologer, EvokerRenderState> {
	public static final Identifier TEXTURE = Reticula.id("textures/entity/illager/iceologer.png");
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("iceologer"), "main");

	public IceologerRenderer(final EntityRendererProvider.Context context) {
		super(context, new IceologerModel(context.bakeLayer(LAYER)), 0.5F);
		this.addLayer(new ItemInHandLayer<EvokerRenderState, IllagerModel<EvokerRenderState>>(this) {
			@Override
			public void submit(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final int lightCoords,
					final EvokerRenderState state, final float yRot, final float xRot) {
				if (state.isCastingSpell) {
					super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
				}
			}
		});
	}

	@Override
	public Identifier getTextureLocation(final EvokerRenderState state) {
		return TEXTURE;
	}

	@Override
	public EvokerRenderState createRenderState() {
		return new EvokerRenderState();
	}

	@Override
	public void extractRenderState(final Iceologer entity, final EvokerRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.isCastingSpell = entity.isCastingSpell();
	}
}
