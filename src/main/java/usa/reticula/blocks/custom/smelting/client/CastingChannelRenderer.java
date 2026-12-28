package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.CastingBlockEntity;
import usa.reticula.blocks.custom.smelting.CastingChannelBlock;
import usa.reticula.blocks.custom.smelting.CastingChannelBlockEntity;
import usa.reticula.blocks.custom.smelting.MoltenMetal;

/**
 * Metal running through a casting channel: 2 pixels deep in the 4-wide gutter (floor at y 6), as in {@link FaucetRenderer},
 * and a 2x2 stream falling through the hole in the floor while the casting block below is still filling.
 */
public class CastingChannelRenderer implements BlockEntityRenderer<CastingChannelBlockEntity, CastingChannelRenderState> {
	private static final float PX = 1.0F / 16.0F;
	/** The metal's surface in the gutter, in pixels. */
	static final float SURFACE = 8.0F;

	private final SpriteGetter sprites;

	public CastingChannelRenderer(final BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
	}

	@Override
	public CastingChannelRenderState createRenderState() {
		return new CastingChannelRenderState();
	}

	@Override
	public void extractRenderState(final CastingChannelBlockEntity blockEntity, final CastingChannelRenderState state, final float partialTicks,
			final Vec3 cameraPosition, final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.metal = blockEntity.flowing();
		state.arms.clear();
		for (final Direction direction : Direction.Plane.HORIZONTAL) {
			if (CastingChannelBlock.connects(blockEntity.getBlockState(), direction)) {
				state.arms.add(direction);
			}
		}
		state.falling = false;
		if (state.metal != null && blockEntity.getLevel() != null && CastingChannelBlock.connects(blockEntity.getBlockState(), Direction.DOWN)) {
			final BlockEntity below = blockEntity.getLevel().getBlockEntity(blockEntity.getBlockPos().below());
			// A channel feeds several castings, so one that is already full or takes another metal gets no stream.
			state.falling = !(below instanceof final CastingBlockEntity casting) || casting.metal() == state.metal && casting.fillFraction() < 1.0F;
			state.streamBottom = FaucetRenderer.surfaceBelow(below);
		}
	}

	@Override
	public void submit(final CastingChannelRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		final MoltenMetal metal = state.metal;
		if (metal == null) {
			return;
		}
		this.pool(metal, poseStack, collector, 6.0F, 6.0F, 10.0F, 10.0F);
		for (final Direction arm : state.arms) {
			switch (arm) {
				case NORTH -> this.pool(metal, poseStack, collector, 6.0F, 0.0F, 10.0F, 6.0F);
				case SOUTH -> this.pool(metal, poseStack, collector, 6.0F, 10.0F, 10.0F, 16.0F);
				case WEST -> this.pool(metal, poseStack, collector, 0.0F, 6.0F, 6.0F, 10.0F);
				default -> this.pool(metal, poseStack, collector, 10.0F, 6.0F, 16.0F, 10.0F);
			}
		}
		if (state.falling) {
			MoltenGeometry.box(collector, poseStack, this.sprites, metal, 7 * PX, state.streamBottom * PX, 7 * PX, 9 * PX, 6 * PX, 9 * PX, true);
		}
	}

	/** Only the surface: the gutter's walls hide the sides. */
	private void pool(final MoltenMetal metal, final PoseStack poseStack, final SubmitNodeCollector collector, final float x0, final float z0, final float x1,
			final float z1) {
		MoltenGeometry.box(collector, poseStack, this.sprites, metal, x0 * PX, 6 * PX, z0 * PX, x1 * PX, SURFACE * PX, z1 * PX, false);
	}
}
