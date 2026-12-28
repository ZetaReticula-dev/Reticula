package usa.reticula.items.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.GliderItem;

/**
 * Draws an open glider over a player's head, gripped by both raised hands. A layer rather than the in-hand item, which
 * would hang off one arm and sway with it. Item rendering works the same way as {@link BackpackLayer}.
 */
public class GliderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final RenderStateDataKey<Boolean> GLIDING = RenderStateDataKey.create(() -> "reticula:gliding");

	// Body space, in blocks (y down): puts the model's grips in the raised hands, level with the top of the head.
	private static final float Y_OFFSET = -14.75F / 16.0F;
	// How far HumanoidModel lowers the arms of a crouching player.
	private static final float CROUCH_OFFSET = 3.2F / 16.0F;

	private final ItemStackRenderState item = new ItemStackRenderState();
	// Built on first render: item components aren't bound yet at client init or when renderers are first created.
	private ItemStack stack;

	public GliderLayer(final RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	/**
	 * Called by {@code AvatarRendererToolBeltMixin} once vanilla has filled the state. {@code THROW_TRIDENT} is the
	 * vanilla pose for an arm held straight up; giving it to both arms makes the two-handed grip.
	 */
	public static void extract(final Avatar entity, final AvatarRenderState state) {
		final boolean gliding = GliderItem.isGliding(entity);
		state.setData(GLIDING, gliding);
		if (!gliding) {
			return;
		}
		state.leftArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
		state.rightArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
		// Otherwise the limbs run through the air, and the hands swing off the grips.
		state.walkAnimationSpeed = 0.0F;
		if (state.useItemHand.asArm(state.mainArm) == HumanoidArm.RIGHT) {
			state.rightHandItemState.clear();
		} else {
			state.leftHandItemState.clear();
		}
	}

	private ItemStack stack() {
		if (this.stack == null) {
			this.stack = new ItemStack(ReticulaItems.GLIDER);
		}
		return this.stack;
	}

	@Override
	public void submit(
			final PoseStack poseStack,
			final SubmitNodeCollector submitNodeCollector,
			final int lightCoords,
			final AvatarRenderState state,
			final float yRot,
			final float xRot) {
		if (state.isInvisible || !state.getDataOrDefault(GLIDING, false)) {
			return;
		}
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(this.item, this.stack(), ItemDisplayContext.NONE, null, null, 0);
		if (this.item.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		this.getParentModel().root().translateAndRotate(poseStack);
		poseStack.translate(0.0F, Y_OFFSET + (state.isCrouching ? CROUCH_OFFSET : 0.0F), 0.0F);
		// Body y points down, model y up.
		poseStack.scale(1.0F, -1.0F, -1.0F);
		this.item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}
}
