package usa.reticula.blocks.custom.enchanting.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.object.book.BookModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.renderer.blockentity.state.EnchantTableRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.util.Mth;

import usa.reticula.Reticula;

/**
 * Vanilla's {@link EnchantTableRenderer} with the infuser's own book texture. {@link #submit} is copied from vanilla because
 * the texture is a constant there. The sprite is added to the blocks atlas in {@code assets/minecraft/atlases/blocks.json},
 * which is also what animates it.
 */
public class EnchantingInfuserRenderer extends EnchantTableRenderer {
	private static final SpriteId INFUSER_BOOK_TEXTURE =
			Sheets.BLOCK_ENTITIES_MAPPER.apply(Reticula.id("enchantment/enchanting_infuser_book"));
	private final SpriteGetter sprites;
	private final BookModel bookModel;

	public EnchantingInfuserRenderer(final BlockEntityRendererProvider.Context context) {
		super(context);
		this.sprites = context.sprites();
		this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
	}

	@Override
	public void submit(final EnchantTableRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector,
			final CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.75F, 0.5F);
		poseStack.translate(0.0F, 0.1F + Mth.sin(state.time * 0.1F) * 0.01F, 0.0F);
		poseStack.rotate(Axis.YP, -state.yRot);
		poseStack.rotateDegrees(Axis.ZP, 80.0F);
		final float flip1 = Mth.frac(state.flip + 0.25F) * 1.6F - 0.3F;
		final float flip2 = Mth.frac(state.flip + 0.75F) * 1.6F - 0.3F;
		final BookModel.State bookState =
				BookModel.State.forAnimation(state.time, Math.clamp(flip1, 0.0F, 1.0F), Math.clamp(flip2, 0.0F, 1.0F), state.open);
		submitNodeCollector.submitModel(this.bookModel, bookState, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1,
				INFUSER_BOOK_TEXTURE, this.sprites, 0);
		if (state.breakProgress != null) {
			submitNodeCollector.order(1).submitCrumblingOverlay(this.bookModel, bookState, poseStack,
					INFUSER_BOOK_TEXTURE.renderType(this.bookModel.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1,
					state.breakProgress);
		}

		poseStack.popPose();
	}
}
