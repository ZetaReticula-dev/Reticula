package usa.reticula.entities.custom.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The snare ball as two skin layers, like a player head and its hat: an 8 pixel cube, and the same cube a quarter pixel larger
 * all round whose see-through pixels show the dark jaw line of the one below. Centred on the origin with its button facing -z
 * like every vanilla model. The lid is the top 5 rows and swings on a hinge at the back of the seam. The base's outer layer is a
 * row taller than the base: that row holds only the lower teeth, in the gaps the lid's teeth leave. The pearl inside is a second
 * layer with the same parts, so the renderer can draw it full bright. 64x64 skin: lid (0,0) and its outer layer (32,0), base
 * (0,16) and (32,16), pearl planes (0,32) and (32,32). The skins and their previewer are in {@code dev_textures/snare_ball_v2/}.
 */
public class SnareBallModel extends EntityModel<SnareBallRenderer.State> {
	private static final float OPEN_ANGLE = -1.75F;
	private static final PartPose HINGE = PartPose.offset(0.0F, 1.0F, 4.0F);
	private static final PartPose SEAM = PartPose.offset(0.0F, 1.0F, 0.0F);
	/** Half a side's height growth each way; the boxes using it sit 0.125 off so all of it goes outward and none past the seam. */
	private static final CubeDeformation OUTER = new CubeDeformation(0.25F, 0.125F, 0.25F);

	private final ModelPart lid;

	public SnareBallModel(final ModelPart root) {
		super(root);
		this.lid = root.getChild("lid");
	}

	public static LayerDefinition createShellLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("lid", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -5.0F, -8.0F, 8.0F, 5.0F, 8.0F)
				.texOffs(32, 0).addBox(-4.0F, -5.125F, -8.0F, 8.0F, 5.0F, 8.0F, OUTER), HINGE);
		root.addOrReplaceChild("base", CubeListBuilder.create()
				.texOffs(0, 16).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F)
				.texOffs(32, 16).addBox(-4.0F, -0.875F, -4.0F, 8.0F, 4.0F, 8.0F, OUTER), SEAM);
		return LayerDefinition.create(mesh, 64, 64);
	}

	/** Sits a hair proud of the seam so it doesn't flicker against the flat inner faces. */
	public static LayerDefinition createPearlLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("lid", CubeListBuilder.create().texOffs(0, 32).addBox(-4.0F, 0.02F, -8.0F, 8.0F, 0.0F, 8.0F), HINGE);
		root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(32, 32).addBox(-4.0F, -0.02F, -4.0F, 8.0F, 0.0F, 8.0F), SEAM);
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(final SnareBallRenderer.State state) {
		super.setupAnim(state);
		this.lid.xRot = OPEN_ANGLE * state.open;
	}
}
