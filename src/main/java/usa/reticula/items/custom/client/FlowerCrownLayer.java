package usa.reticula.items.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;

import usa.reticula.Reticula;
import usa.reticula.items.custom.FlowerCrownItem;

/**
 * A worn flower crown: a vine band with a large bloom on each side, a small one on each corner and leaves between, posed
 * with the head. All crowns share the model and differ in texture.
 * <p>
 * The crowns' equipment asset ({@code equipment/flower_crown.json}) exists only so vanilla doesn't put the flat item on
 * the head: {@code HumanoidArmorLayer.shouldRender} looks for an asset. An asset needs at least one layer, so it has one
 * for leggings, which is never drawn in the head slot.
 */
public class FlowerCrownLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("flower_crown"), "main");

	/** Just outside the skin's hat layer, which is 0.5 out from the head, so the band hugs the head without flickering against it. */
	private static final CubeDeformation BAND = new CubeDeformation(0.6F, 0.0F, 0.6F);

	private final Model<Unit> model;

	public FlowerCrownLayer(final RenderLayerParent<S, M> renderer, final ModelPart crown) {
		super(renderer);
		this.model = new Model.Simple(crown, RenderTypes::entityCutout);
	}

	public static LayerDefinition createLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("band", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 2.0F, 8.0F, BAND), PartPose.ZERO);
		for (int i = 0; i < 4; i++) {
			final PartDefinition side = root.addOrReplaceChild("side_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, i * Mth.HALF_PI, 0.0F));
			plane(side, "bloom", 0, 12, 7, 8, 0.0F, -4.5F, -5.2F, -0.08F);
			plane(side, "right_leaf", 22, 12, 4, 3, -3.5F, -6.5F, -4.8F, 0.3F);
			plane(side, "left_leaf", 22, 12, 4, 3, 3.5F, -4.5F, -4.8F, 0.3F);
			final PartDefinition corner = root.addOrReplaceChild("corner_" + i, CubeListBuilder.create(),
					PartPose.rotation(0.0F, i * Mth.HALF_PI + Mth.HALF_PI / 2.0F, 0.0F));
			plane(corner, "bloom", 14, 12, 4, 4, 0.0F, -4.75F, -6.8F, -0.08F);
		}
		return LayerDefinition.create(mesh, 64, 32);
	}

	/** A flat cutout standing on the middle of its bottom edge. Only its front is painted, since the render type draws both sides. */
	private static void plane(final PartDefinition parent, final String name, final int u, final int v, final int width, final int height,
			final float x, final float y, final float z, final float tilt) {
		parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-width / 2.0F, -height, 0.0F, width, height, 0.0F),
				PartPose.offsetAndRotation(x, y, z, tilt, 0.0F, 0.0F));
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final S state,
			final float yRot,
			final float xRot) {
		if (!(state.headEquipment.getItem() instanceof final FlowerCrownItem crown)) {
			return;
		}
		poseStack.pushPose();
		this.getParentModel().root().translateAndRotate(poseStack);
		this.getParentModel().head.translateAndRotate(poseStack);
		submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, crown.wornTexture(), lightCoords, OverlayTexture.NO_OVERLAY,
				state.outlineColor);
		poseStack.popPose();
	}
}
