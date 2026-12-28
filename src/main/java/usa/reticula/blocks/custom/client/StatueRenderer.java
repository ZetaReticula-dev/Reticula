package usa.reticula.blocks.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.StatueBlock;
import usa.reticula.blocks.custom.StatueBlockEntity;

/**
 * Renders a {@link StatueBlockEntity} with the exact {@link PlayerModel} vanilla players use, textured with
 * whichever skin {@link PlayerSkinRenderCache} resolves for the stored profile - the same cache/lookup vanilla's
 * skull block entity renderer uses for player heads, so a wrong/missing profile falls back to the default Steve
 * skin instead of erroring. The feet-to-head transform below (scale, flip, translate) matches vanilla's own
 * player entity renderer exactly, so the statue is the same size and proportions as an actual player standing
 * on the lower half's block - the model is simply tall enough to reach up into the upper half, which otherwise
 * has no visuals of its own.
 */
public class StatueRenderer implements BlockEntityRenderer<StatueBlockEntity, StatueRenderState> {
	private final PlayerSkinRenderCache playerSkinRenderCache;
	private final PlayerModel wideModel;
	private final PlayerModel slimModel;
	private final AvatarRenderState poseState = new AvatarRenderState();

	public StatueRenderer(final BlockEntityRendererProvider.Context context) {
		this.playerSkinRenderCache = context.playerSkinRenderCache();
		this.wideModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER), false);
		this.slimModel = new PlayerModel(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
	}

	@Override
	public StatueRenderState createRenderState() {
		return new StatueRenderState();
	}

	@Override
	public void extractRenderState(
			final StatueBlockEntity blockEntity,
			final StatueRenderState state,
			final float partialTicks,
			final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		BlockState blockState = blockEntity.getLevel() != null ? blockEntity.getBlockState() : ReticulaBlocks.STATUE.defaultBlockState();
		state.facing = blockState.hasProperty(StatueBlock.FACING) ? blockState.getValue(StatueBlock.FACING) : Direction.NORTH;

		ResolvableProfile profile = blockEntity.getOwnerProfile();
		if (profile != null) {
			PlayerSkinRenderCache.RenderInfo renderInfo = this.playerSkinRenderCache.getOrDefault(profile);
			state.renderType = renderInfo.renderType();
			state.modelType = renderInfo.playerSkin().model();
		} else {
			state.renderType = PlayerSkinRenderCache.DEFAULT_PLAYER_SKIN_RENDER_TYPE;
			state.modelType = PlayerModelType.WIDE;
		}
	}

	@Override
	public void submit(final StatueRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		PlayerModel model = state.modelType == PlayerModelType.SLIM ? this.slimModel : this.wideModel;

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.0F, 0.5F);
		poseStack.mulPose(new Matrix4f().rotation(Axis.YP.rotationDegrees(180.0F - state.facing.toYRot())));
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.scale(0.9375F, 0.9375F, 0.9375F);
		poseStack.translate(0.0F, -1.501F, 0.0F);
		submitNodeCollector.submitModel(model, this.poseState, poseStack, state.renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		if (state.breakProgress != null) {
			submitNodeCollector.order(1)
					.submitCrumblingOverlay(model, this.poseState, poseStack, state.renderType, state.lightCoords, OverlayTexture.NO_OVERLAY, 0, state.breakProgress);
		}
		poseStack.popPose();
	}
}
