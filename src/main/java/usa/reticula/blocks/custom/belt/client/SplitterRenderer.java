package usa.reticula.blocks.custom.belt.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.belt.SplitterBlockEntity;

/** Shows the chosen item on top of a splitter. */
public final class SplitterRenderer implements BlockEntityRenderer<SplitterBlockEntity, SplitterRenderer.State> {
	private static final float SIZE = 0.5F;
	private static final float HEIGHT = 1.02F;

	private final ItemModelResolver items;

	public SplitterRenderer(final BlockEntityRendererProvider.Context context) {
		this.items = context.itemModelResolver();
	}

	/** What to draw this frame. */
	public static final class State extends BlockEntityRenderState {
		private final ItemStackRenderState chosen = new ItemStackRenderState();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final SplitterBlockEntity splitter, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(splitter, state, partialTicks, camera, breaking);
		state.chosen.clear();
		if (!splitter.chosen().isEmpty()) {
			this.items.updateForTopItem(state.chosen, splitter.chosen(), ItemDisplayContext.FIXED, splitter.getLevel(), null, (int) splitter.getBlockPos().asLong());
		}
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (!state.chosen.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.5F, HEIGHT, 0.5F);
			poseStack.rotateDegrees(Axis.XP, 90.0F);
			poseStack.scale(SIZE, SIZE, SIZE);
			state.chosen.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
}
