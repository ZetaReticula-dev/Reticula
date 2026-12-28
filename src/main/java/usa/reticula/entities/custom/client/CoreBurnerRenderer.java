package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.CoreBurner;

/**
 * While arming: a copy of vanilla's {@code TntRenderer}, the casing flashing white, faster toward the end. Once it
 * ignites the casing is gone: a solid glaring blue ball with additive halo shells (drawn like vanilla's lightning bolt),
 * a big round blue beam (a cylinder on the beacon beam's pipelines) running through it from the bottom of the
 * world to the build limit, and the shock wave's thin shell racing outward. Ball and beam swell in over
 * {@link #GROW_TICKS} and fade with {@link CoreBurner#getFade()}.
 */
public class CoreBurnerRenderer extends EntityRenderer<CoreBurner, CoreBurnerRenderer.State> {
	private static final float BEAM_RADIUS = 7.0F;
	private static final float BEAM_GLOW_SCALE = 1.45F;
	private static final int BEAM_SEGMENTS = 32;
	/**
	 * Our own textures once they're installed (drafted in {@code dev_textures/}); until then the vanilla beacon beam
	 * texture stands in, so a missing file never shows as the purple-and-black checkerboard.
	 */
	private static final Identifier BALL_TEXTURE = Reticula.id("textures/entity/core_burner/ball.png");
	private static final Identifier BEAM_TEXTURE = Reticula.id("textures/entity/core_burner/beam.png");
	private static final int FULL_BRIGHT = 0xF000F0;
	private static final float GROW_TICKS = 40.0F;
	private static final int BEAM_COLOR = 0xFF3FA9FF;
	private static final int RINGS = 32;
	private static final int SEGMENTS = 64;
	/**
	 * The ball itself is solid, like looking at the sun: the beacon beam's opaque pipeline (full bright, the beam
	 * texture scrolling over it as a moving glare) at {@link CoreBurner#BALL_RADIUS}, just wider than the column. Over it
	 * go additive halo shells that make the edge bloom. Light, saturated blue so the texture's greys still read bright.
	 */
	private static final int BALL_COLOR = 0xFF8AD4FF;
	private static final float[] HALO_SCALES = {1.03F, 1.08F, 1.16F};
	private static final int[] HALO_COLORS = {0xBFE8FF, 0x2E9BFF, 0x1060FF};
	private static final int[] HALO_ALPHAS = {120, 70, 35};
	private static final int SHOCK_COLOR = 0xCFEFFF;
	private static final int SHOCK_ALPHA = 110;
	private final BlockModelResolver blockModelResolver;

	public CoreBurnerRenderer(final EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.5F;
		this.blockModelResolver = context.getBlockModelResolver();
	}

	/** The beam is hundreds of blocks tall, far outside the entity's box, so it must never be frustum-culled. */
	@Override
	public boolean shouldRender(final CoreBurner entity, final Frustum culler, final double camX, final double camY, final double camZ,
			final float partialTicks) {
		return entity.isBurning() || super.shouldRender(entity, culler, camX, camY, camZ, partialTicks);
	}

	@Override
	public void submit(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final CameraRenderState camera) {
		if (state.burnTicks < 0.0F) {
			this.submitCasing(state, poseStack, submitNodeCollector);
		} else {
			final float grow = Math.clamp(state.burnTicks / GROW_TICKS, 0.0F, 1.0F);
			final float strength = grow * (1.0F - state.fade);
			if (strength > 0.0F) {
				submitBeam(state, poseStack, submitNodeCollector, strength);
				submitBall(state, poseStack, submitNodeCollector, strength);
			}
			if (state.shockRadius > 0.0F) {
				submitShock(state, poseStack, submitNodeCollector);
			}
		}
		super.submit(state, poseStack, submitNodeCollector, camera);
	}

	private void submitCasing(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
		final float remaining = -state.burnTicks;
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.5F, 0.0F);
		if (remaining < 10.0F) {
			final float scale = 1.0F + TntRenderer.getSwellAmount(remaining);
			poseStack.scale(scale, scale, scale);
		}
		final int period = remaining < 30.0F ? 2 : 5;
		final boolean white = (int) (remaining / period) % 2 == 0;
		poseStack.translate(-0.5F, -0.5F, -0.5F);
		if (!state.blockState.isEmpty()) {
			TntMinecartRenderer.submitWhiteSolidBlock(state.blockState, poseStack, submitNodeCollector, state.lightCoords, white, state.outlineColor);
		}
		poseStack.popPose();
	}

	/**
	 * A round beam: an opaque full-bright cylinder (the beacon beam's solid pipeline) inside a wider translucent glow
	 * cylinder, both the full world height, the texture scrolling upward and the whole beam slowly turning.
	 */
	private static void submitBeam(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final float strength) {
		final float radius = BEAM_RADIUS * strength;
		final float glow = radius * BEAM_GLOW_SCALE;
		final float scroll = -state.ageInTicks * 0.05F;
		poseStack.pushPose();
		poseStack.rotateDegrees(Axis.YP, state.ageInTicks * 1.5F);
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(state.beamTexture, false),
				(pose, buffer) -> cylinder(pose, buffer, radius, state.beamStart, state.beamHeight, BEAM_COLOR, scroll));
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(state.beamTexture, true),
				(pose, buffer) -> cylinder(pose, buffer, glow, state.beamStart, state.beamHeight, ARGB.color(Math.round(64 * strength), BEAM_COLOR), scroll * 0.6F));
		poseStack.popPose();
	}

	private static void cylinder(final PoseStack.Pose pose, final VertexConsumer buffer, final float radius, final int bottom, final int height,
			final int color, final float scroll) {
		final int top = bottom + height;
		// One texture repeat per beam diameter of height, so the texture keeps its proportions on any beam size.
		final float vTop = height / (radius * 2.0F * Mth.PI / BEAM_SEGMENTS * 4.0F) + scroll;
		for (int seg = 0; seg < BEAM_SEGMENTS; seg++) {
			final float a0 = Mth.TWO_PI * seg / BEAM_SEGMENTS;
			final float a1 = Mth.TWO_PI * (seg + 1) / BEAM_SEGMENTS;
			final float x0 = radius * Mth.cos(a0);
			final float z0 = radius * Mth.sin(a0);
			final float x1 = radius * Mth.cos(a1);
			final float z1 = radius * Mth.sin(a1);
			// Both windings, so it shows from inside the beam too.
			beamVertex(pose, buffer, x0, top, z0, 0.0F, vTop, color);
			beamVertex(pose, buffer, x0, bottom, z0, 0.0F, scroll, color);
			beamVertex(pose, buffer, x1, bottom, z1, 1.0F, scroll, color);
			beamVertex(pose, buffer, x1, top, z1, 1.0F, vTop, color);
			beamVertex(pose, buffer, x1, top, z1, 1.0F, vTop, color);
			beamVertex(pose, buffer, x1, bottom, z1, 1.0F, scroll, color);
			beamVertex(pose, buffer, x0, bottom, z0, 0.0F, scroll, color);
			beamVertex(pose, buffer, x0, top, z0, 0.0F, vTop, color);
		}
	}

	private static void beamVertex(final PoseStack.Pose pose, final VertexConsumer buffer, final float x, final float y, final float z,
			final float u, final float v, final int color) {
		buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
				.setNormal(pose, 0.0F, 1.0F, 0.0F);
	}

	private static void submitBall(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector, final float strength) {
		final float pulse = 1.0F + 0.015F * Mth.sin(state.ageInTicks * 0.6F) + 0.01F * Mth.sin(state.ageInTicks * 1.7F);
		final float radius = CoreBurner.BALL_RADIUS * strength * pulse;
		final float scroll = state.ageInTicks * 0.02F;
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.5F, 0.0F);
		poseStack.rotateDegrees(Axis.YP, state.ageInTicks * 3.0F);
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(state.ballTexture, false),
				(pose, buffer) -> sphere(radius, (lat, lon, u, v) -> {
					final float cos = Mth.cos(lat);
					buffer.addVertex(pose, radius * cos * Mth.cos(lon), radius * Mth.sin(lat), radius * cos * Mth.sin(lon))
							.setColor(BALL_COLOR).setUv(u, v * 6.0F + scroll).setOverlay(OverlayTexture.NO_OVERLAY)
							.setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
				}));
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
			for (int shell = 0; shell < HALO_SCALES.length; shell++) {
				colorSphere(pose, buffer, radius * HALO_SCALES[shell], ARGB.color(Math.round(HALO_ALPHAS[shell] * strength), HALO_COLORS[shell]));
			}
		});
		poseStack.popPose();
	}

	/** A thin see-through shell racing outward: the shock wave, fading as it spreads. */
	private static void submitShock(final State state, final PoseStack poseStack, final SubmitNodeCollector submitNodeCollector) {
		final float fade = 1.0F - state.shockRadius / CoreBurner.SHOCK_RADIUS;
		final int color = ARGB.color(Math.round(SHOCK_ALPHA * fade), SHOCK_COLOR);
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.5F, 0.0F);
		submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, buffer) -> {
			colorSphere(pose, buffer, state.shockRadius, color);
			colorSphere(pose, buffer, state.shockRadius * 0.97F, ARGB.color(Math.round(SHOCK_ALPHA * 0.4F * fade), SHOCK_COLOR));
		});
		poseStack.popPose();
	}

	private static void colorSphere(final PoseStack.Pose pose, final VertexConsumer buffer, final float radius, final int color) {
		sphere(radius, (lat, lon, u, v) -> {
			final float cos = Mth.cos(lat);
			buffer.addVertex(pose, radius * cos * Mth.cos(lon), radius * Mth.sin(lat), radius * cos * Mth.sin(lon)).setColor(color);
		});
	}

	/**
	 * Walks a UV sphere quad by quad, each quad twice (once per winding) so it shows from inside as well as outside.
	 * Each quad gets the full texture width (u 0-1); v runs pole to pole.
	 */
	private static void sphere(final float radius, final SphereVertex vertex) {
		for (int ring = 0; ring < RINGS; ring++) {
			final float lat0 = Mth.PI * ring / RINGS - Mth.HALF_PI;
			final float lat1 = Mth.PI * (ring + 1) / RINGS - Mth.HALF_PI;
			final float v0 = (float) ring / RINGS;
			final float v1 = (float) (ring + 1) / RINGS;
			for (int seg = 0; seg < SEGMENTS; seg++) {
				final float lon0 = Mth.TWO_PI * seg / SEGMENTS;
				final float lon1 = Mth.TWO_PI * (seg + 1) / SEGMENTS;
				vertex.accept(lat0, lon0, 0.0F, v0);
				vertex.accept(lat0, lon1, 1.0F, v0);
				vertex.accept(lat1, lon1, 1.0F, v1);
				vertex.accept(lat1, lon0, 0.0F, v1);
				vertex.accept(lat1, lon0, 0.0F, v1);
				vertex.accept(lat1, lon1, 1.0F, v1);
				vertex.accept(lat0, lon1, 1.0F, v0);
				vertex.accept(lat0, lon0, 0.0F, v0);
			}
		}
	}

	@FunctionalInterface
	private interface SphereVertex {
		void accept(float lat, float lon, float u, float v);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(final CoreBurner entity, final State state, final float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.burnTicks = entity.getTimer() + partialTicks - CoreBurner.ARMING_TICKS;
		state.shockRadius = CoreBurner.shockRadius(state.burnTicks);
		final ResourceManager resources = Minecraft.getInstance().getResourceManager();
		state.ballTexture = resources.getResource(BALL_TEXTURE).isPresent() ? BALL_TEXTURE : BeaconRenderer.BEAM_LOCATION;
		state.beamTexture = resources.getResource(BEAM_TEXTURE).isPresent() ? BEAM_TEXTURE : BeaconRenderer.BEAM_LOCATION;
		state.fade = entity.getFade() <= 0 ? 0.0F : Math.clamp((entity.getFade() + partialTicks) / CoreBurner.FADE_TICKS, 0.0F, 1.0F);
		final int entityY = Mth.floor(entity.getY());
		state.beamStart = entity.level().getMinY() - entityY;
		state.beamHeight = entity.level().getMaxY() + 1 - entity.level().getMinY();
		this.blockModelResolver.update(state.blockState, entity.getBlockState(), TntRenderer.BLOCK_DISPLAY_CONTEXT);
	}

	public static class State extends TntRenderState {
		/** Negative while arming (minus the ticks left), then ticks since ignition. */
		public float burnTicks;
		public float fade;
		/** The shock wave's current radius, or negative when there is none. */
		public float shockRadius;
		public Identifier ballTexture = BeaconRenderer.BEAM_LOCATION;
		public Identifier beamTexture = BeaconRenderer.BEAM_LOCATION;
		public int beamStart;
		public int beamHeight;
	}
}
