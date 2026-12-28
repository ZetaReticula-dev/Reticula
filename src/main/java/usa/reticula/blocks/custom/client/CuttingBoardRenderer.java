package usa.reticula.blocks.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.cutting.CuttingBoardBlock;
import usa.reticula.blocks.custom.cutting.CuttingBoardBlockEntity;

/**
 * Draws the item on a cutting board the way Farmer's Delight does: flat items lie on the board, turned with it; block
 * items sit upright and smaller on top. Flat items use no display transform for the same reason as
 * {@code CastingRenderer}: FIXED's item-frame spin would show them mirrored once laid down.
 */
public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity, CuttingBoardRenderState> {
	private static final float PX = 1.0F / 16.0F;

	private final ItemModelResolver itemModelResolver;

	public CuttingBoardRenderer(final BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public CuttingBoardRenderState createRenderState() {
		return new CuttingBoardRenderState();
	}

	@Override
	public void extractRenderState(final CuttingBoardBlockEntity blockEntity, final CuttingBoardRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		final int seed = (int) blockEntity.getBlockPos().asLong();
		this.itemModelResolver.updateForTopItem(state.item, blockEntity.item(), ItemDisplayContext.NONE, blockEntity.getLevel(), null, seed);
		// Go by the model, not BlockItem: snapnuts, seeds and the like place blocks but have flat icons.
		state.block = state.item.usesBlockLight();
		if (state.block) {
			this.itemModelResolver.updateForTopItem(state.item, blockEntity.item(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed);
		}
		state.yRot = -blockEntity.getBlockState().getValue(CuttingBoardBlock.FACING).toYRot();
	}

	@Override
	public void submit(final CuttingBoardRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (state.item.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(state.yRot)));
		if (state.block) {
			poseStack.translate(0.0F, PX + 0.15F, 0.0F);
			poseStack.scale(0.6F, 0.6F, 0.6F);
		} else {
			poseStack.translate(0.0F, PX + PX / 2.0F, 0.0F);
			poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-90.0F)));
			poseStack.scale(0.6F, 0.6F, 1.0F);
		}
		state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
