package usa.reticula.entities.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import usa.reticula.Reticula;
import usa.reticula.entities.custom.Butterfly;
import usa.reticula.entities.custom.Crab;

/**
 * Renderers for the small ambient critters, shaped like vanilla's {@code EndermiteRenderer} (a plain
 * {@link LivingEntityRenderState} and one model). Kept together because each is a few lines.
 */
public final class CritterRenderers {
	public static final ModelLayerLocation BUTTERFLY_LAYER = new ModelLayerLocation(Reticula.id("butterfly"), "main");
	public static final ModelLayerLocation CRAB_LAYER = new ModelLayerLocation(Reticula.id("crab"), "main");

	private CritterRenderers() {
	}

	/** The wing pattern for the texture choice, and a per-butterfly offset so a group doesn't flap in step. */
	public static class ButterflyRenderState extends LivingEntityRenderState {
		public int variant;
		public float flapOffset;
	}

	public static class ButterflyRenderer extends MobRenderer<Butterfly, ButterflyRenderState, ButterflyModel> {
		private static final Identifier[] TEXTURES = {
				Reticula.id("textures/entity/butterfly/orange.png"),
				Reticula.id("textures/entity/butterfly/white.png"),
				Reticula.id("textures/entity/butterfly/blue.png"),
				Reticula.id("textures/entity/butterfly/yellow.png"),
				Reticula.id("textures/entity/butterfly/pink.png"),
				Reticula.id("textures/entity/butterfly/green.png")};

		public ButterflyRenderer(final EntityRendererProvider.Context context) {
			super(context, new ButterflyModel(context.bakeLayer(BUTTERFLY_LAYER)), 0.2F);
		}

		@Override
		public ButterflyRenderState createRenderState() {
			return new ButterflyRenderState();
		}

		@Override
		public void extractRenderState(final Butterfly entity, final ButterflyRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.variant = entity.getVariant();
			state.flapOffset = entity.getId() % 64 * 7.3F;
		}

		@Override
		public Identifier getTextureLocation(final ButterflyRenderState state) {
			return TEXTURES[Math.floorMod(state.variant, TEXTURES.length)];
		}
	}

	public static class CrabRenderState extends HoldingEntityRenderState {
		public float sideways;
		public float wave;
		public float pinch;
		public boolean angry;
		public boolean clawless;
		public boolean raving;
		/** World time, so crabs at the same party move together. */
		public float danceTime;
	}

	public static class CrabRenderer extends MobRenderer<Crab, CrabRenderState, CrabModel> {
		private static final Identifier TEXTURE = Reticula.id("textures/entity/crab.png");

		private final ItemModelResolver itemModelResolver;

		public CrabRenderer(final EntityRendererProvider.Context context) {
			super(context, new CrabModel(context.bakeLayer(CRAB_LAYER)), 0.4F);
			this.itemModelResolver = context.getItemModelResolver();
			this.addLayer(new CrabHeldItemLayer(this));
		}

		@Override
		public CrabRenderState createRenderState() {
			return new CrabRenderState();
		}

		@Override
		public void extractRenderState(final Crab entity, final CrabRenderState state, final float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.sideways = entity.getSidewaysAmount(partialTicks);
			state.wave = entity.getWaveAmount(partialTicks);
			state.pinch = entity.getSwingAnimation(partialTicks);
			state.angry = entity.isAggressive();
			state.clawless = entity.isClawless();
			state.raving = entity.isRaving();
			state.danceTime = entity.level().getGameTime() % 24000L + partialTicks;
			HoldingEntityRenderState.extractHoldingEntityRenderState(entity, state, this.itemModelResolver);
		}

		/** Babies are just a smaller crab. */
		@Override
		protected void scale(final CrabRenderState state, final PoseStack poseStack) {
			poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
		}

		@Override
		public Identifier getTextureLocation(final CrabRenderState state) {
			return TEXTURE;
		}

		/** Up to a quarter turn on top of the body rotation, so the crab walks side first but faces whoever it waves at or pinches. */
		@Override
		protected void setupRotations(final CrabRenderState state, final PoseStack poseStack, final float bodyRot, final float scale) {
			super.setupRotations(state, poseStack, bodyRot, scale);
			poseStack.rotate(Axis.YP.rotationDegrees(90.0F * state.sideways));
			if (state.raving) {
				poseStack.rotate(Axis.ZP.rotationDegrees(Mth.sin(state.danceTime * 0.35F) * 10.0F));
			}
		}
	}
}
