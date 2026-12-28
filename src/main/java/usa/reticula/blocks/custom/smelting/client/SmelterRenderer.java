package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.MoltenMetal;
import usa.reticula.blocks.custom.smelting.MoltenTank;
import usa.reticula.blocks.custom.smelting.SmelterControlBlockEntity;

/**
 * Draws all of the smelter's molten metal as layers filling the interior from the floor up, stacked in pour order
 * (first-poured metal lowest). A full smelter's surface sits at lava's height, not the ceiling
 * ({@link SmelterControlBlockEntity#heightScale}). The metal is never a fluid block, only the control block's saved tank, so it can't be
 * scooped out. Rendered from the control block, so it must render off-screen - the interior can be in view while the
 * control block isn't.
 */
public class SmelterRenderer implements BlockEntityRenderer<SmelterControlBlockEntity, SmelterRenderState> {
	private final SpriteGetter sprites;

	public SmelterRenderer(final BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
	}

	@Override
	public SmelterRenderState createRenderState() {
		return new SmelterRenderState();
	}

	@Override
	public void extractRenderState(final SmelterControlBlockEntity blockEntity, final SmelterRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.layers.clear();
		final BlockPos min = blockEntity.interiorMin();
		final BlockPos max = blockEntity.interiorMax();
		if (min == null || max == null) {
			return;
		}
		final BlockPos origin = blockEntity.getBlockPos();
		final float x0 = min.getX() - origin.getX();
		final float z0 = min.getZ() - origin.getZ();
		final float x1 = max.getX() + 1 - origin.getX();
		final float z1 = max.getZ() + 1 - origin.getZ();
		final float top = max.getY() + 1 - origin.getY();
		final int area = (max.getX() - min.getX() + 1) * (max.getZ() - min.getZ() + 1);
		float y = min.getY() - origin.getY();
		final float scale = SmelterControlBlockEntity.heightScale(max.getY() - min.getY() + 1);
		for (final MoltenTank.Entry entry : blockEntity.tank().entries()) {
			final float height = scale * entry.amount() / (area * MoltenMetal.BLOCK);
			final float next = Math.min(top, y + height);
			if (next > y) {
				state.layers.add(new SmelterRenderState.Layer(x0, y, z0, x1, next, z1, entry.metal()));
			}
			y = next;
		}
	}

	@Override
	public void submit(final SmelterRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		for (final SmelterRenderState.Layer layer : state.layers) {
			MoltenGeometry.box(collector, poseStack, this.sprites, layer.metal(), layer.x0(), layer.y0(), layer.z0(), layer.x1(), layer.y1(), layer.z1(), true);
		}
	}

	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}
}
