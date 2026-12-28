package usa.reticula.blocks.custom.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.StoveBlock;
import usa.reticula.blocks.custom.StoveBlockEntity;

public class StoveRenderer implements BlockEntityRenderer<StoveBlockEntity, StoveRenderState> {
	private final ItemModelResolver itemModelResolver;

	public StoveRenderer(final BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public StoveRenderState createRenderState() {
		return new StoveRenderState();
	}

	@Override
	public void extractRenderState(
			final StoveBlockEntity blockEntity,
			final StoveRenderState state,
			final float partialTicks,
			final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.facing = blockEntity.getBlockState().getValue(StoveBlock.FACING);
		int seed = (int) blockEntity.getBlockPos().asLong();
		state.items = new ArrayList<>();

		for (int slot = 0; slot < blockEntity.getItems().size(); slot++) {
			ItemStackRenderState itemState = new ItemStackRenderState();
			this.itemModelResolver.updateForTopItem(itemState, blockEntity.getItems().get(slot), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed + slot);
			state.items.add(itemState);
		}
	}

	@Override
	public void submit(final StoveRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		List<ItemStackRenderState> items = state.items;

		for (int slot = 0; slot < items.size(); slot++) {
			ItemStackRenderState itemState = items.get(slot);
			if (!itemState.isEmpty()) {
				float localX = StoveBlockEntity.getSlotLocalX(slot);
				float localZ = StoveBlockEntity.getSlotLocalZ(slot);

				poseStack.pushPose();
				poseStack.translate(0.5F, 1.0F, 0.5F);
				poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.facing.toYRot())));
				poseStack.translate(localX, 0.0F, localZ);
				poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-90.0F)));
				poseStack.scale(0.375F, 0.375F, 0.375F);
				itemState.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
				poseStack.popPose();
			}
		}
	}
}
