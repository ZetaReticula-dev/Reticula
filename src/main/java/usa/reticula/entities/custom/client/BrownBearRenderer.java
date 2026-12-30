package usa.reticula.entities.custom.client;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.polarbear.PolarBearModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.resources.Identifier;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.BrownBear;

/** Copies vanilla's {@code PolarBearRenderer}. The adult has its own model; the cub is vanilla's baby polar bear in our skin. */
public class BrownBearRenderer extends AgeableMobRenderer<BrownBear, PolarBearRenderState, QuadrupedModel<PolarBearRenderState>> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("brown_bear"), "main");
	private static final Identifier TEXTURE = Reticula.id("textures/entity/bear/brown_bear.png");
	private static final Identifier BABY_TEXTURE = Reticula.id("textures/entity/bear/brown_bear_baby.png");

	public BrownBearRenderer(final EntityRendererProvider.Context context) {
		super(context, new BrownBearModel(context.bakeLayer(LAYER)), new PolarBearModel(context.bakeLayer(ModelLayers.POLAR_BEAR_BABY)), 0.9F);
	}

	@Override
	public Identifier getTextureLocation(final PolarBearRenderState state) {
		return state.isBaby ? BABY_TEXTURE : TEXTURE;
	}

	@Override
	public PolarBearRenderState createRenderState() {
		return new BrownBearRenderState();
	}

	@Override
	public void extractRenderState(final BrownBear entity, final PolarBearRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.standScale = entity.getStandingAnimationScale(partialTicks);
		if (state instanceof final BrownBearRenderState brown) {
			brown.sit = entity.getSitAmount(partialTicks);
			brown.scratch = entity.getScratchAmount(partialTicks);
		}
	}
}
