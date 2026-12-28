package usa.reticula.blocks.custom.client;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import usa.reticula.Reticula;

/**
 * The record player's crank, split out of the block model so {@link CrankRecordPlayerRenderer} can turn it. Built
 * like vanilla's {@code BellModel} (pixel coordinates, Y up, in a north-facing block), but in two layers because the
 * iron arm and the wooden handle each use their own block texture: one model can only carry one sprite.
 */
public class CrankRecordPlayerCrankModel extends Model<Float> {
	public static final ModelLayerLocation METAL_LAYER = new ModelLayerLocation(Reticula.id("crank_record_player_crank"), "metal");
	public static final ModelLayerLocation HANDLE_LAYER = new ModelLayerLocation(Reticula.id("crank_record_player_crank"), "handle");

	private static final String CRANK = "crank";
	/** Where the shaft leaves the cabinet's east side; the crank turns around the X axis through here. */
	private static final PartPose PIVOT = PartPose.offset(15.0F, 4.0F, 8.0F);

	private final ModelPart crank;

	public CrankRecordPlayerCrankModel(final ModelPart root) {
		super(root, RenderTypes::entitySolid);
		this.crank = root.getChild(CRANK);
	}

	public static LayerDefinition createMetalLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild(CRANK, CubeListBuilder.create()
				.texOffs(0, 0).addBox(0.0F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F)
				.texOffs(4, 4).addBox(1.0F, -0.5F, -0.5F, 0.75F, 3.5F, 1.0F), PIVOT);
		return LayerDefinition.create(mesh, 16, 16);
	}

	public static LayerDefinition createHandleLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild(CRANK, CubeListBuilder.create()
				.texOffs(2, 6).addBox(1.75F, 2.0F, -0.5F, 1.5F, 1.0F, 1.0F), PIVOT);
		return LayerDefinition.create(mesh, 16, 16);
	}

	/** {@code angle} in radians. */
	@Override
	public void setupAnim(final Float angle) {
		super.setupAnim(angle);
		this.crank.xRot = angle;
	}
}
