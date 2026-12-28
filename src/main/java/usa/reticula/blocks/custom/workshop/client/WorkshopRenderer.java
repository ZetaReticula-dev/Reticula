package usa.reticula.blocks.custom.workshop.client;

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
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.machine.MachineKind;
import usa.reticula.blocks.custom.motion.MotionMachineBlock;
import usa.reticula.blocks.custom.motion.MotionPart;
import usa.reticula.blocks.custom.workshop.WorkshopBlockEntity;

/**
 * Draws what moves in a workshop machine, and what it's working on. While its shaft stands still, the parts are in the block's own model instead,
 * and only the item is drawn here. Positions are in pixels, in a machine whose shaft goes in at the north.
 */
public final class WorkshopRenderer implements BlockEntityRenderer<WorkshopBlockEntity, WorkshopRenderer.State> {
	private static final float PIXEL = 1.0F / 16.0F;
	/** Compared with the shaft. A piece in a lathe has to spin, even on a water wheel. */
	private static final float LATHE_SPEED = 8.0F;
	private static final float ROLLER_SPEED = 2.0F;
	/** The press's head hangs still for this part of its work, falls for the rest, and goes back up at the start of the next. */
	private static final float PRESS_FALLS = 0.92F;
	private static final float PRESS_RISES = 0.25F;
	/** From the chuck to the tailstock. */
	private static final float CUTTER_WAY = 4.0F;
	private static final float PRESS_WAY = 2.5F;
	private static final float WATER_SINKS = 2.0F;

	/** A part of a model that moves by itself. */
	private enum Part {
		CRUSHER_ROLLER_LEFT, CRUSHER_ROLLER_RIGHT, PRESS_HEAD, LATHE_CHUCK, LATHE_CUTTER, WASHER_DRUM, WASHER_WATER, WIRE_MILL_SPOOL;

		private final ExtraModelKey<BlockStateModel> key = ExtraModelKey.create(this::name);
	}

	private final ItemModelResolver items;

	public WorkshopRenderer(final BlockEntityRendererProvider.Context context) {
		this.items = context.itemModelResolver();
	}

	public static void registerModels() {
		ModelLoadingPlugin.register(models -> {
			for (final Part part : Part.values()) {
				models.addModel(part.key, SimpleUnbakedExtraModel.blockStateModel(Reticula.id("block/workshop/" + part.name().toLowerCase(Locale.ROOT))));
			}
		});
	}

	/** What to draw this frame. */
	public static final class State extends BlockEntityRenderState {
		private final BlockModelRenderState first = new BlockModelRenderState();
		private final BlockModelRenderState second = new BlockModelRenderState();
		private final ItemStackRenderState input = new ItemStackRenderState();
		private final ItemStackRenderState finished = new ItemStackRenderState();
		private MachineKind kind = MachineKind.PRESS;
		private Direction facing = Direction.NORTH;
		private boolean turning;
		private float angle;
		private float progress;
		private float fullness;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final WorkshopBlockEntity machine, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(machine, state, partialTicks, camera, breaking);
		final BlockState block = machine.getBlockState();
		state.kind = machine.kind();
		state.facing = block.getValue(MotionMachineBlock.FACING);
		state.turning = block.getValue(MotionPart.TURNING);
		// The shaft's angle is around the world's axis, which points the other way in half of the machines.
		state.angle = machine.angle(partialTicks) * (state.facing.getAxisDirection() == Direction.AxisDirection.NEGATIVE ? 1.0F : -1.0F);
		state.progress = machine.progress(partialTicks);
		this.item(state.input, machine.input(), machine);
		this.item(state.finished, machine.finished(), machine);
		state.fullness = machine.fullness();
		state.first.clear();
		state.second.clear();
		if (state.turning) {
			if (state.kind == MachineKind.CRUSHER) {
				part(state.first, Part.CRUSHER_ROLLER_LEFT);
				part(state.second, Part.CRUSHER_ROLLER_RIGHT);
			} else if (state.kind == MachineKind.PRESS) {
				part(state.first, Part.PRESS_HEAD);
			} else if (state.kind == MachineKind.LATHE) {
				part(state.first, Part.LATHE_CHUCK);
				part(state.second, Part.LATHE_CUTTER);
			} else if (state.kind == MachineKind.WASHER) {
				part(state.first, Part.WASHER_DRUM);
			} else if (state.kind == MachineKind.WIRE_MILL) {
				part(state.first, Part.WIRE_MILL_SPOOL);
			}
		}
		// The block's own model never has water in it.
		if (state.kind == MachineKind.WASHER && state.fullness > 0.0F) {
			part(state.second, Part.WASHER_WATER);
		}
	}

	private void item(final ItemStackRenderState state, final ItemStack stack, final WorkshopBlockEntity machine) {
		state.clear();
		if (!stack.isEmpty()) {
			this.items.updateForTopItem(state, stack, ItemDisplayContext.FIXED, machine.getLevel(), null, (int) machine.getBlockPos().asLong());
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
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.rotateDegrees(Axis.YP, 180.0F - state.facing.toYRot());
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		if (state.kind == MachineKind.CRUSHER) {
			crusher(state, poseStack, collector);
		} else if (state.kind == MachineKind.PRESS) {
			press(state, poseStack, collector);
		} else if (state.kind == MachineKind.LATHE) {
			lathe(state, poseStack, collector);
		} else if (state.kind == MachineKind.WASHER) {
			washer(state, poseStack, collector);
		} else if (state.kind == MachineKind.WIRE_MILL) {
			wireMill(state, poseStack, collector);
		}
		poseStack.popPose();
	}

	/** The item sinks in between the rollers, which turn against each other. */
	private static void crusher(final State state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		turned(state, state.first, Axis.ZP, -state.angle * ROLLER_SPEED, 4.5F, 8.0F, 8.0F, poseStack, collector);
		turned(state, state.second, Axis.ZP, state.angle * ROLLER_SPEED, 11.5F, 8.0F, 8.0F, poseStack, collector);
		item(state, state.input, 8.0F, 14.5F - 6.5F * state.progress, 7.0F, 0.5F, Axis.YP, 0.0F, poseStack, collector);
	}

	private static void press(final State state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		final float fallen = state.input.isEmpty() ? 0.0F
				: state.progress > PRESS_FALLS ? Mth.square((state.progress - PRESS_FALLS) / (1.0F - PRESS_FALLS))
				: state.finished.isEmpty() ? 0.0F
				: Math.max(0.0F, 1.0F - state.progress / PRESS_RISES);
		poseStack.pushPose();
		poseStack.translate(0.0F, -PRESS_WAY * PIXEL * fallen, 0.0F);
		submit(state, state.first, poseStack, collector);
		poseStack.popPose();
		item(state, state.input.isEmpty() ? state.finished : state.input, 8.0F, 5.3F, 9.0F, 0.5F, Axis.XP, 90.0F, poseStack, collector);
	}

	private static void lathe(final State state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		final float angle = state.angle * LATHE_SPEED;
		turned(state, state.first, Axis.XP, angle, 8.0F, 11.0F, 8.0F, poseStack, collector);
		poseStack.pushPose();
		poseStack.translate(state.progress * CUTTER_WAY * PIXEL, 0.0F, 0.0F);
		submit(state, state.second, poseStack, collector);
		poseStack.popPose();
		final ItemStackRenderState piece = state.input.isEmpty() ? state.finished : state.input;
		if (!piece.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(9.0F * PIXEL, 11.0F * PIXEL, 8.0F * PIXEL);
			poseStack.rotateDegrees(Axis.XP, state.input.isEmpty() ? 0.0F : angle);
			// Rods and ingots are drawn slanted. This lays them along the axis.
			poseStack.rotateDegrees(Axis.ZP, -45.0F);
			poseStack.scale(0.4F, 0.4F, 0.4F);
			piece.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	/** The item goes round with the drum, in its open end. The water sinks as it's used up. */
	private static void washer(final State state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		turned(state, state.first, Axis.ZP, state.angle, 8.0F, 9.0F, 8.0F, poseStack, collector);
		if (state.fullness > 0.0F) {
			poseStack.pushPose();
			poseStack.translate(0.0F, -WATER_SINKS * PIXEL * (1.0F - state.fullness), 0.0F);
			state.second.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
		item(state, state.input.isEmpty() ? state.finished : state.input, 8.0F, 9.0F, 13.4F, 0.35F, Axis.ZP, state.input.isEmpty() ? 0.0F : state.angle, poseStack, collector);
	}

	/** The ingot goes in at the left, and wire comes out on the spool at the right. */
	private static void wireMill(final State state, final PoseStack poseStack, final SubmitNodeCollector collector) {
		turned(state, state.first, Axis.ZP, state.angle * ROLLER_SPEED, 11.0F, 8.0F, 8.0F, poseStack, collector);
		if (!state.input.isEmpty()) {
			item(state, state.input, 1.5F + 2.5F * state.progress, 9.3F, 8.5F, 0.35F, Axis.XP, 90.0F, poseStack, collector);
		}
	}

	private static void turned(final State state, final BlockModelRenderState part, final Axis axis, final float angle, final float x, final float y, final float z,
			final PoseStack poseStack, final SubmitNodeCollector collector) {
		poseStack.pushPose();
		poseStack.translate(x * PIXEL, y * PIXEL, z * PIXEL);
		poseStack.rotateDegrees(axis, angle);
		poseStack.translate(-x * PIXEL, -y * PIXEL, -z * PIXEL);
		submit(state, part, poseStack, collector);
		poseStack.popPose();
	}

	/** Nothing while the shaft stands still, because the block's model has the part then. */
	private static void submit(final State state, final BlockModelRenderState part, final PoseStack poseStack, final SubmitNodeCollector collector) {
		if (state.turning) {
			part.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		}
	}

	private static void item(final State state, final ItemStackRenderState item, final float x, final float y, final float z, final float size, final Axis axis,
			final float angle, final PoseStack poseStack, final SubmitNodeCollector collector) {
		if (!item.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(x * PIXEL, y * PIXEL, z * PIXEL);
			poseStack.rotateDegrees(axis, angle);
			poseStack.scale(size, size, size);
			item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}
}
