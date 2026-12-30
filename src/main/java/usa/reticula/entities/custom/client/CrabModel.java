package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Fiddler crab: a wide shell with eyes standing off its front edge, a small right claw, an oversized left claw held across the
 * face with a hinged lower finger, and three thin legs a side. Modelled facing -z like every vanilla model;
 * {@link CritterRenderers.CrabRenderer} turns it sideways while it walks. 64x32 skin: shell (0,0), small claw (34,0), big claw
 * (0,12) with palm (22,12) and lower finger (34,12), leg (0,18), eye (12,18), arm (16,18). The box list is mirrored in
 * {@code dev_textures/crab/render3d.py}, the skin previewer.
 */
public class CrabModel extends EntityModel<CritterRenderers.CrabRenderState> {
	private static final float LEG_DROOP = 0.42F;
	private static final float LEG_SPREAD = 0.35F;
	private static final int LEGS_PER_SIDE = 3;

	private final ModelPart bigClaw;
	private final ModelPart lowerFinger;
	private final ModelPart smallClaw;
	private final ModelPart[] leftLegs = new ModelPart[LEGS_PER_SIDE];
	private final ModelPart[] rightLegs = new ModelPart[LEGS_PER_SIDE];

	public CrabModel(final ModelPart root) {
		super(root);
		this.bigClaw = root.getChild("big_claw");
		this.lowerFinger = this.bigClaw.getChild("lower_finger");
		this.smallClaw = root.getChild("small_claw");
		for (int i = 0; i < LEGS_PER_SIDE; i++) {
			this.leftLegs[i] = root.getChild("left_leg" + i);
			this.rightLegs[i] = root.getChild("right_leg" + i);
		}
	}

	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("shell", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -5.0F, -3.5F, 10.0F, 5.0F, 7.0F)
				.texOffs(12, 18).addBox(-3.0F, -7.0F, -4.0F, 1.0F, 3.0F, 1.0F)
				.texOffs(12, 18).mirror().addBox(2.0F, -7.0F, -4.0F, 1.0F, 3.0F, 1.0F)
				.texOffs(16, 18).addBox(4.0F, -4.0F, -4.6F, 2.0F, 2.0F, 2.0F)
				.texOffs(16, 18).mirror(false).addBox(-6.0F, -3.0F, -4.6F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
		final PartDefinition bigClaw = root.addOrReplaceChild("big_claw", CubeListBuilder.create()
				.texOffs(0, 12).addBox(-7.0F, -3.0F, -3.0F, 8.0F, 3.0F, 3.0F)
				.texOffs(22, 12).addBox(-2.0F, 0.0F, -3.0F, 3.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(6.0F, 18.5F, -4.5F, 0.0F, -0.3F, -0.3F));
		// Slightly shrunk so its faces don't flicker against the palm's where the two overlap at the hinge.
		bigClaw.addOrReplaceChild("lower_finger", CubeListBuilder.create()
				.texOffs(34, 12).addBox(-5.0F, 0.0F, -3.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.08F));
		root.addOrReplaceChild("small_claw", CubeListBuilder.create().texOffs(34, 0).addBox(-1.5F, -1.5F, -3.0F, 3.0F, 3.0F, 3.0F),
				PartPose.offsetAndRotation(-6.0F, 20.0F, -4.0F, 0.0F, -0.35F, 0.6F));
		for (int i = 0; i < LEGS_PER_SIDE; i++) {
			final float z = -2.0F + i * 2.25F;
			final float spread = (i - 1) * LEG_SPREAD;
			root.addOrReplaceChild("right_leg" + i, CubeListBuilder.create().texOffs(0, 18).addBox(-5.0F, 0.0F, -0.5F, 5.0F, 1.0F, 1.0F),
					PartPose.offsetAndRotation(-4.5F, 21.0F, z, 0.0F, spread, -LEG_DROOP));
			root.addOrReplaceChild("left_leg" + i, CubeListBuilder.create().texOffs(0, 18).mirror().addBox(0.0F, 0.0F, -0.5F, 5.0F, 1.0F, 1.0F),
					PartPose.offsetAndRotation(4.5F, 21.0F, z, 0.0F, -spread, LEG_DROOP));
		}
		return LayerDefinition.create(mesh, 64, 32);
	}

	public void translateToClaw(final PoseStack poseStack) {
		this.root().translateAndRotate(poseStack);
		this.bigClaw.translateAndRotate(poseStack);
	}

	@Override
	public void setupAnim(final CritterRenderers.CrabRenderState state) {
		super.setupAnim(state);
		this.animateLegs(state.walkAnimationPos * 2.0F, Math.min(state.walkAnimationSpeed * 2.0F, 1.0F));

		final float age = state.ageInTicks;
		final float breathe = Mth.sin(age * 0.08F) * 0.04F;
		this.bigClaw.zRot += breathe;
		this.smallClaw.zRot -= breathe * 2.0F;
		this.smallClaw.yRot += Mth.sin(age * 0.15F) * 0.12F;

		if (state.wave > 0.0F) {
			final float raised = 1.15F + Mth.sin(age * 0.45F) * 0.3F;
			this.bigClaw.zRot = Mth.lerp(state.wave, this.bigClaw.zRot, raised);
			this.bigClaw.yRot = Mth.lerp(state.wave, this.bigClaw.yRot, -0.15F);
			this.lowerFinger.zRot -= state.wave * 0.12F;
		}

		if (state.raving) {
			// Both claws up, pumping to a shared beat, legs tapping.
			final float beat = Mth.sin(state.danceTime * 0.7F);
			this.bigClaw.zRot = 1.15F + beat * 0.35F;
			this.smallClaw.zRot -= 1.0F - beat * 0.35F;
			this.animateLegs(state.danceTime * 0.7F, 0.6F);
		}

		if (state.clawless) {
			// A stub while the new claw grows.
			this.bigClaw.xScale = 0.3F;
			this.bigClaw.yScale = 0.5F;
			this.bigClaw.zScale = 0.5F;
		}

		if (state.angry) {
			this.lowerFinger.zRot -= 0.25F;
		}
		if (state.pinch > 0.0F) {
			// Claw jabs forward over the whole swing; the finger opens on the way out and snaps shut at the end.
			final float jab = Mth.sin(state.pinch * (float) Math.PI);
			this.bigClaw.yRot -= jab * 0.9F;
			this.bigClaw.zRot += jab * 0.2F;
			this.bigClaw.z -= jab * 2.0F;
			this.lowerFinger.zRot = -0.08F - 0.55F * Mth.sin(Math.min(state.pinch * 1.6F, 1.0F) * (float) Math.PI);
		}
	}

	private void animateLegs(final float walk, final float speed) {
		for (int i = 0; i < LEGS_PER_SIDE; i++) {
			final float phase = walk + i * (float) Math.PI * 0.66F;
			// Only lifts, never dips: the feet rest on the ground at LEG_DROOP.
			final float rightLift = Math.max(Mth.cos(phase), 0.0F) * 0.5F * speed;
			final float leftLift = Math.max(Mth.cos(phase + (float) Math.PI), 0.0F) * 0.5F * speed;
			this.rightLegs[i].zRot += rightLift;
			this.leftLegs[i].zRot -= leftLift;
			this.rightLegs[i].yRot += Mth.sin(phase) * 0.2F * speed;
			this.leftLegs[i].yRot += Mth.sin(phase) * 0.2F * speed;
		}
	}
}
