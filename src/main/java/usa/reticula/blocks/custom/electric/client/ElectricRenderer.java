package usa.reticula.blocks.custom.electric.client;

import java.util.Locale;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.SimpleUnbakedExtraModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.electric.ElectricBlockEntity;
import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.machine.WorkingBlock;

/**
 * Draws what moves in an electric machine while it works. The rest of the time the parts are in the block's own model instead.
 * Positions are in pixels, in a machine whose window is in the south.
 */
public final class ElectricRenderer implements BlockEntityRenderer<ElectricBlockEntity, ElectricRenderer.State> {
	private static final float PIXEL = 1.0F / 16.0F;
	/** In one round. A whole number, so that it doesn't jump at the end of it. */
	private static final float COIL_TURNS = 4.0F;
	private static final float COIL_Y = 8.0F;
	private static final float COIL_Z = 11.0F;
	/** From the coil's left end to its right one, and back in the same round. */
	private static final float GUIDE_WAY = 5.0F;
	private static final float ARM_WAY = 2.0F;

	/** A part of a model that moves by itself. */
	private enum Part {
		WINDER_COIL, WINDER_GUIDE, ASSEMBLER_ARM;

		private final ExtraModelKey<BlockStateModel> key = ExtraModelKey.create(this::name);
	}

	public ElectricRenderer(final BlockEntityRendererProvider.Context context) {
	}

	public static void registerModels() {
		ModelLoadingPlugin.register(models -> {
			for (final Part part : Part.values()) {
				models.addModel(part.key, SimpleUnbakedExtraModel.blockStateModel(Reticula.id("block/electric/" + part.name().toLowerCase(Locale.ROOT))));
			}
		});
	}

	/** What to draw this frame. */
	public static final class State extends BlockEntityRenderState {
		private final BlockModelRenderState first = new BlockModelRenderState();
		private final BlockModelRenderState second = new BlockModelRenderState();
		private MachineKind kind = MachineKind.WINDER;
		private Direction facing = Direction.SOUTH;
		private boolean working;
		private float round;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final ElectricBlockEntity machine, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(machine, state, partialTicks, camera, breaking);
		final BlockState block = machine.getBlockState();
		state.kind = machine.kind();
		state.facing = block.getValue(WorkingBlock.FACING);
		state.working = block.getValue(WorkingBlock.LIT);
		state.round = machine.round(partialTicks);
		state.first.clear();
		state.second.clear();
		if (state.working) {
			if (state.kind == MachineKind.WINDER) {
				part(state.first, Part.WINDER_COIL);
				part(state.second, Part.WINDER_GUIDE);
			} else {
				part(state.first, Part.ASSEMBLER_ARM);
			}
		}
	}

	private static void part(final BlockModelRenderState state, final Part part) {
		final BlockStateModel model = Minecraft.getInstance().getModelManager().getModel(part.key);
		if (model != null) {
			model.collectParts(RandomSource.create(0L), state.setupModel(new Matrix4f(), false));
		}
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (!state.working) {
			return;
		}
		// 0 at both ends of a round and 1 in the middle, where the sound comes.
		final float there = (1.0F - Mth.cos(state.round * Mth.TWO_PI)) / 2.0F;
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, -state.facing.toYRot());
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		if (state.kind == MachineKind.WINDER) {
			poseStack.pushPose();
			poseStack.translate(0.0F, COIL_Y * PIXEL, COIL_Z * PIXEL);
			poseStack.rotateDegrees(Axis.XP, state.round * COIL_TURNS * 360.0F);
			poseStack.translate(0.0F, -COIL_Y * PIXEL, -COIL_Z * PIXEL);
			submit(state, state.first, poseStack, collector);
			poseStack.popPose();
			poseStack.translate(there * GUIDE_WAY * PIXEL, 0.0F, 0.0F);
			submit(state, state.second, poseStack, collector);
		} else {
			poseStack.translate(0.0F, -there * ARM_WAY * PIXEL, 0.0F);
			submit(state, state.first, poseStack, collector);
		}
		poseStack.popPose();
	}

	private static void submit(final State state, final BlockModelRenderState part, final PoseStack poseStack, final SubmitNodeCollector collector) {
		part.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
	}
}
