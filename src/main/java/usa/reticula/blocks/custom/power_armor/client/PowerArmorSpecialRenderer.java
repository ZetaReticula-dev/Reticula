package usa.reticula.blocks.custom.power_armor.client;

import java.util.function.Consumer;

import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

/** The armor wherever there's no block entity to ask how far it's open: as an item, and on a moving ship. */
final class PowerArmorSpecialRenderer implements NoDataSpecialModelRenderer {
	private final SuitLook look;
	private final SuitModel model;
	private final HumanoidRenderState state;

	private PowerArmorSpecialRenderer(final SuitLook look, final SuitModel model, final float openness) {
		this.look = look;
		this.model = model;
		this.state = SuitModel.standingState(openness);
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final int overlayCoords, final boolean hasFoil,
			final int outlineColor) {
		this.look.submit(this.model, this.state, poseStack, collector, lightCoords, overlayCoords, outlineColor);
	}

	@Override
	public void getExtents(final Consumer<Vector3fc> output) {
		this.model.setupAnim(this.state);
		this.model.root().getExtentsForGui(new PoseStack(), output);
	}

	record Unbaked(SuitLook look, float openness) implements NoDataSpecialModelRenderer.Unbaked {
		static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				SuitLook.CODEC.optionalFieldOf("suit", SuitLook.COPPER).forGetter(Unbaked::look),
				Codec.floatRange(0.0F, 1.0F).optionalFieldOf("openness", 0.0F).forGetter(Unbaked::openness)).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public PowerArmorSpecialRenderer bake(final SpecialModelRenderer.BakingContext context) {
			return new PowerArmorSpecialRenderer(this.look, this.look.bake(context.entityModelSet()), this.openness);
		}
	}
}
