package usa.reticula.blocks.custom.power_armor.client;

import java.util.HashMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.power_armor.PowerArmorBlock;
import usa.reticula.blocks.custom.power_armor.PowerArmorBlockEntity;

/** Armor that nobody is wearing. On a moving ship it's drawn by {@link PowerArmorSpecialRenderer} instead. */
final class PowerArmorBlockRenderer implements BlockEntityRenderer<PowerArmorBlockEntity, PowerArmorBlockRenderer.State> {
	private final Map<SuitLook, SuitModel> models = new HashMap<>();

	PowerArmorBlockRenderer(final BlockEntityRendererProvider.Context context) {
		for (final SuitLook look : SuitLook.values()) {
			this.models.put(look, look.bake(context.entityModelSet()));
		}
	}

	static final class State extends BlockEntityRenderState {
		private SuitLook look = SuitLook.COPPER;
		private Direction facing = Direction.NORTH;
		private HumanoidRenderState armor = new HumanoidRenderState();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final PowerArmorBlockEntity armor, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(armor, state, partialTicks, camera, breaking);
		state.look = SuitLook.of(armor.getBlockState().getBlock());
		state.facing = armor.getBlockState().getValue(PowerArmorBlock.FACING);
		state.armor = SuitModel.standingState(armor.openness(partialTicks));
		// Someone who has just got out still has their eyes in the helmet, and would see nothing but its lining.
		state.armor.setData(SuitModel.HEADLESS, BlockPos.containing(camera).equals(armor.getBlockPos().above()));
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		poseStack.pushPose();
		SuitModel.moveTo(poseStack, state.facing);
		final SuitModel model = this.models.get(state.look);
		state.look.submit(model, state.armor, poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		if (state.breakProgress != null) {
			collector.order(1).submitCrumblingOverlay(model, state.armor, poseStack, model.renderType(state.look.texture()), state.lightCoords,
					OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
		}
		poseStack.popPose();
	}
}
