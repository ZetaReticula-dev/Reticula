package usa.reticula.items.custom.client.guide;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Draws a guide multiblock's real block models into the book, the way vanilla's {@code GuiBookModelRenderer} draws the
 * enchanting table book: rendered to its own texture at the screen's full resolution, so it stays sharp at every GUI scale.
 * Block models are resolved like a block display entity's ({@code DisplayRenderer.BlockDisplayRenderer}).
 */
public class MultiblockPictureRenderer extends PictureInPictureRenderer<MultiblockRenderState> {
	private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
	private static final int FULL_BRIGHT = 0xF000F0;

	private final BlockModelResolver resolver;
	private final BlockModelRenderState model = new BlockModelRenderState();

	public MultiblockPictureRenderer(final Minecraft minecraft) {
		this.resolver = new BlockModelResolver(minecraft.getModelManager());
	}

	@Override
	public Class<MultiblockRenderState> getRenderStateClass() {
		return MultiblockRenderState.class;
	}

	@Override
	protected void renderToTexture(final MultiblockRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ITEMS_3D);
		// The picture-in-picture pose is scaled (s, s, -s); a 180 degree turn about X makes it the GUI item renderer's (s, -s, s), so
		// pitch/yaw then work like a block item's "gui" display transform (30, 225, 0) and the lighting matches inventory blocks.
		poseStack.rotateDegrees(Axis.XP, 180.0F);
		poseStack.rotateDegrees(Axis.XP, state.pitch());
		poseStack.rotateDegrees(Axis.YP, state.yaw());
		poseStack.translate(-state.centerX(), -state.centerY(), -state.centerZ());
		for (final GuideMultiblock.Placed placed : state.blocks()) {
			poseStack.pushPose();
			poseStack.translate(placed.pos().getX(), placed.pos().getY(), placed.pos().getZ());
			this.resolver.update(this.model, placed.state(), CONTEXT);
			this.model.submit(poseStack, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	@Override
	protected float getTranslateY(final int height, final int guiScale) {
		return height / 2.0F;
	}

	@Override
	protected String getTextureLabel() {
		return "guide multiblock";
	}
}
