package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.LashingPotatoHook;
import usa.reticula.items.ReticulaItems;

/**
 * Port of the 24w14potato {@code LashingPotatoHookEntityRenderer}: a poisonous potato at the hook, joined to the
 * owner's hand by a spinning two-quad beam (the snapshot's toxifin beam texture, tinted green). The hand position is
 * copied from vanilla's {@code FishingHookRenderer}, with the holding arm decided by the lashing potato instead of the rod.
 */
public class LashingPotatoHookRenderer extends EntityRenderer<LashingPotatoHook, LashingPotatoHookRenderer.State> {
	private static final Identifier BEAM_TEXTURE = Reticula.id("textures/entity/lashing_potato_hook_beam.png");
	private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityCutout(BEAM_TEXTURE);
	private static final double VIEW_BOBBING_SCALE = 960.0D;

	private final ItemModelResolver itemModelResolver;

	public LashingPotatoHookRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public boolean shouldRender(final LashingPotatoHook entity, final Frustum culler, final double camX, final double camY, final double camZ,
			final float partialTicks) {
		return super.shouldRender(entity, culler, camX, camY, camZ, partialTicks) && entity.getPlayerOwner() != null;
	}

	@Override
	protected boolean affectedByCulling(final LashingPotatoHook entity) {
		return false;
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		poseStack.pushPose();
		state.item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);

		Vec3 beam = state.beamVector;
		final float age = state.ageInTicks;
		final float textureOffset = age * 0.15F % 1.0F;
		final float length = (float) (beam.length() + 0.1D);
		beam = beam.normalize();
		final float xRot = (float) Math.acos(beam.y);
		final float yRot = (float) (Math.PI / 2) - (float) Math.atan2(beam.z, beam.x);
		poseStack.rotateDegrees(Axis.YP, yRot * (180.0F / (float) Math.PI));
		poseStack.rotateDegrees(Axis.XP, xRot * (180.0F / (float) Math.PI));
		final float rot = age * 0.05F * -1.5F;
		final float wx = Mth.cos(rot + (float) Math.PI) * 0.2F;
		final float wz = Mth.sin(rot + (float) Math.PI) * 0.2F;
		final float ex = Mth.cos(rot + 0.0F) * 0.2F;
		final float ez = Mth.sin(rot + 0.0F) * 0.2F;
		final float nx = Mth.cos(rot + (float) (Math.PI / 2)) * 0.2F;
		final float nz = Mth.sin(rot + (float) (Math.PI / 2)) * 0.2F;
		final float sx = Mth.cos(rot + (float) (Math.PI * 3.0D / 2.0D)) * 0.2F;
		final float sz = Mth.sin(rot + (float) (Math.PI * 3.0D / 2.0D)) * 0.2F;
		final float minV = -1.0F + textureOffset;
		final float maxV = length * 2.5F + minV;
		submitNodeCollector.submitCustomGeometry(poseStack, BEAM_RENDER_TYPE, (pose, buffer) -> {
			vertex(buffer, pose, wx, length, wz, 0.4999F, maxV);
			vertex(buffer, pose, wx, 0.0F, wz, 0.4999F, minV);
			vertex(buffer, pose, ex, 0.0F, ez, 0.0F, minV);
			vertex(buffer, pose, ex, length, ez, 0.0F, maxV);
			vertex(buffer, pose, nx, length, nz, 0.4999F, maxV);
			vertex(buffer, pose, nx, 0.0F, nz, 0.4999F, minV);
			vertex(buffer, pose, sx, 0.0F, sz, 0.0F, minV);
			vertex(buffer, pose, sx, length, sz, 0.0F, maxV);
		});
		poseStack.popPose();
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	private static void vertex(final VertexConsumer buffer, final PoseStack.Pose pose, final float x, final float y, final float z, final float u,
			final float v) {
		buffer.addVertex(pose, x, y, z)
				.setColor(128, 255, 128, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(15728880)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final LashingPotatoHook entity, final State state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		this.itemModelResolver.updateForNonLiving(state.item, new ItemStack(Items.POISONOUS_POTATO), ItemDisplayContext.GROUND, entity);
		final Player owner = entity.getPlayerOwner();
		if (owner == null) {
			state.beamVector = Vec3.ZERO;
		} else {
			final float swing = owner.getSwingAnimation(partialTicks);
			final float swingSin = Mth.sin(Mth.sqrt(swing) * (float) Math.PI);
			final Vec3 hookPosition = entity.getPosition(partialTicks).add(0.0D, entity.getEyeHeight(), 0.0D);
			state.beamVector = this.getPlayerHandPos(owner, swingSin, partialTicks).subtract(hookPosition);
		}
	}

	private static HumanoidArm getHoldingArm(final Player owner) {
		return owner.getMainHandItem().is(ReticulaItems.LASHING_POTATO) ? owner.getMainArm() : owner.getMainArm().getOpposite();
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
		public Vec3 beamVector = Vec3.ZERO;
	}
}
