package usa.reticula.entities.custom.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * A thin body with antennae and a fore and hind wing on each side (zero-height boxes, the same trick as vanilla's bee
 * wings). 32x32 skin: fore wing at (0,0), hind wing at (0,5), body at (0,12), head at (16,12), antennae at (0,20). On a
 * horizontal box face the first texture row is the back edge, so skins hold the wings tail end up.
 */
public class ButterflyModel extends EntityModel<CritterRenderers.ButterflyRenderState> {
	private static final float BODY_Y = 21.0F;
	private static final float BEAT_SPEED = 1.1F;
	private static final float HIND_WING_LAG = 0.5F;

	private final ModelPart body;
	private final ModelPart antennae;
	private final ModelPart leftForeWing;
	private final ModelPart rightForeWing;
	private final ModelPart leftHindWing;
	private final ModelPart rightHindWing;

	public ButterflyModel(final ModelPart root) {
		// culled: a flat wing's top and underside faces share one plane and would z-fight if both drew from either side
		super(root, RenderTypes::entityCutoutCull);
		this.body = root.getChild("body");
		this.antennae = this.body.getChild("antennae");
		this.leftForeWing = this.body.getChild("left_fore_wing");
		this.rightForeWing = this.body.getChild("right_fore_wing");
		this.leftHindWing = this.body.getChild("left_hind_wing");
		this.rightHindWing = this.body.getChild("right_hind_wing");
	}

	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		final PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 12).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 7.0F)
						.texOffs(16, 12).addBox(-0.5F, -0.5F, -4.0F, 1.0F, 1.0F, 1.0F),
				PartPose.offset(0.0F, BODY_Y, 0.0F));
		body.addOrReplaceChild("antennae",
				CubeListBuilder.create().texOffs(0, 20).addBox(-2.5F, 0.0F, -3.0F, 5.0F, 0.0F, 3.0F),
				PartPose.offset(0.0F, -0.5F, -4.0F));
		body.addOrReplaceChild("right_fore_wing",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -5.0F, 7.0F, 0.0F, 5.0F),
				PartPose.offset(-0.5F, -0.5F, 0.0F));
		body.addOrReplaceChild("left_fore_wing",
				CubeListBuilder.create().texOffs(0, 0).mirror().addBox(0.0F, 0.0F, -5.0F, 7.0F, 0.0F, 5.0F),
				PartPose.offset(0.5F, -0.5F, 0.0F));
		body.addOrReplaceChild("right_hind_wing",
				CubeListBuilder.create().texOffs(0, 5).addBox(-7.0F, 0.0F, 0.0F, 7.0F, 0.0F, 7.0F),
				PartPose.offset(-0.5F, -0.5F, 0.0F));
		body.addOrReplaceChild("left_hind_wing",
				CubeListBuilder.create().texOffs(0, 5).mirror().addBox(0.0F, 0.0F, 0.0F, 7.0F, 0.0F, 7.0F),
				PartPose.offset(0.5F, -0.5F, 0.0F));
		return LayerDefinition.create(mesh, 32, 32);
	}

	/** Bursts of wingbeats fading into short glides on raised wings; the body sinks on each upstroke, as real ones do. */
	@Override
	public void setupAnim(final CritterRenderers.ButterflyRenderState state) {
		super.setupAnim(state);
		final float time = state.ageInTicks + state.flapOffset;
		final float effort = Math.clamp(Mth.sin(time * 0.09F) * 1.5F + 0.9F, 0.08F, 1.0F);
		final float beat = time * BEAT_SPEED;
		final float fore = 0.4F + Mth.sin(beat) * 0.85F * effort;
		final float hind = 0.35F + Mth.sin(beat - HIND_WING_LAG) * 0.7F * effort;
		this.rightForeWing.zRot = fore;
		this.leftForeWing.zRot = -fore;
		this.rightHindWing.zRot = hind;
		this.leftHindWing.zRot = -hind;
		this.antennae.xRot = -0.45F + Mth.sin(time * 0.25F) * 0.08F;
		this.body.xRot = -0.15F * effort;
		this.body.y = BODY_Y + Mth.sin(time * 0.2F) * 0.8F + Mth.sin(beat) * 0.6F * effort;
	}
}
