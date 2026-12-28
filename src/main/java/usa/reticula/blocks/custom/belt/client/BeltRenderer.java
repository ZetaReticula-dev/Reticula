package usa.reticula.blocks.custom.belt.client;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.belt.BeltBlock;
import usa.reticula.blocks.custom.belt.BeltBlockEntity;
import usa.reticula.blocks.custom.belt.BeltLine;

/** Draws everything that lies on a belt. The belt itself is block models, whose pictures move. */
public final class BeltRenderer implements BlockEntityRenderer<BeltBlockEntity, BeltRenderer.State> {
	private static final float SIZE = 0.45F;
	/** Flat things lie on the belt, blocks stand on it. */
	private static final float FLAT_HEIGHT = 0.02F;
	private static final float BLOCK_HEIGHT = SIZE / 4.0F;
	private static final float SLOPE = 45.0F;

	private final ItemModelResolver items;

	public BeltRenderer(final BlockEntityRendererProvider.Context context) {
		this.items = context.itemModelResolver();
	}

	private record Drawn(ItemStackRenderState item, Vec3 at, int light) {
	}

	/** What to draw this frame. */
	public static final class State extends BlockEntityRenderState {
		private final List<Drawn> loads = new ArrayList<>();
		private Direction facing = Direction.NORTH;
		private int rise;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final BeltBlockEntity belt, final State state, final float partialTicks, final Vec3 camera,
			final ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(belt, state, partialTicks, camera, breaking);
		state.loads.clear();
		state.facing = belt.getBlockState().getValue(BeltBlock.FACING);
		state.rise = belt.getBlockState().getValue(BeltBlock.SLOPE).rise();
		final BlockPos pos = belt.getBlockPos();
		final int seed = (int) pos.asLong();
		final List<BeltLine.Load<ItemStack>> loads = belt.line().loads();
		for (int i = 0; i < loads.size(); i++) {
			final Vec3 at = belt.place(belt.line().ahead(i, belt.speed() * partialTicks));
			final ItemStackRenderState item = new ItemStackRenderState();
			this.items.updateForTopItem(item, loads.get(i).what(), ItemDisplayContext.FIXED, belt.getLevel(), null, seed);
			// A long belt can go from a dark place into a bright one.
			final int light = belt.getLevel() == null ? state.lightCoords : LightCoordsUtil.getLightCoords(belt.getLevel(), BlockPos.containing(at));
			state.loads.add(new Drawn(item, at.subtract(pos.getX(), pos.getY(), pos.getZ()), light));
		}
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector collector, final CameraRenderState camera) {
		for (final Drawn load : state.loads) {
			poseStack.pushPose();
			poseStack.translate(load.at.x, load.at.y, load.at.z);
			poseStack.rotateDegrees(Axis.YP, 180.0F - state.facing.toYRot());
			poseStack.rotateDegrees(Axis.XP, SLOPE * state.rise);
			poseStack.translate(0.0F, load.item.usesBlockLight() ? BLOCK_HEIGHT : FLAT_HEIGHT, 0.0F);
			poseStack.rotateDegrees(Axis.XP, 90.0F);
			poseStack.scale(SIZE, SIZE, SIZE);
			load.item.submit(poseStack, collector, load.light, OverlayTexture.NO_OVERLAY, 0);
			poseStack.popPose();
		}
	}

	/** What's on it reaches far out of its first block. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}
}
