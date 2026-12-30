package usa.reticula.blocks.custom.smelting.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.smelting.CastingBlockEntity;
import usa.reticula.blocks.custom.smelting.CastingChannelBlockEntity;
import usa.reticula.blocks.custom.smelting.FaucetBlock;
import usa.reticula.blocks.custom.smelting.FaucetBlockEntity;
import usa.reticula.blocks.custom.smelting.MoltenMetal;

/**
 * The stream while pouring, laid out on the faucet model (facing north: a 4-wide channel x 6-10 whose floor tops out at
 * y 6, open end at z 10). Metal runs along the channel 2 pixels deep, carries on 2 pixels past the spout, and falls from
 * there as a 4x2 column that stops at the metal's surface in the casting block below: the top of the mold's hole on a
 * table, the current fill level in a basin, the metal running through a casting channel.
 */
public class FaucetRenderer implements BlockEntityRenderer<FaucetBlockEntity, FaucetRenderState> {
	private static final float PX = 1.0F / 16.0F;

	private final SpriteGetter sprites;

	public FaucetRenderer(final BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
	}

	@Override
	public FaucetRenderState createRenderState() {
		return new FaucetRenderState();
	}

	@Override
	public void extractRenderState(final FaucetBlockEntity blockEntity, final FaucetRenderState state, final float partialTicks, final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		state.facing = blockEntity.getBlockState().getValue(FaucetBlock.FACING);
		state.metal = blockEntity.pouring();
		state.streamBottom = surfaceBelow(blockEntity.getLevel() == null ? null : blockEntity.getLevel().getBlockEntity(blockEntity.getBlockPos().below()));
	}

	/** Where a stream falling into the block below ends, in pixels from the pouring block's own floor. */
	static float surfaceBelow(final @Nullable BlockEntity below) {
		if (below instanceof final CastingBlockEntity casting) {
			// The same surfaces CastingRenderer draws: basin metal from 4 to 15 px, a table pour from 14 to 15 px.
			return (casting.isBasin() ? 4.0F + 11.0F * casting.fillFraction() : 14.0F + casting.fillFraction()) - 16.0F;
		}
		return below instanceof CastingChannelBlockEntity ? CastingChannelRenderer.SURFACE - 16.0F : -12.0F;
	}

	@Override
	public void submit(final FaucetRenderState state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		final MoltenMetal metal = state.metal;
		if (metal == null) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.0F, 0.5F);
		// The block model is rotated by (facing + 180) clockwise; PoseStack Y rotation is counter-clockwise.
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-(state.facing.toYRot() + 180.0F))));
		poseStack.translate(-0.5F, 0.0F, -0.5F);
		MoltenGeometry.box(collector, poseStack, this.sprites, metal, 6 * PX, 6 * PX, 10 * PX, 10 * PX, 8 * PX, 16 * PX, true);
		MoltenGeometry.box(collector, poseStack, this.sprites, metal, 6 * PX, state.streamBottom * PX, 8 * PX, 10 * PX, 8 * PX, 10 * PX, true);
		poseStack.popPose();
	}
}
