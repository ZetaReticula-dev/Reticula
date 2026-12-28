package usa.reticula.blocks.custom.motion.client;

import usa.reticula.blocks.ReticulaBlocks;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.motion.MotionBlockEntity;
import usa.reticula.blocks.custom.motion.MotionMachineBlock;
import usa.reticula.blocks.custom.motion.MotionPart;
import usa.reticula.blocks.custom.motion.WindmillBlock;

/** Draws whatever is turning, with the block's own model, and the sails of windmills. */
public final class MotionRenderer implements BlockEntityRenderer<MotionBlockEntity, MotionRenderer.State> {
	private static final BlockDisplayContext BLOCK = BlockDisplayContext.create();
	private static final int VIEW_DISTANCE = 128;
	private static final int ARMS = 4;
	/** Gears have a tooth pointing straight up. Half of them are turned by half a tooth, so that teeth meet gaps. */
	private static final float HALF_SMALL_TOOTH = 22.5F;
	private static final float HALF_LARGE_TOOTH = 7.5F;

	private final BlockModelResolver models;

	public MotionRenderer(final BlockEntityRendererProvider.Context context) {
		this.models = context.blockModelResolver();
	}

	/** What to draw this frame. */
	public static final class State extends BlockEntityRenderState {
		private final BlockModelRenderState part = new BlockModelRenderState();
		private final BlockModelRenderState sail = new BlockModelRenderState();
		private Direction.Axis axis = Direction.Axis.Y;
		private Direction facing = Direction.NORTH;
		private float angle;
		private boolean turning;
		private int sails;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final MotionBlockEntity part, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(part, state, partialTicks, camera, breaking);
		final BlockState block = part.getBlockState();
		state.turning = block.hasProperty(MotionPart.TURNING) && block.getValue(MotionPart.TURNING);
		state.sails = block.hasProperty(WindmillBlock.SAILS) ? block.getValue(WindmillBlock.SAILS) : 0;
		if (!state.turning && state.sails == 0) {
			return;
		}
		if (block.getBlock() instanceof MotionMachineBlock) {
			state.facing = block.getValue(MotionMachineBlock.FACING);
			state.axis = state.facing.getAxis();
		} else {
			state.axis = ((MotionPart) block.getBlock()).axis(block);
		}
		state.angle = part.angle(partialTicks) + toothOffset(block, part.getBlockPos());
		if (state.turning) {
			this.models.update(state.part, MotionPart.still(block), BLOCK);
		}
		if (state.sails > 0) {
			this.models.update(state.sail, ReticulaBlocks.SAIL.defaultBlockState(), BLOCK);
		}
	}

	private static float toothOffset(final BlockState block, final BlockPos pos) {
		final boolean odd = (pos.getX() + pos.getY() + pos.getZ() & 1) != 0;
		return switch (((MotionPart) block.getBlock()).gear()) {
			case NONE -> 0.0F;
			case SMALL -> odd ? HALF_SMALL_TOOTH : 0.0F;
			// Two blocks away from the small ones it meshes with, so both are odd or neither is.
			case LARGE -> odd ? 0.0F : HALF_LARGE_TOOTH;
		};
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		if (!state.turning && state.sails == 0) {
			return;
		}
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		final Axis axis = switch (state.axis) {
			case X -> Axis.XP;
			case Y -> Axis.YP;
			case Z -> Axis.ZP;
		};
		poseStack.rotateDegrees(axis, state.angle);
		if (state.turning) {
			poseStack.pushPose();
			poseStack.translate(-0.5F, -0.5F, -0.5F);
			state.part.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
		if (state.sails > 0) {
			// The model of a sail stands up and looks north.
			poseStack.rotate(state.facing.getOpposite().getRotation());
			poseStack.rotateDegrees(Axis.XP, 90.0F);
			for (int arm = 0; arm < ARMS; arm++) {
				poseStack.rotateDegrees(Axis.ZP, 360.0F / ARMS);
				for (int i = 1; i <= state.sails; i++) {
					poseStack.pushPose();
					poseStack.translate(-0.5F, i - 0.5F, -0.5F);
					state.sail.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
					poseStack.popPose();
				}
			}
		}
		poseStack.popPose();
	}

	/** Wheels and sails reach far out of their own block. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return VIEW_DISTANCE;
	}
}
