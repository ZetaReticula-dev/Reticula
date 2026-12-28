package usa.reticula.entities.custom.client;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * Swims any of the {@link FishModels}: vanilla {@code CodModel}'s tail beat, softer because our tail bone carries the rear half of
 * the body, plus paddling side fins. Bones only some fish have (the eel's middle, the anglerfish's jaw and lure) are optional.
 */
public class FishModel extends EntityModel<LivingEntityRenderState> {
	private static final float LAND_AMPLITUDE = 1.5F;

	private final Swim swim;
	private final ModelPart head;
	private final ModelPart tail;
	private final @Nullable ModelPart middle;
	private final @Nullable ModelPart jaw;
	private final @Nullable ModelPart lure;
	private final @Nullable ModelPart rightFin;
	private final @Nullable ModelPart leftFin;

	/** How a fish moves: beats in radians per tick, tail swing in radians, and whether it beats up and down (flatfish). */
	public record Swim(float speed, float swing, boolean flat) {
		public static final Swim SMALL = new Swim(0.6F, 0.35F, false);
		public static final Swim LARGE = new Swim(0.35F, 0.25F, false);
		public static final Swim FAST = new Swim(0.8F, 0.25F, false);
		public static final Swim EEL = new Swim(0.35F, 0.4F, false);
		public static final Swim FLAT = new Swim(0.35F, 0.3F, true);
	}

	public FishModel(final ModelPart root, final Swim swim) {
		super(root);
		this.swim = swim;
		final ModelPart body = root.getChild("body");
		this.head = body.getChild("head");
		this.middle = child(body, "middle");
		this.tail = (this.middle != null ? this.middle : body).getChild("tail");
		this.jaw = child(this.head, "jaw");
		this.lure = child(this.head, "lure");
		this.rightFin = child(body, "right_pectoral_fin");
		this.leftFin = child(body, "left_pectoral_fin");
	}

	private static @Nullable ModelPart child(final ModelPart parent, final String name) {
		return parent.hasChild(name) ? parent.getChild(name) : null;
	}

	@Override
	public void setupAnim(final LivingEntityRenderState state) {
		super.setupAnim(state);
		final float beat = this.swim.speed * state.ageInTicks;
		final float swing = this.swim.swing * (state.isInWater ? 1.0F : LAND_AMPLITUDE);

		if (this.swim.flat) {
			this.tail.xRot += swing * Mth.sin(beat);
			return;
		}

		this.tail.yRot -= swing * Mth.sin(beat);
		if (this.middle != null) {
			// The wave runs down the body: head first, tail last.
			this.head.yRot -= swing * 0.5F * Mth.sin(beat + 2.0F);
			this.middle.yRot -= swing * 0.75F * Mth.sin(beat + 1.0F);
		}
		if (this.rightFin != null && this.leftFin != null) {
			final float paddle = 0.2F * Mth.sin(beat * 0.5F);
			this.rightFin.yRot += paddle;
			this.leftFin.yRot -= paddle;
		}
		if (this.jaw != null) {
			this.jaw.xRot += 0.08F + 0.08F * Mth.sin(state.ageInTicks * 0.1F);
		}
		if (this.lure != null) {
			this.lure.xRot += 0.12F * Mth.sin(state.ageInTicks * 0.12F);
			this.lure.zRot += 0.1F * Mth.sin(state.ageInTicks * 0.09F);
		}
	}
}
