package usa.reticula.items.custom.client;

import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * Draws a worn tool belt on players as a second skin layer: the body and legs of vanilla's {@code PlayerModel}
 * jacket/pants overlay ({@link HumanoidModel#OVERLAY_SCALE}), textured from the {@code tool_belt} equipment asset
 * through {@link EquipmentLayerRenderer} the way {@code HumanoidArmorLayer} draws armor. Being skin-sized, any chestplate
 * or leggings (inflated further) covers it rather than it drawing over them.
 * <p>
 * The texture is the standard 64x32 humanoid equipment layout, except the left leg reads its own UV at (40, 16) (the
 * right arm's spot, unused here) instead of mirroring the right leg, since the belt's pouches aren't symmetric.
 */
public class ToolBeltLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("tool_belt"), "main");
	public static final ResourceKey<EquipmentAsset> ASSET = ResourceKey.create(EquipmentAssets.ROOT_ID, Reticula.id("tool_belt"));
	/** Set by {@code AvatarRendererToolBeltMixin} from {@code WornToolBelt.DISPLAYED}. */
	public static final RenderStateDataKey<Boolean> WORN = RenderStateDataKey.create(() -> "reticula:worn_tool_belt");

	private final HumanoidModel<AvatarRenderState> model;
	private final EquipmentLayerRenderer equipmentRenderer;
	// Built on first render: item components aren't bound yet at client init or when renderers are first created.
	private ItemStack stack;

	public ToolBeltLayer(final RenderLayerParent<AvatarRenderState, PlayerModel> renderer, final EntityModelSet modelSet,
			final EquipmentLayerRenderer equipmentRenderer) {
		super(renderer);
		this.model = new HumanoidModel<>(modelSet.bakeLayer(LAYER));
		this.equipmentRenderer = equipmentRenderer;
	}

	private ItemStack stack() {
		if (this.stack == null) {
			this.stack = new ItemStack(ReticulaItems.TOOL_BELT);
		}
		return this.stack;
	}

	public static LayerDefinition createLayer() {
		final CubeDeformation scale = new CubeDeformation(HumanoidModel.OVERLAY_SCALE);
		final MeshDefinition mesh = HumanoidModel.createMesh(scale, 0.0F);
		mesh.getRoot().addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(40, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, scale), PartPose.offset(1.9F, 12.0F, 0.0F));
		mesh.getRoot().retainExactParts(Set.of("body", "right_leg", "left_leg"));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final AvatarRenderState state,
			final float yRot,
			final float xRot) {
		if (state.isInvisible || !state.getDataOrDefault(WORN, false)) {
			return;
		}
		this.equipmentRenderer.renderLayers(EquipmentClientInfo.LayerType.HUMANOID, ASSET, this.model, state, this.stack(), poseStack,
				submitNodeCollector, lightCoords, state.outlineColor);
	}
}
