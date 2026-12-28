package usa.reticula.blocks.custom.power_armor.client;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.core.Direction;

import usa.reticula.blocks.custom.power_armor.PowerArmor;

/** Any power armor, as it's worn and as it stands around empty. It has a player's joints, so it moves with whoever is inside. */
public abstract class SuitModel extends HumanoidModel<HumanoidRenderState> {
	/** 0 is shut, 1 is wide open. Also how a player's renderer knows that they wear it at all. */
	static final RenderStateDataKey<Float> OPENNESS = RenderStateDataKey.create(() -> "reticula power armor openness");
	/** Set while you look out of the helmet, which would be all you'd see. */
	static final RenderStateDataKey<Boolean> HEADLESS = RenderStateDataKey.create(() -> "reticula power armor without its helmet");
	/** The arms sway as if someone breathed in there. At this age they hang straight down. */
	private static final float STILL = 35.0F;
	/** Until then the suit gets ready to open, and then nothing moves for a moment. */
	private static final float READY = 0.4F;

	static final float GROUND = 24.0F;
	/** From the shoulder to the middle of the gauntlet. */
	private static final float ARM = 11.0F;

	/** Poses the arms of a suit for something its wearer is doing, such as holding a weapon. */
	@FunctionalInterface
	public interface Pose {
		void apply(SuitModel model, HumanoidRenderState state, float size, float ground, float arm);
	}

	private static final List<Pose> POSES = new ArrayList<>();

	public static void addPose(final Pose pose) {
		POSES.add(pose);
	}

	protected SuitModel(final ModelPart root) {
		super(root);
	}

	/** Where to draw armor standing in a block: the same place it'd be if a player stood there. */
	static Matrix4f standing(final Direction facing) {
		return new Matrix4f().translation(0.5F, 0.0F, 0.5F)
				.rotate(Axis.YP.rotationDegrees(180.0F - facing.toYRot()))
				.scale(-0.9375F, -0.9375F, 0.9375F)
				.translate(0.0F, -1.501F, 0.0F);
	}

	static void moveTo(final PoseStack poseStack, final Direction facing) {
		poseStack.mulPose(standing(facing));
	}

	static HumanoidRenderState standingState(final float openness) {
		final HumanoidRenderState state = new HumanoidRenderState();
		state.ageInTicks = STILL;
		state.setData(OPENNESS, openness);
		return state;
	}

	/** Whether the panels are still shut, so that nobody can see who's inside. */
	static boolean isClosed(final float openness) {
		return openness <= PowerArmor.PANELS_START;
	}

	@Override
	public void setupAnim(final HumanoidRenderState state) {
		super.setupAnim(state);
		for (final Pose pose : POSES) {
			pose.apply(this, state, this.size(), GROUND, ARM);
		}
		final float openness = state.getDataOrDefault(OPENNESS, 0.0F);
		final float opened = Math.clamp((openness - PowerArmor.PANELS_START) / (1.0F - PowerArmor.PANELS_START), 0.0F, 1.0F);
		this.open(this.ready(state), opened);
		this.hideAroundEyes(state.getDataOrDefault(HEADLESS, false));
	}

	/** How far it has got with what it does before the panels let go. */
	protected float ready(final HumanoidRenderState state) {
		return Math.min(state.getDataOrDefault(OPENNESS, 0.0F) / READY, 1.0F);
	}

	/** Leaves out what your eyes are in while you stand in it. */
	protected void hideAroundEyes(final boolean hide) {
		this.head.visible = !hide;
	}

	/** Compared to the gun it holds. */
	protected float size() {
		return 1.0F;
	}

	/**
	 * Comes after everything else has been posed, because the helmet also moves with whoever is inside.
	 *
	 * @param ready see {@link #ready}
	 * @param opened how far the panels are out of the way
	 */
	protected abstract void open(float ready, float opened);

	/** One arm as you see it yourself, where a player's own arm would be, without what would be in the way. */
	protected abstract ModelPart firstPersonArm(boolean left);
}
