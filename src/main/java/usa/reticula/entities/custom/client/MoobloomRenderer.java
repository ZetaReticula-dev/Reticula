package usa.reticula.entities.custom.client;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.MeshTransformer;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Moobloom;

/**
 * Copy of vanilla's {@code MushroomCowRenderer} minus the mushroom block layer: the flowers are cubes in the model
 * itself (textured from the moobloom skin's own flower sprite), so they animate with the head/body like any other part.
 * Babies get no flowers, same as mooshroom babies get no mushrooms.
 */
public class MoobloomRenderer extends AgeableMobRenderer<Moobloom, LivingEntityRenderState, CowModel> {
	public static final Identifier TEXTURE = Reticula.id("textures/entity/cow/moobloom.png");
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("moobloom"), "main");
	public static final ModelLayerLocation BABY_LAYER = new ModelLayerLocation(Reticula.id("moobloom"), "baby");

	private static final Set<Direction> NORTH_SOUTH = EnumSet.of(Direction.NORTH, Direction.SOUTH);
	private static final Set<Direction> WEST_EAST = EnumSet.of(Direction.WEST, Direction.EAST);

	public MoobloomRenderer(final EntityRendererProvider.Context context) {
		super(context, new CowModel(context.bakeLayer(LAYER)), new CowModel(context.bakeLayer(BABY_LAYER)), 0.7F);
	}

	/**
	 * Vanilla's current {@code CowModel} mesh - including the 1px snout added when cows were redone, which the skin's
	 * muzzle was copied onto - plus five flowers placed to match the Minecraft Earth approval sheet: one on the head,
	 * two pairs along the back. The head is re-added with the horns 1px further back (z -4 instead of vanilla's -5),
	 * matching the sheet.
	 */
	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = CowModel.createBaseCowModel();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", head(), PartPose.offset(0.0F, 4.0F, -8.0F))
				.addOrReplaceChild("flower", flower(), PartPose.offset(0.0F, -3.0F, -3.0F));
		root.addOrReplaceChild("front_right_flower", flower(), PartPose.offset(-3.0F, 3.0F, -2.0F));
		root.addOrReplaceChild("front_left_flower", flower(), PartPose.offset(3.5F, 3.0F, -0.5F));
		root.addOrReplaceChild("back_left_flower", flower(), PartPose.offset(3.0F, 3.0F, 5.5F));
		root.addOrReplaceChild("back_right_flower", flower(), PartPose.offset(-2.5F, 3.0F, 7.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	/**
	 * 26.3's {@code CowModel.BABY_TRANSFORMER} ({@code new BabyModelTransform(false, 8.0F, 6.0F, Set.of("head"))}),
	 * inlined because 26.4 removed both it and {@code BabyModelTransform}: the head moves up 8 and forward 6 at full
	 * size, everything else drops 24 and is halved. Vanilla babies now use {@code BabyCowModel} with a separate baby
	 * skin, which the moobloom and moolip don't have. Shared with {@code MoolipRenderer}.
	 */
	public static final MeshTransformer BABY_TRANSFORMER = mesh -> {
		final MeshDefinition babyMesh = new MeshDefinition();
		for (final Map.Entry<String, PartDefinition> entry : mesh.getRoot().getChildren()) {
			final UnaryOperator<PartPose> transform = entry.getKey().equals("head")
					? pose -> pose.translated(0.0F, 8.0F, 6.0F)
					: pose -> pose.translated(0.0F, 24.0F, 0.0F).scaled(0.5F);
			babyMesh.getRoot().addOrReplaceChild(entry.getKey(), entry.getValue().transformed(transform));
		}
		return babyMesh;
	};

	/**
	 * {@link #BABY_TRANSFORMER} over the flowerless mesh.
	 */
	public static LayerDefinition createBabyLayer() {
		final MeshDefinition mesh = CowModel.createBaseCowModel();
		mesh.getRoot().addOrReplaceChild("head", head(), PartPose.offset(0.0F, 4.0F, -8.0F));
		return LayerDefinition.create(mesh, 64, 64).apply(BABY_TRANSFORMER);
	}

	/**
	 * Same cubes as {@code CowModel.createBaseCowModel()}'s head, with the horns at z -4 instead of -5.
	 */
	private static CubeListBuilder head() {
		return CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 8.0F, 6.0F)
				.texOffs(1, 33).addBox(-3.0F, 1.0F, -7.0F, 6.0F, 3.0F, 1.0F)
				.texOffs(22, 0).addBox("right_horn", -5.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F)
				.texOffs(22, 0).addBox("left_horn", 4.0F, -5.0F, -4.0F, 1.0F, 3.0F, 1.0F);
	}

	/**
	 * Two zero-thickness planes crossed in a + along the X and Z axes, each showing only its two
	 * broad faces so the cutout render type's back-face culling keeps them from z-fighting. Both planes read the
	 * 4x7 sprite at (56, 7)/(60, 7) - the skin's original sprite at (60, 7) plus a mirrored copy beside it.
	 */
	private static CubeListBuilder flower() {
		return CubeListBuilder.create()
				.texOffs(56, 7).addBox(-2.0F, -7.0F, 0.0F, 4.0F, 7.0F, 0.0F, NORTH_SOUTH)
				.texOffs(56, 3).addBox(0.0F, -7.0F, -2.0F, 0.0F, 7.0F, 4.0F, WEST_EAST);
	}

	@Override
	public Identifier getTextureLocation(final LivingEntityRenderState state) {
		return TEXTURE;
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}
}
