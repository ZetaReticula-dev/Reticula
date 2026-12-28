package usa.reticula.entities.custom.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;

/**
 * Vanilla's {@code IllagerModel} plus the Dungeons iceologer's hood and cape, on a 128x64 skin whose left half is the
 * vanilla illager layout. The cape swings back with walking speed like the player cape, so the legs don't clip it.
 */
public class IceologerModel extends IllagerModel<EvokerRenderState> {
	private static final float CAPE_REST_ANGLE = 0.1F;
	private final ModelPart cape;

	public IceologerModel(final ModelPart root) {
		super(root);
		this.cape = root.getChild("body").getChild("cape");
	}

	/**
	 * Copy of {@code IllagerModel.createBodyLayer()}'s parts at the same texture offsets. The hood is a 9x11x9 box
	 * centered on the 8x10x8 head; the cape is 9x20x1, hung from the back of the robe (which is dilated 0.5).
	 */
	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		final PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F), PartPose.ZERO);
		head.addOrReplaceChild("hat",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.45F)), PartPose.ZERO);
		head.addOrReplaceChild("nose",
				CubeListBuilder.create().texOffs(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 4.0F, 2.0F), PartPose.offset(0.0F, -2.0F, 0.0F));
		head.addOrReplaceChild("hood",
				CubeListBuilder.create().texOffs(70, 33).addBox(-4.5F, -10.5F, -4.5F, 9.0F, 11.0F, 9.0F), PartPose.ZERO);
		final PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 12.0F, 6.0F)
				.texOffs(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 20.0F, 6.0F, new CubeDeformation(0.5F)), PartPose.ZERO);
		body.addOrReplaceChild("cape",
				CubeListBuilder.create().texOffs(99, 16).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 20.0F, 1.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.5F, CAPE_REST_ANGLE, 0.0F, 0.0F));
		final PartDefinition arms = root.addOrReplaceChild("arms", CubeListBuilder.create()
				.texOffs(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F)
				.texOffs(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, -1.0F, -0.75F, 0.0F, 0.0F));
		arms.addOrReplaceChild("left_shoulder",
				CubeListBuilder.create().texOffs(44, 22).mirror().addBox(4.0F, -2.0F, -2.0F, 4.0F, 8.0F, 4.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(0, 22).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-2.0F, 12.0F, 0.0F));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(2.0F, 12.0F, 0.0F));
		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(40, 46).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(-5.0F, 2.0F, 0.0F));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(40, 46).mirror().addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F), PartPose.offset(5.0F, 2.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(final EvokerRenderState state) {
		super.setupAnim(state);
		this.cape.xRot = CAPE_REST_ANGLE + state.walkAnimationSpeed * 0.8F;
	}
}
