package usa.reticula.blocks.custom.fluid_tank.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.fluid_tank.FluidTankBlockEntity;

/**
 * The fluid in a whole tank, drawn once by its controller as a box just inside the copper, between the 4 px floor and
 * ceiling. Any fluid works: sprite and tint come from its registered fluid model.
 *
 * <p>Unlike {@code MoltenGeometry} (full bright, both sides of every face) this is lit by the world and only draws the
 * outward faces: water is see-through, and a second copy of each face would blend twice.
 */
public class FluidTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity, FluidTankRenderState> {
	private static final RenderType RENDER_TYPE = RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
	private static final float CAP = 4.0F / 16.0F;
	private static final float WALL = 1.125F / 16.0F;
	private static final float LEAST_DEPTH = 1.0F / 16.0F;

	public FluidTankRenderer(final BlockEntityRendererProvider.Context context) {
	}

	@Override
	public FluidTankRenderState createRenderState() {
		return new FluidTankRenderState();
	}

	@Override
	public void extractRenderState(final FluidTankBlockEntity tank, final FluidTankRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(tank, state, partialTicks, cameraPosition, breakProgress);
		state.sprite = null;
		final FluidVariant fluid = tank.fluidStorage().getResource();
		if (fluid.isBlank() || !tank.hasWindows() || !tank.isController()) {
			return;
		}
		state.sprite = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState()).stillMaterial().sprite();
		state.color = 0xFF000000 | FluidVariantRendering.getColor(fluid, tank.getLevel() instanceof final BlockAndTintGetter level ? level : null, tank.getBlockPos());
		state.light = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, FluidVariantAttributes.getLuminance(fluid));
		state.width = tank.width();
		state.height = tank.height();
		state.level = tank.shownLevel(partialTicks);
	}

	@Override
	public void submit(final FluidTankRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		final TextureAtlasSprite sprite = state.sprite;
		if (sprite == null || state.level <= 0.0F) {
			return;
		}
		final int color = state.color;
		final int light = state.light;
		final float min = WALL;
		final float max = state.width - WALL;
		final float bottom = CAP;
		final float top = CAP + LEAST_DEPTH + (state.height - 2 * CAP - LEAST_DEPTH) * Math.clamp(state.level, 0.0F, 1.0F);
		collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
			for (float a = min; a < max; a = nextBlock(a)) {
				final float a1 = Math.min(max, nextBlock(a));
				for (float b = min; b < max; b = nextBlock(b)) {
					top(pose, buffer, sprite, a, a1, b, Math.min(max, nextBlock(b)), top, color, light);
				}
				for (float y = bottom; y < top; y = nextBlock(y)) {
					sides(pose, buffer, sprite, a, a1, y, Math.min(top, nextBlock(y)), min, max, color, light);
				}
			}
		});
	}

	private static float nextBlock(final float value) {
		return Mth.floor(value) + 1.0F;
	}

	private static void top(final PoseStack.Pose pose, final VertexConsumer buffer, final TextureAtlasSprite sprite, final float x0, final float x1,
			final float z0, final float z1, final float y, final int color, final int light) {
		final float u0 = sprite.getU(x0 - Mth.floor(x0));
		final float u1 = sprite.getU(x1 - Mth.floor(x0));
		final float v0 = sprite.getV(z0 - Mth.floor(z0));
		final float v1 = sprite.getV(z1 - Mth.floor(z0));
		vertex(pose, buffer, x0, y, z0, u0, v0, 0.0F, 1.0F, 0.0F, color, light);
		vertex(pose, buffer, x0, y, z1, u0, v1, 0.0F, 1.0F, 0.0F, color, light);
		vertex(pose, buffer, x1, y, z1, u1, v1, 0.0F, 1.0F, 0.0F, color, light);
		vertex(pose, buffer, x1, y, z0, u1, v0, 0.0F, 1.0F, 0.0F, color, light);
	}

	/** One block-wide strip of all four sides; {@code a} runs along x for north and south, along z for east and west. */
	private static void sides(final PoseStack.Pose pose, final VertexConsumer buffer, final TextureAtlasSprite sprite, final float a0, final float a1,
			final float y0, final float y1, final float min, final float max, final int color, final int light) {
		final float u0 = sprite.getU(a0 - Mth.floor(a0));
		final float u1 = sprite.getU(a1 - Mth.floor(a0));
		// V grows downwards in the texture, so the upper edge takes the smaller V.
		final float v0 = sprite.getV(1.0F - (y1 - Mth.floor(y0)));
		final float v1 = sprite.getV(1.0F - (y0 - Mth.floor(y0)));

		vertex(pose, buffer, a1, y1, min, u1, v0, 0.0F, 0.0F, -1.0F, color, light);
		vertex(pose, buffer, a1, y0, min, u1, v1, 0.0F, 0.0F, -1.0F, color, light);
		vertex(pose, buffer, a0, y0, min, u0, v1, 0.0F, 0.0F, -1.0F, color, light);
		vertex(pose, buffer, a0, y1, min, u0, v0, 0.0F, 0.0F, -1.0F, color, light);

		vertex(pose, buffer, a0, y1, max, u0, v0, 0.0F, 0.0F, 1.0F, color, light);
		vertex(pose, buffer, a0, y0, max, u0, v1, 0.0F, 0.0F, 1.0F, color, light);
		vertex(pose, buffer, a1, y0, max, u1, v1, 0.0F, 0.0F, 1.0F, color, light);
		vertex(pose, buffer, a1, y1, max, u1, v0, 0.0F, 0.0F, 1.0F, color, light);

		vertex(pose, buffer, min, y1, a0, u0, v0, -1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, min, y0, a0, u0, v1, -1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, min, y0, a1, u1, v1, -1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, min, y1, a1, u1, v0, -1.0F, 0.0F, 0.0F, color, light);

		vertex(pose, buffer, max, y1, a1, u1, v0, 1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, max, y0, a1, u1, v1, 1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, max, y0, a0, u0, v1, 1.0F, 0.0F, 0.0F, color, light);
		vertex(pose, buffer, max, y1, a0, u0, v0, 1.0F, 0.0F, 0.0F, color, light);
	}

	private static void vertex(final PoseStack.Pose pose, final VertexConsumer buffer, final float x, final float y, final float z, final float u,
			final float v, final float nx, final float ny, final float nz, final int color, final int light) {
		buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
	}

	/** The box reaches up to 3 blocks sideways and 32 up from the controller, which may itself be out of view. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}
}
