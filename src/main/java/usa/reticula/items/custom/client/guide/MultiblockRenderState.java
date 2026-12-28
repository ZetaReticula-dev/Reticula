package usa.reticula.items.custom.client.guide;

import java.util.List;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;

import org.jspecify.annotations.Nullable;

/**
 * What {@link MultiblockPictureRenderer} draws for one multiblock page this frame: the blocks to show (already filtered to the
 * selected layer), the view angles, and the structure's centre in block units. {@code scale} is GUI pixels per block.
 */
public record MultiblockRenderState(List<GuideMultiblock.Placed> blocks, float centerX, float centerY, float centerZ, float yaw, float pitch,
		int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
		implements PictureInPictureRenderState {
	public MultiblockRenderState(final List<GuideMultiblock.Placed> blocks, final float centerX, final float centerY, final float centerZ, final float yaw,
			final float pitch, final int x0, final int y0, final int x1, final int y1, final float scale) {
		this(blocks, centerX, centerY, centerZ, yaw, pitch, x0, y0, x1, y1, scale, null, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, null));
	}
}
