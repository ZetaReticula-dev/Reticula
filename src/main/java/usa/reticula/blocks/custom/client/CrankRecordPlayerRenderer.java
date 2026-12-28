package usa.reticula.blocks.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.custom.CrankRecordPlayerBlock;
import usa.reticula.blocks.custom.CrankRecordPlayerBlockEntity;

/**
 * Lays the inserted disc's own item model flat on the platter (same flat-item approach as {@link StoveRenderer}) and
 * turns it and the crank ({@link CrankRecordPlayerCrankModel}) with the song's position, so both stop exactly when the
 * song pauses.
 */
public class CrankRecordPlayerRenderer implements BlockEntityRenderer<CrankRecordPlayerBlockEntity, CrankRecordPlayerRenderState> {
	/** 180 degrees a second is 30 rpm, close to an LP's 33 1/3. */
	private static final float DISC_DEGREES_PER_TICK = 9.0F;
	/** One full turn a second - a comfortable hand-cranking pace. */
	private static final float CRANK_DEGREES_PER_TICK = 18.0F;
	/**
	 * A FIXED item model is a full block wide and music disc sprites are 15px of that, so 0.6 makes the disc ~9px
	 * across, inside the 10px platter. Item models are 1px thick, centered on their own plane, hence 8.4 rather than
	 * flush on the platter's y=8 top - so the disc's underside doesn't sink into the felt.
	 */
	private static final float DISC_SCALE = 0.6F;
	private static final float DISC_HEIGHT = 8.4F / 16.0F;
	private static final SpriteId METAL_SPRITE = Sheets.BLOCKS_MAPPER.apply(Identifier.withDefaultNamespace("iron_block"));
	private static final SpriteId HANDLE_SPRITE = Sheets.BLOCKS_MAPPER.apply(Identifier.withDefaultNamespace("dark_oak_planks"));

	private final ItemModelResolver itemModelResolver;
	private final SpriteGetter sprites;
	private final CrankRecordPlayerCrankModel crankMetal;
	private final CrankRecordPlayerCrankModel crankHandle;

	public CrankRecordPlayerRenderer(final BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
		this.sprites = context.sprites();
		this.crankMetal = new CrankRecordPlayerCrankModel(context.bakeLayer(CrankRecordPlayerCrankModel.METAL_LAYER));
		this.crankHandle = new CrankRecordPlayerCrankModel(context.bakeLayer(CrankRecordPlayerCrankModel.HANDLE_LAYER));
	}

	@Override
	public CrankRecordPlayerRenderState createRenderState() {
		return new CrankRecordPlayerRenderState();
	}

	@Override
	public void extractRenderState(
			final CrankRecordPlayerBlockEntity blockEntity,
			final CrankRecordPlayerRenderState state,
			final float partialTicks,
			final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		this.itemModelResolver.updateForTopItem(
				state.disc, blockEntity.getTheItem(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());
		state.facing = blockEntity.getBlockState().getValue(CrankRecordPlayerBlock.FACING);
		boolean playing = blockEntity.getBlockState().getValue(CrankRecordPlayerBlock.PLAYING);
		float ticks = blockEntity.getTicksPlayed() + (playing ? partialTicks : 0.0F);
		state.discAngle = (ticks * DISC_DEGREES_PER_TICK) % 360.0F;
		state.crankAngle = (ticks * CRANK_DEGREES_PER_TICK) % 360.0F;
	}

	@Override
	public void submit(final CrankRecordPlayerRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		poseStack.pushPose();
		// Same turn the blockstate applies to the block model (north = 0, then clockwise from above), so the crank
		// stays on the cabinet's side. toYRot() counts from south, and a positive Y rotation is counter-clockwise.
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(180.0F - state.facing.toYRot())));
		poseStack.translate(-0.5F, 0.0F, -0.5F);
		Float crankRadians = (float) Math.toRadians(-state.crankAngle);
		this.crankMetal.setupAnim(crankRadians);
		submitNodeCollector.submitModel(this.crankMetal, crankRadians, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, METAL_SPRITE, this.sprites, 0);
		this.crankHandle.setupAnim(crankRadians);
		submitNodeCollector.submitModel(this.crankHandle, crankRadians, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, HANDLE_SPRITE, this.sprites, 0);
		poseStack.popPose();

		if (state.disc.isEmpty()) {
			return;
		}

		poseStack.pushPose();
		poseStack.translate(0.5F, DISC_HEIGHT, 0.5F);
		// Clockwise seen from above, like a real turntable.
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(-state.discAngle)));
		poseStack.mulPose(new Matrix4f().rotation(Axis.XP.rotationDegrees(-90.0F)));
		poseStack.scale(DISC_SCALE, DISC_SCALE, DISC_SCALE);
		state.disc.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		poseStack.popPose();
	}
}
