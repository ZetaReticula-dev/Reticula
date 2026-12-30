package usa.reticula.entities.custom.client;

import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.util.Mth;

/**
 * The adult brown bear: a blocky head with a deep muzzle, and a rump that stands higher than the shoulders. Rearing up works
 * like vanilla's {@code PolarBearModel}, with its own offsets because the body turns around the hips at a different spot.
 */
public class BrownBearModel extends QuadrupedModel<PolarBearRenderState> {
	public BrownBearModel(final ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(48, 29).addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 8.0F)
				.texOffs(84, 29).addBox("mouth", -2.0F, 0.0F, -13.0F, 4.0F, 5.0F, 5.0F)
				.texOffs(104, 0).addBox("right_ear", -5.0F, -7.0F, -5.0F, 3.0F, 2.0F, 2.0F)
				.texOffs(104, 0).mirror().addBox("left_ear", 2.0F, -7.0F, -5.0F, 3.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, 9.0F, -14.0F));
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-8.0F, -12.0F, -12.0F, 16.0F, 17.0F, 12.0F)
				.texOffs(56, 0).addBox("shoulders", -7.0F, -10.0F, -22.0F, 14.0F, 15.0F, 10.0F)
				.texOffs(0, 29).addBox("rump", -7.0F, -11.0F, 0.0F, 14.0F, 14.0F, 5.0F),
				PartPose.offset(0.0F, 12.0F, 8.0F));
		root.addOrReplaceChild("right_hind_leg", CubeListBuilder.create()
				.texOffs(0, 48).addBox(-3.0F, 0.0F, -4.0F, 6.0F, 10.0F, 8.0F), PartPose.offset(-4.5F, 14.0F, 8.5F));
		root.addOrReplaceChild("left_hind_leg", CubeListBuilder.create()
				.texOffs(0, 48).mirror().addBox(-3.0F, 0.0F, -4.0F, 6.0F, 10.0F, 8.0F), PartPose.offset(4.5F, 14.0F, 8.5F));
		root.addOrReplaceChild("right_front_leg", CubeListBuilder.create()
				.texOffs(48, 47).addBox(-3.0F, 0.0F, -3.5F, 6.0F, 14.0F, 7.0F), PartPose.offset(-4.5F, 10.0F, -9.5F));
		root.addOrReplaceChild("left_front_leg", CubeListBuilder.create()
				.texOffs(48, 47).mirror().addBox(-3.0F, 0.0F, -3.5F, 6.0F, 14.0F, 7.0F), PartPose.offset(4.5F, 10.0F, -9.5F));
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(final PolarBearRenderState state) {
		super.setupAnim(state);
		final float stand = state.standScale * state.standScale;
		this.body.xRot -= stand * (float) Math.PI * 0.35F;
		this.head.y -= stand * 20.0F;
		this.head.z += stand * 12.5F;
		this.head.xRot += stand * (float) Math.PI * 0.08F;
		for (final ModelPart leg : new ModelPart[] {this.rightFrontLeg, this.leftFrontLeg}) {
			leg.y -= stand * 13.0F;
			leg.z += stand * 8.5F;
			leg.xRot -= stand * (float) Math.PI * 0.28F;
		}
		if (state instanceof final BrownBearRenderState brown) {
			this.sit(brown.sit);
			this.scratch(brown.scratch, state.ageInTicks);
		}
	}

	/** Rump on the ground, chest up, hind legs out in front and forepaws hanging. */
	private void sit(final float amount) {
		if (amount <= 0.0F) {
			return;
		}
		this.body.xRot -= amount * 0.87F;
		this.body.y += amount * 6.0F;
		this.head.y -= amount * 9.0F;
		this.head.z += amount * 10.0F;
		for (final ModelPart leg : new ModelPart[] {this.rightFrontLeg, this.leftFrontLeg}) {
			leg.y -= amount * 6.5F;
			leg.z += amount * 7.5F;
			leg.xRot = Mth.lerp(amount, leg.xRot, -0.5F);
		}
		for (final ModelPart leg : new ModelPart[] {this.rightHindLeg, this.leftHindLeg}) {
			leg.y += amount * 6.0F;
			leg.z -= amount * 5.0F;
			leg.xRot = Mth.lerp(amount, leg.xRot, -(float) Math.PI * 0.5F);
		}
		this.rightHindLeg.x -= amount * 1.5F;
		this.leftHindLeg.x += amount * 1.5F;
	}

	/** Side to side and up and down against the trunk. */
	private void scratch(final float amount, final float age) {
		if (amount <= 0.0F) {
			return;
		}
		final float side = Mth.sin(age * 0.45F) * amount;
		final float up = Mth.sin(age * 0.9F) * amount;
		for (final ModelPart part : new ModelPart[] {this.body, this.head, this.rightFrontLeg, this.leftFrontLeg}) {
			part.x += side * 1.5F;
			part.y += up;
		}
		this.body.zRot += side * 0.06F;
		this.head.zRot += side * 0.1F;
	}
}
