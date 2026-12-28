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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.CraftingBenchBlockEntity;

/**
 * Draws each crafting-grid item small on the bench top, in the same 3x3 layout as the grid. Flat items lie down and block
 * items stand up, like {@code CuttingBoardRenderer} (flat items use no display transform so they aren't mirrored).
 */
public class CraftingBenchRenderer implements BlockEntityRenderer<CraftingBenchBlockEntity, CraftingBenchRenderState> {
	private static final float SPACING = 0.27F;
	private static final float TOP = 1.0F;

	private final ItemModelResolver itemModelResolver;

	public CraftingBenchRenderer(final BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public CraftingBenchRenderState createRenderState() {
		return new CraftingBenchRenderState();
	}

	@Override
	public void extractRenderState(final CraftingBenchBlockEntity blockEntity, final CraftingBenchRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		for (int i = 0; i < CraftingBenchBlockEntity.SIZE; i++) {
			final ItemStack stack = blockEntity.items().get(i);
			final int seed = (int) blockEntity.getBlockPos().asLong() + i;
			this.itemModelResolver.updateForTopItem(state.items[i], stack, ItemDisplayContext.NONE, blockEntity.getLevel(), null, seed);
			state.block[i] = state.items[i].usesBlockLight();
			if (state.block[i]) {
				this.itemModelResolver.updateForTopItem(state.items[i], stack, ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seed);
			}
		}
	}

	@Override
	public void submit(final CraftingBenchRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		for (int i = 0; i < CraftingBenchBlockEntity.SIZE; i++) {
			if (state.items[i].isEmpty()) {
				continue;
			}
			poseStack.pushPose();
			poseStack.translate(0.5F + (i % 3 - 1) * SPACING, TOP, 0.5F + (i / 3 - 1) * SPACING);
			if (state.block[i]) {
				poseStack.translate(0.0F, 0.1F, 0.0F);
				poseStack.scale(0.25F, 0.25F, 0.25F);
			} else {
				poseStack.translate(0.0F, 0.01F, 0.0F);
				poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-90.0F)));
				poseStack.scale(0.25F, 0.25F, 0.25F);
			}
			state.items[i].submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
}
