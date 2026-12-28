package usa.reticula.entities.custom.client;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;

import usa.reticula.entities.custom.IceChunk;

/**
 * Copy of vanilla's {@code FallingBlockRenderer}, drawing {@link IceChunk#BLOCK} once per block of the chunk's 2x2x2
 * shape instead of once: two L-shaped layers, the top one turned the opposite way so the stack has no flat side.
 */
public class IceChunkRenderer extends EntityRenderer<IceChunk, FallingBlockRenderState> {
	private static final List<BlockPos> SHAPE = List.of(
			new BlockPos(0, 0, 0), new BlockPos(1, 0, 0), new BlockPos(1, 0, 1),
			new BlockPos(0, 1, 0), new BlockPos(0, 1, 1), new BlockPos(1, 1, 1));

	public IceChunkRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 1.0F;
	}

	@Override
	public void submit(final FallingBlockRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector,
			final CameraRenderState camera) {
		for (final BlockPos offset : SHAPE) {
			poseStack.pushPose();
			poseStack.translate(offset.getX() - 1.0, offset.getY(), offset.getZ() - 1.0);
			submitNodeCollector.submitMovingBlock(poseStack, state.movingBlockRenderState, state.outlineColor);
			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	@Override
	public FallingBlockRenderState createRenderState() {
		return new FallingBlockRenderState();
	}

	@Override
	public void extractRenderState(final IceChunk entity, final FallingBlockRenderState state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		final BlockPos pos = BlockPos.containing(entity.getX(), entity.getBoundingBox().maxY, entity.getZ());
		state.movingBlockRenderState.randomSeedPos = BlockPos.ZERO;
		state.movingBlockRenderState.blockPos = pos;
		state.movingBlockRenderState.blockState = IceChunk.BLOCK;
		if (entity.level() instanceof ClientLevel clientLevel) {
			state.movingBlockRenderState.biome = clientLevel.getBiome(pos);
			state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
			state.movingBlockRenderState.lightEngine = clientLevel.getLightEngine();
		}
	}
}
