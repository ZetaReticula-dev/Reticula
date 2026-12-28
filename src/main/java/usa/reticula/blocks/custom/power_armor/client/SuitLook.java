package usa.reticula.blocks.custom.power_armor.client;

import usa.reticula.blocks.ReticulaBlocks;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import java.util.function.Function;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;

import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import com.mojang.serialization.DataResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;


/** What each kind of power armor looks like, on a player, on the ground and on the screen. */
/** How each kind of power armor looks. Another mod adds its own with {@link #add}. */
public final class SuitLook {
	private static final List<SuitLook> ALL = new ArrayList<>();

	public static final SuitLook COPPER = add("copper", ReticulaBlocks.COPPER_POWER_ARMOR, PowerArmorModel.LAYER, PowerArmorModel::create, PowerArmorModel::new,
			PowerArmorModel.TEXTURE, 0xFFC56E52, 0xFF6FE0D8);

	static final Codec<SuitLook> CODEC = Codec.STRING.comapFlatMap(name -> ALL.stream().filter(look -> look.name.equals(name)).findFirst()
			.map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown suit: " + name)), SuitLook::getSerializedName);

	private final String name;
	private final Block block;
	private final ModelLayerLocation layer;
	private final LayerFactory shape;
	private final Function<ModelPart, SuitModel> factory;
	private final Identifier texture;

	/** Of the power bar. */
	private final int frame;
	private final int fill;

	public interface LayerFactory {
		LayerDefinition create();
	}

	private SuitLook(final String name, final Block block, final ModelLayerLocation layer, final LayerFactory shape, final Function<ModelPart, SuitModel> factory,
			final Identifier texture, final int frame, final int fill) {
		this.name = name;
		this.block = block;
		this.layer = layer;
		this.shape = shape;
		this.factory = factory;
		this.texture = texture;
		this.frame = frame;
		this.fill = fill;
	}

	public static SuitLook add(final String name, final Block block, final ModelLayerLocation layer, final LayerFactory shape,
			final Function<ModelPart, SuitModel> factory, final Identifier texture, final int frame, final int fill) {
		final SuitLook look = new SuitLook(name, block, layer, shape, factory, texture, frame, fill);
		ALL.add(look);
		return look;
	}

	static List<SuitLook> values() {
		return Collections.unmodifiableList(ALL);
	}

	static SuitLook of(final Block block) {
		for (final SuitLook look : values()) {
			if (look.block == block) {
				return look;
			}
		}
		return COPPER;
	}

	static SuitLook of(final ItemStack armor) {
		return armor.getItem() instanceof BlockItem item ? of(item.getBlock()) : COPPER;
	}

	public String getSerializedName() {
		return this.name;
	}

	Block block() {
		return this.block;
	}

	ModelLayerLocation layer() {
		return this.layer;
	}

	LayerDefinition shape() {
		return this.shape.create();
	}

	SuitModel bake(final EntityModelSet models) {
		return this.factory.apply(models.bakeLayer(this.layer));
	}

	Identifier texture() {
		return this.texture;
	}

	int frame() {
		return this.frame;
	}

	int fill() {
		return this.fill;
	}

	void submit(final SuitModel model, final HumanoidRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords,
			final int overlayCoords, final int outlineColor) {
		collector.submitModel(model, state, poseStack, this.texture, lightCoords, overlayCoords, outlineColor);
	}

	void submitArm(final ModelPart arm, final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords) {
		collector.submitModelPart(arm, poseStack, RenderTypes.entityCutout(this.texture), lightCoords, OverlayTexture.NO_OVERLAY, null);
	}
}
