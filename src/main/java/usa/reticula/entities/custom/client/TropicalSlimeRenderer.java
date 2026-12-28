package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.AbstractCubeMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.cubemob.Slime;

import usa.reticula.Reticula;

/**
 * Copy of vanilla's {@code SlimeRenderer}, pointed at this mod's layers/textures. The inner texture is an
 * {@link AnimatedEntityTexture} (registered in {@code ReticulaClient}), so the body is drawn exactly like a
 * vanilla slime's - only the bound texture changes frame to frame.
 */
public class TropicalSlimeRenderer extends AbstractCubeMobRenderer<Slime, SlimeRenderState, SlimeModel> {
	public static final Identifier TEXTURE = Reticula.id("textures/entity/slime/tropical_slime.png");
	public static final Identifier OUTER_TEXTURE = Reticula.id("textures/entity/slime/tropical_slime_outer.png");
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("tropical_slime"), "main");
	public static final ModelLayerLocation OUTER_LAYER = new ModelLayerLocation(Reticula.id("tropical_slime"), "outer");
	public static final ModelLayerLocation EYES_LAYER = new ModelLayerLocation(Reticula.id("tropical_slime"), "eyes");

	public TropicalSlimeRenderer(final EntityRendererProvider.Context context) {
		super(context, new SlimeModel(context.bakeLayer(LAYER)));
		this.addLayer(new TropicalSlimeEyesLayer(this, context.getModelSet()));
		this.addLayer(new TropicalSlimeOuterLayer(this, context.getModelSet()));
	}

	/**
	 * Same inner cube as {@code SlimeModel.createInnerBodyLayer()}, but the texture is a 64x32 layout drawn at 2x
	 * (128x64 per frame) with the net at (0, 20) instead of (0, 16), and no eyes/mouth - those come from
	 * {@link TropicalSlimeEyesLayer}.
	 */
	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 20).addBox(-3.0F, 17.0F, -3.0F, 6.0F, 6.0F, 6.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 32);
	}

	/**
	 * Vanilla's eye/mouth cubes from {@code SlimeModel.createInnerBodyLayer()} on their own, so they can be drawn with
	 * the vanilla slime texture.
	 */
	public static LayerDefinition createEyesLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("right_eye", CubeListBuilder.create().texOffs(32, 0).addBox(-3.25F, 18.0F, -3.5F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("left_eye", CubeListBuilder.create().texOffs(32, 4).addBox(1.25F, 18.0F, -3.5F, 2.0F, 2.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(32, 8).addBox(0.0F, 21.0F, -3.5F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 64, 32);
	}

	/**
	 * Same cube as {@code SlimeModel.createOuterBodyLayer()}, but the texture is its own 64x32 file holding only the
	 * outer net at 2x, so the layer's texture size is the net's own 32x16 units rather than vanilla's 64x32.
	 */
	public static LayerDefinition createOuterLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 16.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 32, 16);
	}

	@Override
	protected void scale(final SlimeRenderState state, final PoseStack poseStack) {
		this.downscaleSlightly(poseStack);
		super.scale(state, poseStack);
	}

	@Override
	public Identifier getTextureLocation(final SlimeRenderState state) {
		return TEXTURE;
	}

	@Override
	public SlimeRenderState createRenderState() {
		return new SlimeRenderState();
	}
}
