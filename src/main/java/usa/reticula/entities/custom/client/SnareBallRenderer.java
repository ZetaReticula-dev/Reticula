package usa.reticula.entities.custom.client;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.ThrownSnareBall;
import usa.reticula.items.ReticulaItems;

/**
 * Draws the thrown snare ball and everything that happens around it: the tumble in flight, the lid, the beam, the mob
 * shrinking into or growing out of the ball, the shakes and the click. All of it is worked out from the ball's phase and
 * the time spent in it. The mob is drawn like a spawner's (a client-side copy through the entity dispatcher) and the beam
 * uses the lightning bolt's additive pipeline.
 */
public class SnareBallRenderer extends EntityRenderer<ThrownSnareBall, SnareBallRenderer.State> {
	public static final ModelLayerLocation SHELL_LAYER = new ModelLayerLocation(Reticula.id("snare_ball"), "main");
	public static final ModelLayerLocation PEARL_LAYER = new ModelLayerLocation(Reticula.id("snare_ball"), "pearl");

	private static final int FULL_BRIGHT = 0xF000F0;
	private static final float RADIUS = 4.25F / 16.0F;
	/** Half the width of the ball's flat bottom, which it tips over the edge of while shaking. */
	private static final float FOOT = 4.0F / 16.0F;
	private static final float FLIGHT_SPIN = 35.0F;
	private static final float OPEN_TILT = 25.0F;
	private static final float SHAKE_ANGLE = 24.0F;
	private static final float SHAKE_TICKS = 10.0F;
	private static final float SQUASH_TICKS = 6.0F;
	private static final int BEAM_SIDES = 8;
	private static final int BEAM_COLOR = 0x2CCDB1;
	private static final int BEAM_CORE_COLOR = 0x8CF4E2;

	private final SnareBallModel shell;
	private final SnareBallModel pearl;

	public SnareBallRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.shell = new SnareBallModel(context.bakeLayer(SHELL_LAYER));
		this.pearl = new SnareBallModel(context.bakeLayer(PEARL_LAYER));
		this.shadowRadius = 0.2F;
	}

	/** The mob and the beam reach well outside the ball's own box. */
	@Override
	protected AABB getBoundingBoxForCulling(final ThrownSnareBall entity, final float partialTicks) {
		final AABB box = super.getBoundingBoxForCulling(entity, partialTicks);
		return entity.getPhase() == ThrownSnareBall.Phase.ABSORB || entity.getPhase() == ThrownSnareBall.Phase.RELEASE ? box.inflate(4.0) : box;
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		this.submitBall(state, poseStack, submitNodeCollector);

		if (state.mob != null) {
			// The mob's feet travel between the ball's middle and where it stands, while it scales about them.
			final float amount = state.mobAmount;
			final Vec3 feet = new Vec3(0.0, RADIUS, 0.0).lerp(state.mobOffset, amount);
			if (amount < 1.0F) {
				submitBeam(poseStack, submitNodeCollector, feet.add(0.0, state.mobHeight * amount * 0.5, 0.0), state.mobWidth * amount * 0.5F, state.open);
			}
			poseStack.pushPose();
			poseStack.translate(feet);
			poseStack.scale(amount, amount, amount);
			this.entityRenderDispatcher.submit(state.mob, camera, 0.0, 0.0, 0.0, poseStack, submitNodeCollector);
			poseStack.popPose();
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	private void submitBall(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
		poseStack.pushPose();
		poseStack.translate(0.0F, RADIUS + Math.abs(Mth.sin(state.roll * Mth.DEG_TO_RAD)) * FOOT, 0.0F);
		poseStack.rotateDegrees(Axis.YP, state.yRot + 180.0F);
		poseStack.rotateDegrees(Axis.ZP, state.roll);
		poseStack.rotateDegrees(Axis.XP, state.pitch);
		poseStack.scale(-state.scale, -state.scale, state.scale);
		submitNodeCollector.submitModel(this.shell, state, poseStack, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		if (state.open > 0.0F) {
			submitNodeCollector.submitModel(this.pearl, state, poseStack, state.texture, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
		}
		poseStack.popPose();
	}

	/** A cone of light from the ball's middle, as wide as the mob at its far end, with a brighter thin one inside. */
	private static void submitBeam(final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final Vec3 target, final float width,
			final float strength) {
		final Vec3 from = new Vec3(0.0, RADIUS, 0.0);
		final Vec3 along = target.subtract(from);
		if (strength <= 0.0F || along.lengthSqr() < 1.0E-4) {
			return;
		}
		final Vec3 direction = along.normalize();
		final Vec3 side = direction.cross(Math.abs(direction.y) > 0.99 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0)).normalize();
		final Vec3 up = side.cross(direction);
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
			cone(pose, buffer, from, target, side, up, 0.12F, width + 0.05F, ARGB.color(Math.round(150 * strength), BEAM_COLOR), ARGB.color(Math.round(45 * strength), BEAM_COLOR));
			cone(pose, buffer, from, target, side, up, 0.05F, width * 0.4F + 0.02F, ARGB.color(Math.round(200 * strength), BEAM_CORE_COLOR),
					ARGB.color(Math.round(60 * strength), BEAM_CORE_COLOR));
		});
	}

	private static void cone(final PoseStack.Pose pose, final VertexConsumer buffer, final Vec3 from, final Vec3 to, final Vec3 side, final Vec3 up,
			final float fromRadius, final float toRadius, final int fromColor, final int toColor) {
		for (int i = 0; i < BEAM_SIDES; i++) {
			final Vec3 a = around(side, up, i);
			final Vec3 b = around(side, up, i + 1);
			final Vec3 nearA = from.add(a.scale(fromRadius));
			final Vec3 nearB = from.add(b.scale(fromRadius));
			final Vec3 farA = to.add(a.scale(toRadius));
			final Vec3 farB = to.add(b.scale(toRadius));
			// Both windings, so it shows from inside too.
			vertex(pose, buffer, nearA, fromColor);
			vertex(pose, buffer, farA, toColor);
			vertex(pose, buffer, farB, toColor);
			vertex(pose, buffer, nearB, fromColor);
			vertex(pose, buffer, nearB, fromColor);
			vertex(pose, buffer, farB, toColor);
			vertex(pose, buffer, farA, toColor);
			vertex(pose, buffer, nearA, fromColor);
		}
	}

	private static Vec3 around(final Vec3 side, final Vec3 up, final int step) {
		final float angle = Mth.TWO_PI * step / BEAM_SIDES;
		return side.scale(Mth.cos(angle)).add(up.scale(Mth.sin(angle)));
	}

	private static void vertex(final PoseStack.Pose pose, final VertexConsumer buffer, final Vec3 at, final int color) {
		buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color);
	}

	/** Each colour's skin is named after its item. */
	private static Identifier textureOf(final Item item) {
		return BuiltInRegistries.ITEM.getKey(item).withPath(path -> "textures/entity/snare_ball/" + path + ".png");
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final ThrownSnareBall entity, final State state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.texture = textureOf(entity.getItem().getItem());

		final ThrownSnareBall.Phase phase = entity.getPhase();
		final float time = entity.getPhaseTime(partialTicks);
		state.yRot = entity.getYRot(partialTicks);
		state.pitch = 0.0F;
		state.roll = 0.0F;
		state.scale = 1.0F;
		state.open = 0.0F;
		state.mob = null;
		switch (phase) {
			case FLYING -> state.pitch = -state.ageInTicks * FLIGHT_SPIN;
			case ABSORB, RELEASE -> {
				state.open = ramp(time, ThrownSnareBall.OPEN_TICK, ThrownSnareBall.BEAM_START_TICK)
						- ramp(time, ThrownSnareBall.BEAM_END_TICK, ThrownSnareBall.CLOSED_TICK);
				// One backward flip off the hit, then the open mouth leans toward the mob.
				state.pitch = 360.0F * ramp(time, 0.0F, ThrownSnareBall.BEAM_START_TICK) - OPEN_TILT * state.open;
				final float beam = ramp(time, ThrownSnareBall.BEAM_START_TICK, ThrownSnareBall.BEAM_END_TICK);
				this.extractMob(entity, state, phase == ThrownSnareBall.Phase.ABSORB ? 1.0F - beam : beam, partialTicks);
			}
			case SHAKE -> state.roll = shakeAngle(time - ThrownSnareBall.FIRST_SHAKE_TICK);
			case CLICK -> state.scale = 1.0F - 0.15F * Mth.sin(Mth.PI * Math.min(time / SQUASH_TICKS, 1.0F));
			default -> {
			}
		}
	}

	private void extractMob(final ThrownSnareBall entity, final State state, final float amount, final float partialTicks) {
		if (amount <= 0.0F) {
			return;
		}
		final Entity mob = entity.getDisplayMob();
		if (mob == null) {
			return;
		}
		state.mob = this.entityRenderDispatcher.extractEntity(mob, partialTicks);
		state.mob.lightCoords = amount < 1.0F ? FULL_BRIGHT : state.lightCoords;
		state.mob.nameTag = null;
		state.mob.shadowPieces.clear();
		state.mobAmount = amount;
		state.mobWidth = mob.getBbWidth();
		state.mobHeight = mob.getBbHeight();
		state.mobOffset = entity.getMobPos().subtract(entity.getPosition(partialTicks));
	}

	/** Rocks one way and back past the middle, starting to the other side each time, then rests until the next shake. */
	private static float shakeAngle(final float time) {
		if (time < 0.0F) {
			return 0.0F;
		}
		final int shake = (int) (time / ThrownSnareBall.SHAKE_INTERVAL);
		final float progress = (time - shake * ThrownSnareBall.SHAKE_INTERVAL) / SHAKE_TICKS;
		if (progress >= 1.0F) {
			return 0.0F;
		}
		return SHAKE_ANGLE * (shake % 2 == 0 ? 1.0F : -1.0F) * Mth.sin(progress * Mth.TWO_PI) * (1.0F - progress * 0.5F);
	}

	/** 0 before start, 1 after end, eased in and out between. */
	private static float ramp(final float time, final float start, final float end) {
		final float progress = Math.clamp((time - start) / (end - start), 0.0F, 1.0F);
		return progress * progress * (3.0F - 2.0F * progress);
	}

	public static class State extends EntityRenderState {
		public Identifier texture = textureOf(ReticulaItems.RED_SNARE_BALL);
		public float yRot;
		public float pitch;
		public float roll;
		public float scale = 1.0F;
		/** 0 shut, 1 fully open. */
		public float open;
		public @Nullable EntityRenderState mob;
		/** 0 inside the ball, 1 full size where it stands. */
		public float mobAmount;
		public float mobWidth;
		public float mobHeight;
		public Vec3 mobOffset = Vec3.ZERO;
	}
}
