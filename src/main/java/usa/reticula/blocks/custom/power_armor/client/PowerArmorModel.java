package usa.reticula.blocks.custom.power_armor.client;

import usa.reticula.Reticula;
import java.util.EnumSet;
import java.util.Set;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;


/**
 * The copper suit. To open, the wheel on the back turns once. After a moment everything lets go together: the helmet tips forward, the tanks
 * swing up on their panel, the hips open like a pair of doors, the calves drop back, and the arms turn aside.
 */
class PowerArmorModel extends SuitModel {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("copper_power_armor"), "main");
	public static final Identifier TEXTURE = Reticula.id("textures/entity/copper_power_armor.png");

	/** The helmet is open where the neck goes. In models, down is up. */
	static final Set<Direction> NO_BOTTOM = EnumSet.complementOf(EnumSet.of(Direction.UP));
	/** The front half of the suit is hollow, and open towards the back half. */
	private static final Set<Direction> NO_BACK = EnumSet.complementOf(EnumSet.of(Direction.SOUTH));
	private static final Set<Direction> SIDES = EnumSet.of(Direction.WEST, Direction.NORTH, Direction.EAST);

	private static final float SCALE = 0.93F;
	/** Where the legs start. The user's pictures only show it standing, and with less than this it walked like a penguin. */
	private static final float HIPS = 8.4F;

	private static final float WHEEL_TURN = Mth.TWO_PI;
	private static final float HELMET_TIP = 57.0F * Mth.DEG_TO_RAD;
	private static final float TANKS_SWING = 103.5F * Mth.DEG_TO_RAD;
	private static final float HIP_SWING = 108.0F * Mth.DEG_TO_RAD;
	private static final float CALF_DROP = 47.5F * Mth.DEG_TO_RAD;
	private static final float SLEEVE_TIP = 24.0F * Mth.DEG_TO_RAD;
	private static final float SLEEVE_TURN = 118.3F * Mth.DEG_TO_RAD;
	private static final float SLEEVE_LEAN = 16.9F * Mth.DEG_TO_RAD;
	private static final float PAD_TIP = 5.0F * Mth.DEG_TO_RAD;
	/** How far the shoulder pads droop, and how far they rise when it opens. */
	private static final float PAD_DROOP = 6.0F * Mth.DEG_TO_RAD;
	private static final float PAD_RISE = -2.0F * Mth.DEG_TO_RAD;

	private final ModelPart tanks;
	private final ModelPart wheel;
	private final ModelPart joint;
	private final ModelPart rightHip;
	private final ModelPart leftHip;
	private final ModelPart rightCalf;
	private final ModelPart leftCalf;
	private final ModelPart rightSleeve;
	private final ModelPart leftSleeve;
	private final ModelPart rightPad;
	private final ModelPart leftPad;

	public PowerArmorModel(final ModelPart root) {
		super(root);
		this.tanks = this.body.getChild("tanks");
		this.wheel = this.tanks.getChild("wheel");
		this.joint = this.body.getChild("joint");
		this.rightHip = this.rightLeg.getChild("hip");
		this.leftHip = this.leftLeg.getChild("hip");
		this.rightCalf = this.rightLeg.getChild("calf");
		this.leftCalf = this.leftLeg.getChild("calf");
		this.rightSleeve = this.rightArm.getChild("sleeve");
		this.leftSleeve = this.leftArm.getChild("sleeve");
		this.rightPad = this.rightArm.getChild("pad");
		this.leftPad = this.leftArm.getChild("pad");
	}

	/**
	 * Measured from the user's pictures. One pixel of the texture is one unit here, which makes the suit 36 units tall; {@link #SCALE} makes
	 * it fit into two blocks. Otherwise it's like every mob: y goes down from the neck, and the front is towards -z.
	 */
	public static LayerDefinition create() {
		return LayerDefinition.create(mesh(), 128, 64);
	}

	/** The steel and tungsten suits change a few parts of it. */
	static MeshDefinition mesh() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();

		// Linings are closed boxes, but the texture is empty where they have to be open.
		final PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.5F, -10.0F, -3.5F, 9.0F, 7.0F, 9.0F, NO_BOTTOM)
				.texOffs(36, 0).addBox(-4.5F, -10.0F, -3.5F, 9.0F, 7.0F, 9.0F, new CubeDeformation(-0.3F))
				.texOffs(56, 52).addBox(-2.0F, -4.15F, -5.4F, 4.0F, 3.0F, 2.0F)
				.texOffs(102, 52).addBox(1.9F, -3.3F, -4.4F, 3.0F, 2.0F, 2.0F)
				.mirror().addBox(-4.9F, -3.3F, -4.4F, 3.0F, 2.0F, 2.0F), PartPose.offset(0.0F, -2.0F, -1.0F));
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);

		// The front half of the suit. Its lining is narrow enough to keep the arms out. The back half is pieces that swing out of the way.
		final PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(72, 0).addBox(-6.0F, -4.6F, -4.5F, 12.0F, 11.0F, 5.0F, NO_BACK)
				.texOffs(78, 52).addBox(-2.1F, 2.95F, -4.6F, 5.0F, 3.0F, 1.0F, EnumSet.of(Direction.NORTH))
				.texOffs(80, 16).addBox(-6.0F, 6.4F, -3.0F, 12.0F, 2.0F, 4.0F, SIDES)
				.texOffs(114, 31).addBox(-2.5F, 6.6F, -4.65F, 5.0F, 5.0F, 2.0F)
				.texOffs(34, 43).addBox(-5.5F, 6.35F, -2.8F, 11.0F, 2.0F, 6.0F)
				.texOffs(0, 16).addBox(-5.0F, -4.4F, -4.2F, 10.0F, 11.0F, 4.0F, new CubeDeformation(-0.6F, 0.0F, 0.0F)), PartPose.ZERO);
		final PartDefinition tanks = body.addOrReplaceChild("tanks", CubeListBuilder.create()
				.texOffs(106, 0).addBox(-4.5F, -2.25F, 4.15F, 9.0F, 13.0F, 1.0F)
				.texOffs(28, 16).addBox(-6.0F, -0.05F, 1.2F, 12.0F, 11.0F, 3.0F)
				.texOffs(18, 52).addBox(-1.0F, 1.95F, 6.8F, 2.0F, 5.0F, 2.0F)
				.texOffs(90, 52).addBox(-2.0F, 2.05F, 6.9F, 4.0F, 2.0F, 2.0F)
				.texOffs(112, 16).addBox(1.0F, -0.4F, 4.9F, 3.0F, 9.0F, 3.0F)
				.mirror().addBox(-4.0F, -0.4F, 4.9F, 3.0F, 9.0F, 3.0F), PartPose.offset(0.0F, -3.75F, -0.7F));
		// Flat, and only one side of it: both would be in the same place and flicker.
		tanks.addOrReplaceChild("wheel", CubeListBuilder.create()
				.texOffs(68, 52).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 0.0F, EnumSet.of(Direction.SOUTH)), PartPose.offset(0.0F, 4.25F, 9.9F));

		// Fills the gap a leg leaves when it swings. It has the belt's picture.
		body.addOrReplaceChild("joint", CubeListBuilder.create()
				.texOffs(34, 43).addBox(-5.5F, 8.3F, -2.8F, 11.0F, 2.0F, 6.0F, new CubeDeformation(-0.6F, 0.0F, -0.6F)), PartPose.ZERO);

		addArm(root, "right_arm", false);
		addArm(root, "left_arm", true);
		addLeg(root, "right_leg", false);
		addLeg(root, "left_leg", true);
		return mesh;
	}

	private static void addArm(final PartDefinition root, final String name, final boolean left) {
		final PartDefinition arm = root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(left ? 6.5F : -6.5F, -3.5F, -0.4F));
		// Turns aside below the shoulder pad.
		arm.addOrReplaceChild("sleeve", CubeListBuilder.create().mirror(!left)
				.texOffs(0, 31).addBox(left ? -1.5F : -3.5F, -0.3F, -1.4F, 5.0F, 6.0F, 6.0F)
				.texOffs(0, 52).addBox(left ? -1.0F : -3.0F, 5.5F, -0.9F, 4.0F, 2.0F, 5.0F)
				.texOffs(58, 16).addBox(left ? -1.4F : -3.6F, 6.7F, -1.4F, 5.0F, 7.0F, 6.0F)
				// The shoulder joint, which only shows when the pad lifts off.
				.texOffs(0, 52).addBox(left ? -0.5F : -3.5F, -2.2F, -0.9F, 4.0F, 2.0F, 5.0F), PartPose.offset(left ? -0.5F : 0.5F, 0.0F, -1.6F));
		arm.addOrReplaceChild("pad", CubeListBuilder.create().mirror(!left)
				.texOffs(22, 31).addBox(left ? 0.0F : -7.0F, 0.0F, -3.5F, 7.0F, 4.0F, 7.0F), PartPose.offset(left ? -1.14F : 1.14F, -3.4F, 0.4F));
	}

	/**
	 * A whole leg, from the belt down. Its thigh is half of a box that's painted all the way around the front of the suit, so each side takes its own
	 * half of that picture, and nothing is painted twice.
	 */
	private static void addLeg(final PartDefinition root, final String name, final boolean left) {
		final float down = 14.0F - HIPS;
		final int half = left ? 6 : 0;
		final PartDefinition leg = root.addOrReplaceChild(name, CubeListBuilder.create()
				.texOffs(80 + half, 18).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 4.0F, NO_BACK)
				.texOffs(70 + (left ? 5 : 0), 31).addBox(left ? -3.0F : -2.0F, 0.0F, -2.1F, 5.0F, down, 3.0F, SIDES)
				.texOffs(90 + (left ? 6 : 0), 43).addBox(left ? -3.0F : -2.5F, down, -2.8F, 5.5F, 2.0F, 5.0F, SIDES)
				.mirror(!left)
				.texOffs(18, 43).addBox(left ? -2.4F : -2.6F, down + 1.4F, -2.6F, 5.0F, 6.0F, 3.0F, SIDES)
				.texOffs(68, 43).addBox(-3.0F, down + 7.2F, -4.6F, 6.0F, 3.0F, 5.0F)
				.texOffs(26, 52).addBox(left ? -2.65F : -2.35F, down + 6.9F, 0.2F, 5.0F, 3.0F, 3.0F), PartPose.offset(left ? 3.0F : -3.0F, HIPS, 0.0F));
		leg.addOrReplaceChild("shin", CubeListBuilder.create().mirror(!left)
				.texOffs(50, 31).addBox(-3.0F, -6.0F, 0.0F, 6.0F, 6.0F, 4.0F, NO_BACK), PartPose.offsetAndRotation(0.0F, down + 7.4F, -3.5F, 0.06F, 0.0F, 0.0F));
		leg.addOrReplaceChild("calf", CubeListBuilder.create().mirror(!left)
				.texOffs(0, 43).addBox(-3.0F, -6.8F, -2.5F, 6.0F, 6.0F, 3.0F), PartPose.offset(0.0F, down + 8.0F, 3.0F));
		// Half of the seat, hinged at the side. The rubber below it is behind the shin until it opens.
		leg.addOrReplaceChild("hip", CubeListBuilder.create().mirror(!left)
				.texOffs(96, 31).addBox(left ? -6.0F : 0.0F, 0.2F, 0.5F, 6.0F, 6.0F, 3.0F)
				.texOffs(42, 52).addBox(left ? -5.5F : 0.5F, 5.6F, 1.2F, 5.0F, 3.0F, 2.0F), PartPose.offset(left ? 3.0F : -3.0F, 8.0F - HIPS, 0.0F));
	}

	@Override
	public void setupAnim(final HumanoidRenderState state) {
		super.setupAnim(state);
		final ModelPart root = this.root();
		root.y = GROUND * (1.0F - SCALE);
		root.xScale = root.yScale = root.zScale = SCALE;
	}

	@Override
	protected float size() {
		return SCALE;
	}

	/** Nothing eases in or out: heavy parts that let go with a clunk. */
	@Override
	protected void open(final float ready, final float opened) {
		this.wheel.zRot = ready * WHEEL_TURN;
		// It'd be in the way of whoever steps in.
		this.joint.visible = opened == 0.0F;
		this.tanks.xRot = opened * TANKS_SWING;
		this.head.xRot += opened * HELMET_TIP;
		this.rightHip.yRot = -opened * HIP_SWING;
		this.leftHip.yRot = opened * HIP_SWING;
		this.rightCalf.xRot = -opened * CALF_DROP;
		this.leftCalf.xRot = -opened * CALF_DROP;
		moveAside(this.rightSleeve, this.rightPad, opened, -1.0F);
		moveAside(this.leftSleeve, this.leftPad, opened, 1.0F);
	}

	/** The pad lifts off the shoulder a bit, and the arm turns outwards below it. Measured from opening.gif, like everything else here. */
	private static void moveAside(final ModelPart sleeve, final ModelPart pad, final float opened, final float side) {
		sleeve.x += side * opened * 1.8F;
		sleeve.y += opened * 1.5F;
		sleeve.z += opened;
		sleeve.xRot = opened * SLEEVE_TIP;
		sleeve.yRot = side * opened * SLEEVE_TURN;
		sleeve.zRot = side * opened * SLEEVE_LEAN;
		pad.x += side * opened * 1.6F;
		pad.y -= opened * 0.8F;
		pad.z -= opened * 0.5F;
		pad.xRot = -opened * PAD_TIP;
		pad.zRot = side * Mth.lerp(opened, PAD_DROOP, PAD_RISE);
	}

	@Override
	protected ModelPart firstPersonArm(final boolean left) {
		final ModelPart arm = left ? this.leftArm : this.rightArm;
		arm.resetPose();
		arm.setPos(left ? 5.5F : -5.5F, -1.0F, 0.0F);
		arm.zRot = left ? -0.1F : 0.1F;
		(left ? this.leftPad : this.rightPad).visible = false;
		return arm;
	}
}
