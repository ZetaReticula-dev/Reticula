package usa.reticula.entities.custom.client;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.client.model.animal.cow.CowModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Moolip;

/**
 * Same setup as {@code MoobloomRenderer} (vanilla's {@code MushroomCowRenderer} minus the mushroom block layer, with
 * the flowers as model cubes), with the moolip's own skin, its larger 6x9 flower and its flower placement.
 */
public class MoolipRenderer extends AgeableMobRenderer<Moolip, LivingEntityRenderState, CowModel> {
	public static final Identifier TEXTURE = Reticula.id("textures/entity/cow/moolip.png");
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Reticula.id("moolip"), "main");
	public static final ModelLayerLocation BABY_LAYER = new ModelLayerLocation(Reticula.id("moolip"), "baby");

	private static final Set<Direction> NORTH_SOUTH = EnumSet.of(Direction.NORTH, Direction.SOUTH);
	private static final Set<Direction> WEST_EAST = EnumSet.of(Direction.WEST, Direction.EAST);

	public MoolipRenderer(final EntityRendererProvider.Context context) {
		super(context, new CowModel(context.bakeLayer(LAYER)), new CowModel(context.bakeLayer(BABY_LAYER)), 0.7F);
	}

	/**
	 * Vanilla's current {@code CowModel} mesh - including the 1px snout added when cows were redone, which the skin's
	 * muzzle was copied onto - plus four flowers placed to match the Minecraft Earth render: one at the very back of the
	 * head, three along the back. The head is re-added with the horns 1px further back (z -4 instead of vanilla's -5),
	 * matching the sheet.
	 */
	public static LayerDefinition createBodyLayer() {
		final MeshDefinition mesh = CowModel.createBaseCowModel();
		final PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("head", head(), PartPose.offset(0.0F, 4.0F, -8.0F))
				.addOrReplaceChild("flower", flower(), PartPose.offset(0.5F, -3.0F, -3.0F));
		root.addOrReplaceChild("middle_right_flower", flower(), PartPose.offset(-4.0F, 3.0F, -1.0F));
		root.addOrReplaceChild("middle_left_flower", flower(), PartPose.offset(4.0F, 3.0F, -1.0F));
		root.addOrReplaceChild("back_flower", flower(), PartPose.offset(-2.0F, 3.0F, 7.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	/**
	 * {@link MoobloomRenderer#BABY_TRANSFORMER} (26.3's {@code CowModel.BABY_TRANSFORMER}) over the flowerless mesh.
	 */
	public static LayerDefinition createBabyLayer() {
		final MeshDefinition mesh = CowModel.createBaseCowModel();
		mesh.getRoot().addOrReplaceChild("head", head(), PartPose.offset(0.0F, 4.0F, -8.0F));
		return LayerDefinition.create(mesh, 64, 64).apply(MoobloomRenderer.BABY_TRANSFORMER);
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
	 * Two zero-thickness planes crossed in a + along the X and Z axes, each showing only its two broad faces so the
	 * cutout render type's back-face culling keeps them from z-fighting. Both planes read the 6x9 sprite at
	 * (16, 40)/(22, 40) - the skin's sprite was moved there from (53, 4), where it overlapped the udder's UVs.
	 */
	private static CubeListBuilder flower() {
		return CubeListBuilder.create()
				.texOffs(16, 40).addBox(-3.0F, -9.0F, 0.0F, 6.0F, 9.0F, 0.0F, NORTH_SOUTH)
				.texOffs(16, 34).addBox(0.0F, -9.0F, -3.0F, 0.0F, 9.0F, 6.0F, WEST_EAST);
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
