package usa.reticula.items.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * The square-cut horns on either side of a worn horned helmet. The helmet itself is ordinary vanilla armor, drawn by
 * {@code HumanoidArmorLayer} from its vanilla equipment asset; this only adds the horns, posed with the head.
 */
public class RamHornsLayer<S extends HumanoidRenderState, M extends HumanoidModel<S>> extends RenderLayer<S, M> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("ram_horns"), "main");
	private static final Identifier TEXTURE = Reticula.id("textures/entity/ram_horns.png");

	/** The helmet's sides are 5 from the middle of the head. A little less, so the horns sink in instead of flickering against it. */
	private static final float HELMET_SIDE = 4.9F;

	private final Model<Unit> model;

	public RamHornsLayer(final RenderLayerParent<S, M> renderer, final ModelPart horns) {
		super(renderer);
		this.model = new Model.Simple(horns, RenderTypes::entityCutout);
	}

	public static LayerDefinition createLayer() {
		final MeshDefinition mesh = new MeshDefinition();
		addHorn(mesh.getRoot(), "right_horn", -1.0F);
		addHorn(mesh.getRoot(), "left_horn", 1.0F);
		return LayerDefinition.create(mesh, 32, 32);
	}

	/**
	 * Four square-cut blocks flat against the helmet: back along the top, down behind, then forward to a tip.
	 * They end above y = -1, the top of a chestplate's shoulders, with room to look up and down a little before they touch it.
	 */
	private static void addHorn(final PartDefinition root, final String name, final float side) {
		final CubeListBuilder horn = CubeListBuilder.create().mirror(side > 0.0F);
		block(horn, side, 0, 0, -8.5F, -3.0F, 4, 3, 7);
		block(horn, side, 0, 11, -5.5F, 0.0F, 3, 4, 4);
		block(horn, side, 14, 11, -4.5F, -3.0F, 3, 3, 3);
		block(horn, side, 14, 17, -4.5F, -5.0F, 2, 2, 2);
		root.addOrReplaceChild(name, horn, PartPose.ZERO);
	}

	private static void block(final CubeListBuilder horn, final float side, final int u, final int v, final float y, final float z,
			final int out, final int height, final int depth) {
		final float x = side > 0.0F ? HELMET_SIDE : -HELMET_SIDE - out;
		horn.texOffs(u, v).addBox(x, y, z, out, height, depth);
	}

	private static boolean horned(final Item item) {
		return item == ReticulaItems.HORNED_LEATHER_HELMET || item == ReticulaItems.HORNED_CHAINMAIL_HELMET
				|| item == ReticulaItems.HORNED_COPPER_HELMET || item == ReticulaItems.HORNED_IRON_HELMET
				|| item == ReticulaItems.HORNED_STEEL_HELMET
				|| item == ReticulaItems.HORNED_GOLDEN_HELMET || item == ReticulaItems.HORNED_DIAMOND_HELMET
				|| item == ReticulaItems.HORNED_NETHERITE_HELMET || item == ReticulaItems.HORNED_TURTLE_HELMET;
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final S state,
			final float yRot,
			final float xRot) {
		if (!horned(state.headEquipment.getItem())) {
			return;
		}
		poseStack.pushPose();
		this.getParentModel().root().translateAndRotate(poseStack);
		this.getParentModel().head.translateAndRotate(poseStack);
		submitNodeCollector.submitModel(this.model, Unit.INSTANCE, poseStack, TEXTURE, lightCoords, OverlayTexture.NO_OVERLAY,
				state.outlineColor);
		poseStack.popPose();
	}
}
