package usa.reticula.entities.custom.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Box lists for the wild fish, written by {@code dev_textures/fish_entities/export_java.py} from the same files that paint
 * the skins. Don't edit by hand: change the fish's {@code gen.py} and export again. {@link FishModel} animates the bones.
 */
public final class FishModels {
	private FishModels() {
	}

	public static LayerDefinition createLargemouthBass() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 8.0F, 7.0F)
				.texOffs(22, 0).addBox(0.0F, -7.0F, -3.0F, 0.0F, 4.0F, 11.0F),
				PartPose.offset(0.0F, 19.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(22, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 6.0F, 5.0F)
				.texOffs(15, 0).addBox(-2.0F, 1.0F, -6.0F, 4.0F, 2.0F, 1.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(40, 0).addBox(-1.5F, -3.0F, 0.0F, 3.0F, 6.0F, 5.0F)
				.texOffs(35, -4).addBox(0.0F, 3.0F, 1.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(44, 6).addBox(0.0F, -4.0F, 5.0F, 0.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(51, -4).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -3.0F, 0.0F, 0.6109F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(56, -1).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -3.0F, 0.0F, -0.6109F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createBluegill() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -5.0F, -3.0F, 3.0F, 9.0F, 7.0F)
				.texOffs(34, -9).addBox(0.0F, -9.0F, -2.0F, 0.0F, 5.0F, 9.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(20, 0).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 7.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(52, 0).addBox(-1.0F, -3.5F, 0.0F, 2.0F, 6.0F, 3.0F)
				.texOffs(13, -5).addBox(0.0F, 2.5F, -2.0F, 0.0F, 4.0F, 5.0F)
				.texOffs(34, 1).addBox(0.0F, -3.5F, 3.0F, 0.0F, 7.0F, 4.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(42, 1).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(1.5F, 0.5F, -2.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(42, 4).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(-1.5F, 0.5F, -2.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createRainbowTrout() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.5F, -5.0F, 4.0F, 6.0F, 8.0F)
				.texOffs(16, -5).addBox(0.0F, -7.5F, -2.0F, 0.0F, 4.0F, 5.0F),
				PartPose.offset(0.0F, 20.5F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 6.0F)
				.texOffs(0, -4).addBox(0.0F, 2.5F, 2.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(24, 5).addBox(0.0F, -4.0F, 6.0F, 0.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(37, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -4.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(54, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -4.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createYellowPerch() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 7.0F, 6.0F)
				.texOffs(29, -11).addBox(0.0F, -8.0F, -4.0F, 0.0F, 5.0F, 11.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(18, 0).addBox(-1.5F, -3.0F, -5.0F, 3.0F, 6.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(46, 0).addBox(-1.0F, -2.5F, 0.0F, 2.0F, 5.0F, 5.0F)
				.texOffs(0, -3).addBox(0.0F, 2.5F, 1.0F, 0.0F, 2.0F, 3.0F)
				.texOffs(34, 1).addBox(0.0F, -3.5F, 5.0F, 0.0F, 7.0F, 4.0F),
				PartPose.offset(0.0F, -0.5F, 2.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(12, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(1.5F, 1.0F, -3.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(55, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(-1.5F, 1.0F, -3.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createNorthernPike() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 5.0F, 10.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(36, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F)
				.texOffs(47, 3).addBox(-1.5F, -1.0F, -9.0F, 3.0F, 3.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(18, 0).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 4.0F, 6.0F)
				.texOffs(30, -5).addBox(0.0F, -6.0F, 0.0F, 0.0F, 4.0F, 5.0F)
				.texOffs(48, -4).addBox(0.0F, 2.0F, 1.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(0, -5).addBox(0.0F, -4.5F, 6.0F, 0.0F, 9.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 5.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(56, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.0F, -4.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(36, 4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.0F, -4.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createCatfish() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 6.0F, 7.0F)
				.texOffs(17, -4).addBox(0.0F, -9.0F, -4.0F, 0.0F, 5.0F, 4.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		final PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(42, 4).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 5.0F, 6.0F)
				.texOffs(42, -6).addBox(0.0F, 3.0F, 0.0F, 0.0F, 3.0F, 6.0F)
				.texOffs(54, -5).addBox(0.0F, -4.0F, 6.0F, 0.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, -1.0F, 2.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(21, 10).addBox(0.0F, 0.0F, -1.0F, 4.0F, 0.0F, 3.0F),
				PartPose.offsetAndRotation(2.5F, 1.5F, -4.0F, 0.0F, -0.3491F, 0.2618F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(29, 10).addBox(-4.0F, 0.0F, -1.0F, 4.0F, 0.0F, 3.0F),
				PartPose.offsetAndRotation(-2.5F, 1.5F, -4.0F, 0.0F, 0.3491F, -0.2618F));
		head.addOrReplaceChild("right_whisker", CubeListBuilder.create()
				.texOffs(41, 3).addBox(0.0F, 0.0F, -0.5F, 5.0F, 0.0F, 1.0F),
				PartPose.offsetAndRotation(3.0F, 0.0F, -5.5F, 0.0F, -0.6981F, 0.2618F));
		head.addOrReplaceChild("left_whisker", CubeListBuilder.create()
				.texOffs(16, 5).addBox(-5.0F, 0.0F, -0.5F, 5.0F, 0.0F, 1.0F),
				PartPose.offsetAndRotation(-3.0F, 0.0F, -5.5F, 0.0F, 0.6981F, -0.2618F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createCarp() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -5.0F, -4.0F, 4.0F, 9.0F, 8.0F)
				.texOffs(24, 2).addBox(0.0F, -9.0F, -2.0F, 0.0F, 5.0F, 10.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 7.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-1.5F, -3.5F, 0.0F, 3.0F, 7.0F, 5.0F)
				.texOffs(37, -3).addBox(0.0F, 3.5F, 1.0F, 0.0F, 3.0F, 3.0F)
				.texOffs(44, 7).addBox(0.0F, -4.5F, 5.0F, 0.0F, 9.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(0, -4).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -3.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(16, -4).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -3.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createSturgeon() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.0F, -6.0F, 4.0F, 5.0F, 11.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(19, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F)
				.texOffs(66, 0).addBox(-1.5F, -0.5F, -9.0F, 3.0F, 2.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -6.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(30, 0).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 4.0F, 8.0F)
				.texOffs(0, -5).addBox(0.0F, -5.0F, 3.0F, 0.0F, 3.0F, 5.0F)
				.texOffs(31, -3).addBox(0.0F, 2.0F, 4.0F, 0.0F, 2.0F, 3.0F)
				.texOffs(52, -7).addBox(0.0F, -6.5F, 8.0F, 0.0F, 9.0F, 7.0F),
				PartPose.offset(0.0F, -0.5F, 5.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(41, 0).addBox(0.0F, 0.0F, 0.0F, 4.0F, 0.0F, 3.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -5.0F, 0.0F, -0.2618F, 0.2618F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(74, 0).addBox(-4.0F, 0.0F, 0.0F, 4.0F, 0.0F, 3.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -5.0F, 0.0F, 0.2618F, -0.2618F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createMackerel() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -3.0F, -4.0F, 3.0F, 5.0F, 8.0F)
				.texOffs(14, -4).addBox(0.0F, -6.0F, -3.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(22, 0).addBox(-1.5F, -2.0F, -5.0F, 3.0F, 4.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(38, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 5.0F)
				.texOffs(22, -2).addBox(0.0F, 2.0F, 0.0F, 0.0F, 2.0F, 2.0F)
				.texOffs(0, -4).addBox(0.0F, -3.5F, 5.0F, 0.0F, 7.0F, 4.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(33, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(1.5F, 0.0F, -4.0F, 0.0F, 0.6109F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(47, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(-1.5F, 0.0F, -4.0F, 0.0F, -0.6109F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createTuna() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 7.0F, 9.0F)
				.texOffs(19, -6).addBox(0.0F, -7.0F, -4.0F, 0.0F, 3.0F, 6.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(28, 0).addBox(-2.0F, -3.0F, -6.0F, 4.0F, 6.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(48, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 6.0F)
				.texOffs(0, -3).addBox(0.0F, -6.5F, -1.0F, 0.0F, 4.0F, 3.0F)
				.texOffs(42, -3).addBox(0.0F, 2.5F, 0.0F, 0.0F, 4.0F, 3.0F)
				.texOffs(66, -5).addBox(0.0F, -5.5F, 6.0F, 0.0F, 11.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(76, -6).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(2.5F, 0.0F, -5.0F, 0.0F, 0.3491F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(88, -6).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 6.0F),
				PartPose.offsetAndRotation(-2.5F, 0.0F, -5.0F, 0.0F, -0.3491F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createHerring() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.0F, -3.0F, -3.0F, 2.0F, 5.0F, 7.0F)
				.texOffs(0, -3).addBox(0.0F, -5.0F, -1.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(18, 0).addBox(-1.0F, -2.0F, -4.0F, 2.0F, 4.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(38, 0).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 3.0F, 4.0F)
				.texOffs(44, -3).addBox(0.0F, 1.5F, 0.0F, 0.0F, 1.0F, 3.0F)
				.texOffs(30, -4).addBox(0.0F, -3.5F, 4.0F, 0.0F, 7.0F, 4.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(11, -2).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(1.0F, 1.0F, -3.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(15, -2).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(-1.0F, 1.0F, -3.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createRedSnapper() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -5.0F, -4.0F, 4.0F, 9.0F, 7.0F)
				.texOffs(0, 5).addBox(0.0F, -8.0F, -4.0F, 0.0F, 4.0F, 11.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(22, 0).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(40, 0).addBox(-1.5F, -3.5F, 0.0F, 3.0F, 7.0F, 5.0F)
				.texOffs(0, -3).addBox(0.0F, 3.5F, 1.0F, 0.0F, 3.0F, 3.0F)
				.texOffs(40, 7).addBox(0.0F, -4.5F, 5.0F, 0.0F, 9.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(15, -5).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(2.0F, 0.5F, -3.0F, 0.0F, 0.6109F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(35, -5).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(-2.0F, 0.5F, -3.0F, 0.0F, -0.6109F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createFlounder() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 2.0F, 9.0F),
				PartPose.offset(0.0F, 23.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(25, 0).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 4.0F)
				.texOffs(0, 0).addBox(-2.5F, -2.0F, -3.0F, 2.0F, 1.0F, 2.0F)
				.texOffs(0, 3).addBox(0.5F, -2.0F, -2.0F, 2.0F, 1.0F, 2.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(45, 0).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 3.0F)
				.texOffs(0, 11).addBox(-3.5F, 0.0F, 3.0F, 7.0F, 0.0F, 4.0F),
				PartPose.offset(0.0F, 0.0F, 5.0F));
		body.addOrReplaceChild("right_fringe_fin", CubeListBuilder.create()
				.texOffs(33, 5).addBox(0.0F, 0.0F, 0.0F, 3.0F, 0.0F, 12.0F),
				PartPose.offsetAndRotation(4.0F, 0.0F, -5.0F, 0.0F, 0.0F, 0.1047F));
		body.addOrReplaceChild("left_fringe_fin", CubeListBuilder.create()
				.texOffs(39, 5).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 0.0F, 12.0F),
				PartPose.offsetAndRotation(-4.0F, 0.0F, -5.0F, 0.0F, 0.0F, -0.1047F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createSwordfish() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.5F, -5.0F, 4.0F, 6.0F, 9.0F)
				.texOffs(17, -5).addBox(0.0F, -9.5F, -5.0F, 0.0F, 6.0F, 5.0F),
				PartPose.offset(0.0F, 20.5F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(46, 0).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 5.0F)
				.texOffs(64, 0).addBox(-0.5F, -0.5F, -15.0F, 1.0F, 1.0F, 10.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(26, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 7.0F)
				.texOffs(0, -4).addBox(0.0F, 2.5F, 1.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(64, -5).addBox(0.0F, -5.0F, 7.0F, 0.0F, 10.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(39, -5).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -4.0F, 0.0F, 0.5236F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(76, -5).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -4.0F, 0.0F, -0.5236F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createPiranha() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -5.0F, -3.0F, 3.0F, 8.0F, 6.0F)
				.texOffs(39, -4).addBox(0.0F, -8.0F, -1.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(18, 0).addBox(-1.5F, -4.0F, -4.0F, 3.0F, 5.0F, 4.0F)
				.texOffs(42, 0).addBox(-1.5F, 1.0F, -5.0F, 3.0F, 2.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(32, 0).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 6.0F, 3.0F)
				.texOffs(12, -5).addBox(0.0F, 3.0F, -2.0F, 0.0F, 3.0F, 5.0F)
				.texOffs(42, 3).addBox(0.0F, -3.0F, 3.0F, 0.0F, 6.0F, 4.0F),
				PartPose.offset(0.0F, -1.0F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(0, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(1.5F, 1.0F, -2.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(28, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(-1.5F, 1.0F, -2.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createAlligatorGar() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.0F, -7.0F, 4.0F, 5.0F, 12.0F),
				PartPose.offset(0.0F, 21.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(60, 0).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F)
				.texOffs(40, 0).addBox(-1.5F, -1.0F, -11.0F, 3.0F, 3.0F, 7.0F),
				PartPose.offset(0.0F, 0.0F, -7.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(20, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 7.0F)
				.texOffs(33, -4).addBox(0.0F, -5.5F, 2.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(53, -4).addBox(0.0F, 2.5F, 2.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(0, -5).addBox(0.0F, -3.5F, 7.0F, 0.0F, 7.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 5.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(72, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.0F, -6.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(80, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.0F, -6.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createKoi() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 7.0F, 8.0F)
				.texOffs(30, 2).addBox(0.0F, -7.0F, -2.0F, 0.0F, 4.0F, 9.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(38, 0).addBox(-2.0F, -3.0F, -5.0F, 4.0F, 6.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -4.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(19, 11).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 5.0F)
				.texOffs(0, -3).addBox(0.0F, 2.5F, 1.0F, 0.0F, 3.0F, 3.0F)
				.texOffs(24, -7).addBox(0.0F, -5.5F, 5.0F, 0.0F, 11.0F, 7.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(51, -5).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -3.0F, 0.0F, 0.7854F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(48, 6).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 5.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -3.0F, 0.0F, -0.7854F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createLionfish() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -4.0F, -3.0F, 3.0F, 7.0F, 6.0F)
				.texOffs(18, 1).addBox(0.0F, -11.0F, -4.0F, 0.0F, 7.0F, 8.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(45, 4).addBox(-1.5F, -3.0F, -5.0F, 3.0F, 6.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(34, 11).addBox(-1.0F, -2.5F, 0.0F, 2.0F, 5.0F, 4.0F)
				.texOffs(0, -3).addBox(0.0F, 2.5F, 1.0F, 0.0F, 3.0F, 3.0F)
				.texOffs(0, 8).addBox(0.0F, -3.5F, 4.0F, 0.0F, 7.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fan", CubeListBuilder.create()
				.texOffs(18, -8).addBox(0.0F, -4.5F, 0.0F, 0.0F, 9.0F, 8.0F),
				PartPose.offsetAndRotation(1.5F, -0.5F, -3.0F, 0.0F, 0.8727F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fan", CubeListBuilder.create()
				.texOffs(34, -8).addBox(0.0F, -4.5F, 0.0F, 0.0F, 9.0F, 8.0F),
				PartPose.offsetAndRotation(-1.5F, -0.5F, -3.0F, 0.0F, -0.8727F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createAnglerfish() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 6.0F, 10.0F),
				PartPose.offset(0.0F, 19.0F, 0.0F));
		final PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 5.0F, 4.0F)
				.texOffs(86, -4).addBox(0.0F, -5.0F, 0.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(0, -5).addBox(0.0F, -4.0F, 4.0F, 0.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, 4.0F));
		head.addOrReplaceChild("jaw", CubeListBuilder.create()
				.texOffs(34, 0).addBox(-3.5F, -2.0F, -5.0F, 7.0F, 3.0F, 12.0F)
				.texOffs(72, 0).addBox(-3.5F, -4.0F, -5.0F, 7.0F, 2.0F, 0.0F),
				PartPose.offset(0.0F, 4.0F, 0.0F));
		head.addOrReplaceChild("lure", CubeListBuilder.create()
				.texOffs(60, -6).addBox(0.0F, -5.0F, -5.5F, 0.0F, 5.0F, 6.0F)
				.texOffs(38, 0).addBox(-1.0F, -2.0F, -6.5F, 2.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, -4.0F, -0.5F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(94, -3).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 3.0F),
				PartPose.offsetAndRotation(3.5F, 0.5F, -1.0F, 0.0F, 0.7854F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(100, -3).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 3.0F),
				PartPose.offsetAndRotation(-3.5F, 0.5F, -1.0F, 0.0F, -0.7854F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	public static LayerDefinition createArcticChar() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-2.0F, -3.5F, -5.0F, 4.0F, 6.0F, 8.0F)
				.texOffs(16, -5).addBox(0.0F, -7.5F, -2.0F, 0.0F, 4.0F, 5.0F),
				PartPose.offset(0.0F, 20.5F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(24, 0).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -5.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-1.5F, -2.5F, 0.0F, 3.0F, 5.0F, 6.0F)
				.texOffs(0, -4).addBox(0.0F, 2.5F, 2.0F, 0.0F, 3.0F, 4.0F)
				.texOffs(24, 5).addBox(0.0F, -4.0F, 6.0F, 0.0F, 8.0F, 5.0F),
				PartPose.offset(0.0F, -0.5F, 3.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(37, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(2.0F, 1.5F, -4.0F, 0.0F, 0.6981F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(54, -4).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 4.0F),
				PartPose.offsetAndRotation(-2.0F, 1.5F, -4.0F, 0.0F, -0.6981F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createEel() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -2.5F, -8.0F, 3.0F, 4.0F, 8.0F),
				PartPose.offset(0.0F, 21.5F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(44, 5).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 6.0F),
				PartPose.offset(0.0F, 0.0F, -8.0F));
		final PartDefinition middle = body.addOrReplaceChild("middle", CubeListBuilder.create()
				.texOffs(22, 0).addBox(-1.5F, -2.0F, 0.0F, 3.0F, 4.0F, 8.0F)
				.texOffs(14, -8).addBox(0.0F, -3.0F, 0.0F, 0.0F, 1.0F, 8.0F),
				PartPose.offset(0.0F, -0.5F, 0.0F));
		middle.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(0, 12).addBox(-1.0F, -1.5F, 0.0F, 2.0F, 3.0F, 7.0F)
				.texOffs(36, -11).addBox(0.0F, -2.5F, 0.0F, 0.0F, 5.0F, 11.0F),
				PartPose.offset(0.0F, 0.0F, 8.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(0, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(1.5F, 0.5F, -8.0F, 0.0F, 0.7854F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(58, -3).addBox(0.0F, -1.0F, 0.0F, 0.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(-1.5F, 0.5F, -8.0F, 0.0F, -0.7854F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	public static LayerDefinition createCavefish() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-1.5F, -3.5F, -3.0F, 3.0F, 6.0F, 7.0F)
				.texOffs(13, -5).addBox(0.0F, -6.5F, -1.0F, 0.0F, 3.0F, 5.0F),
				PartPose.offset(0.0F, 20.5F, 0.0F));
		body.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(20, 0).addBox(-2.0F, -2.5F, -5.0F, 4.0F, 5.0F, 5.0F),
				PartPose.offset(0.0F, 0.0F, -3.0F));
		body.addOrReplaceChild("tail", CubeListBuilder.create()
				.texOffs(38, 0).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 5.0F)
				.texOffs(13, -1).addBox(0.0F, 2.0F, 0.0F, 0.0F, 2.0F, 4.0F)
				.texOffs(52, -4).addBox(0.0F, -3.0F, 5.0F, 0.0F, 6.0F, 4.0F),
				PartPose.offset(0.0F, -0.5F, 4.0F));
		body.addOrReplaceChild("right_pectoral_fin", CubeListBuilder.create()
				.texOffs(33, -4).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(1.5F, 1.0F, -3.0F, 0.0F, 0.7854F, 0.0F));
		body.addOrReplaceChild("left_pectoral_fin", CubeListBuilder.create()
				.texOffs(52, 2).addBox(0.0F, -1.5F, 0.0F, 0.0F, 3.0F, 4.0F),
				PartPose.offsetAndRotation(-1.5F, 1.0F, -3.0F, 0.0F, -0.7854F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}
}
