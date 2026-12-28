package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.WildFish;

/** Vanilla's {@code CodRenderer} with the model, skin and swimming style passed in, one instance per species. */
public class FishRenderer extends MobRenderer<WildFish, LivingEntityRenderState, FishModel> {
	private final Identifier texture;
	private final FishModel.Swim swim;

	public FishRenderer(final EntityRendererProvider.Context context, final String name, final float shadow, final FishModel.Swim swim) {
		super(context, new FishModel(context.bakeLayer(layer(name)), swim), shadow);
		this.texture = Reticula.id("textures/entity/fish/" + name + ".png");
		this.swim = swim;
	}

	public static ModelLayerLocation layer(final String name) {
		return new ModelLayerLocation(Reticula.id(name), "main");
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(final LivingEntityRenderState state) {
		return this.texture;
	}

	@Override
	protected void setupRotations(final LivingEntityRenderState state, final PoseStack poseStack, final float bodyRot, final float scale) {
		super.setupRotations(state, poseStack, bodyRot, scale);
		// A flatfish already lies on its side, so it neither wags nor tips over on land.
		if (this.swim.flat()) {
			return;
		}
		poseStack.rotateDegrees(Axis.YP, 4.3F * Mth.sin(this.swim.speed() * state.ageInTicks));
		if (!state.isInWater) {
			poseStack.translate(0.1F, 0.1F, -0.1F);
			poseStack.rotateDegrees(Axis.ZP, 90.0F);
		}
	}
}
