package usa.reticula.entities.custom.client;

import java.util.ArrayList;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import usa.reticula.entities.custom.GrapplingHook;
import usa.reticula.items.ReticulaItems;

/**
 * Draws the grappling hook as a tripwire hook on a rope to the owner's hand. The rope is a vanilla lead: filling in
 * {@link EntityRenderState#leashStates} lets {@code EntityRenderer.submit} draw it with the leash pipeline, so it gets
 * the lead's look, lighting and sag for free. The rope only sags while it has slack, so a taut swing reads as taut.
 * The hand position is copied from vanilla's {@code FishingHookRenderer}, with the arm decided by the grappling hook.
 */
public class GrapplingHookRenderer extends EntityRenderer<GrapplingHook, GrapplingHookRenderer.State> {
	private static final double VIEW_BOBBING_SCALE = 960.0D;
	private static final double SLACK_THRESHOLD = 0.75D;

	private final ItemModelResolver itemModelResolver;

	public GrapplingHookRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public boolean shouldRender(final GrapplingHook entity, final Frustum culler, final double camX, final double camY, final double camZ,
			final float partialTicks) {
		return !entity.isReleased() && entity.getPlayerOwner() != null && super.shouldRender(entity, culler, camX, camY, camZ, partialTicks);
	}

	@Override
	protected boolean affectedByCulling(final GrapplingHook entity) {
		return false;
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.1F, 0.0F);
		state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final GrapplingHook entity, final State state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		this.itemModelResolver.updateForNonLiving(state.item, new ItemStack(Items.TRIPWIRE_HOOK), ItemDisplayContext.GROUND, entity);
		final Player owner = entity.getPlayerOwner();
		if (owner == null) {
			state.leashStates = null;
			return;
		}
		final float swing = owner.getSwingAnimation(partialTicks);
		final float swingSin = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
		final Vec3 hookPosition = entity.getPosition(partialTicks);
		final Vec3 handPosition = this.getPlayerHandPos(owner, swingSin, partialTicks);
		final BlockPos hookBlock = BlockPos.containing(hookPosition);
		final BlockPos ownerBlock = BlockPos.containing(owner.getEyePosition(partialTicks));
		if (state.leashStates == null || state.leashStates.size() != 1) {
			state.leashStates = new ArrayList<>(1);
			state.leashStates.add(new EntityRenderState.LeashState());
		}
		final EntityRenderState.LeashState rope = state.leashStates.getFirst();
		rope.offset = Vec3.ZERO;
		rope.start = hookPosition;
		rope.end = handPosition;
		rope.startBlockLight = this.getBlockLightLevel(entity, hookBlock);
		rope.endBlockLight = entity.level().getBrightness(LightLayer.BLOCK, ownerBlock);
		rope.startSkyLight = entity.level().getBrightness(LightLayer.SKY, hookBlock);
		rope.endSkyLight = entity.level().getBrightness(LightLayer.SKY, ownerBlock);
		rope.slack = !entity.isInBlock() || hookPosition.distanceTo(owner.getEyePosition(partialTicks)) < entity.getRopeLength() - SLACK_THRESHOLD;
	}

	private static HumanoidArm getHoldingArm(final Player owner) {
		return owner.getMainHandItem().is(ReticulaItems.GRAPPLING_HOOK) ? owner.getMainArm() : owner.getMainArm().getOpposite();
	}

	private Vec3 getPlayerHandPos(final Player owner, final float swing, final float partialTicks) {
		final int invert = getHoldingArm(owner) == HumanoidArm.RIGHT ? 1 : -1;
		if (this.entityRenderDispatcher.options.getCameraType().isFirstPerson() && owner == Minecraft.getInstance().player) {
			final float fov = this.entityRenderDispatcher.options.fov().get().intValue();
			final double viewBobbingScale = VIEW_BOBBING_SCALE / fov;
			final Vec3 viewVec = this.entityRenderDispatcher.camera
					.getNearPlane(fov)
					.getPointOnPlane(invert * 0.525F, -0.1F)
					.scale(viewBobbingScale)
					.yRot(swing * 0.5F)
					.xRot(-swing * 0.7F);
			return owner.getEyePosition(partialTicks).add(viewVec);
		}
		final float ownerYRot = Mth.lerp(partialTicks, owner.yBodyRotO, owner.yBodyRot) * (float) (Math.PI / 180.0D);
		final double sin = Mth.sin(ownerYRot);
		final double cos = Mth.cos(ownerYRot);
		final float playerScale = owner.getScale();
		final double rightOffset = invert * 0.35D * playerScale;
		final double forwardOffset = 0.8D * playerScale;
		final float yOffset = owner.isCrouching() ? -0.1875F : 0.0F;
		return owner.getEyePosition(partialTicks)
				.add(-cos * rightOffset - sin * forwardOffset, yOffset - 0.45D * playerScale, -sin * rightOffset + cos * forwardOffset);
	}

	public static class State extends EntityRenderState {
		public final ItemStackRenderState item = new ItemStackRenderState();
	}
}
