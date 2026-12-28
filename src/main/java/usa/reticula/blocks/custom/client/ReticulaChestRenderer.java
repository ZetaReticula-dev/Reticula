package usa.reticula.blocks.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.ReticulaChestBlock;
import usa.reticula.blocks.custom.ReticulaChestBlockEntity;

/**
 * Copied from vanilla's {@link ChestRenderer}, with one change: the sprite is looked up from
 * {@link ReticulaChestBlock#getChestTextureName()} instead of always being vanilla's hardcoded "normal" texture.
 * This is what lets each wood type (or a resource pack) supply its own
 * {@code assets/reticula/textures/entity/chest/<name>[_left|_right].png}.
 */
public class ReticulaChestRenderer implements BlockEntityRenderer<ReticulaChestBlockEntity, ReticulaChestRenderState> {
	private final SpriteGetter sprites;
	private final MultiblockChestResources<ChestModel> models;

	public ReticulaChestRenderer(final BlockEntityRendererProvider.Context context) {
		this.sprites = context.sprites();
		this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
	}

	@Override
	public ReticulaChestRenderState createRenderState() {
		return new ReticulaChestRenderState();
	}

	@Override
	public void extractRenderState(
			final ReticulaChestBlockEntity blockEntity,
			final ReticulaChestRenderState state,
			final float partialTicks,
			final Vec3 cameraPosition,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
		boolean hasLevel = blockEntity.getLevel() != null;
		BlockState blockState = hasLevel ? blockEntity.getBlockState()
				: ReticulaBlocks.OAK_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
		state.type = blockState.hasProperty(ChestBlock.TYPE) ? blockState.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
		state.facing = blockState.getValue(ChestBlock.FACING);
		state.texture = textureFor(blockState, state.type);

		DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> combineResult;
		if (hasLevel && blockState.getBlock() instanceof ChestBlock chestBlock) {
			combineResult = chestBlock.combine(blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
		} else {
			combineResult = DoubleBlockCombiner.Combiner::acceptNone;
		}

		state.open = combineResult.apply(ChestBlock.opennessCombiner(blockEntity)).get(partialTicks);
		if (state.type != ChestType.SINGLE) {
			state.lightCoords = combineResult.apply(new BrightnessCombiner<>()).applyAsInt(state.lightCoords);
		}
	}

	private static Identifier textureFor(final BlockState blockState, final ChestType type) {
		String name = blockState.getBlock() instanceof ReticulaChestBlock reticulaChestBlock ? reticulaChestBlock.getChestTextureName() : "oak";
		String suffix = switch (type) {
			case SINGLE -> "";
			case LEFT -> "_left";
			case RIGHT -> "_right";
		};
		return Reticula.id(name + suffix);
	}

	@Override
	public void submit(final ReticulaChestRenderState state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
		float open = state.open;
		open = 1.0F - open;
		open = 1.0F - open * open * open;
		SpriteId spriteId = Sheets.CHEST_MAPPER.apply(state.texture);
		ChestModel model = this.models.select(state.type);
		submitNodeCollector.submitModel(model, open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0);
		if (state.breakProgress != null) {
			submitNodeCollector.order(1)
					.submitCrumblingOverlay(
							model, open, poseStack, spriteId.renderType(model.renderType()), state.lightCoords, OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
		}
		poseStack.popPose();
	}
}
