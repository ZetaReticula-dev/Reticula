package usa.reticula.items.custom.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import usa.reticula.items.ReticulaItems;

/**
 * Draws a worn backpack on a player's back: the backpack's own block model (the same one used placed and in hand),
 * attached to the body part the way {@code CustomHeadLayer} attaches a head item to the head, so it follows crouching
 * and swimming. {@link ItemDisplayContext#NONE} has no display transform, so the placement below is the only one.
 * <p>
 * One {@link ItemStackRenderState} is reused for every player: like vanilla's {@code headItem}, it is filled and
 * submitted in the same call, and submitting copies out what the collector needs.
 */
public class BackpackLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** Set by {@code AvatarRendererToolBeltMixin} from {@code WornBackpack.DISPLAYED}. */
	public static final RenderStateDataKey<Boolean> WORN = RenderStateDataKey.create(() -> "reticula:worn_backpack");

	// Model pixels -> blocks. The model is 14 px wide with its side pockets, so at 3/4 it overhangs the 8-px body by 1.25 px a side.
	private static final float SCALE = 0.75F;
	// Body space (y down, +z = the player's back), in blocks: the lid tops out 0.5 px under the shoulders (clear of the head), the straps just off the back and its jacket layer.
	private static final float Y_OFFSET = 0.3125F;
	private static final float Z_OFFSET = 0.38F;
	// A chestplate is inflated 1 px over the body, so the straps move out with it.
	private static final float CHESTPLATE_Z_OFFSET = 1.0F / 16.0F;

	private final ItemStackRenderState item = new ItemStackRenderState();
	// Built on first render: item components aren't bound yet at client init or when renderers are first created.
	private ItemStack stack;

	public BackpackLayer(final RenderLayerParent<AvatarRenderState, PlayerModel> renderer) {
		super(renderer);
	}

	private ItemStack stack() {
		if (this.stack == null) {
			this.stack = new ItemStack(ReticulaItems.BACKPACK);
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
		if (state.isInvisible || !state.getDataOrDefault(WORN, false)) {
			return;
		}
		Minecraft.getInstance().getItemModelResolver().updateForTopItem(this.item, this.stack(), ItemDisplayContext.NONE, null, null, 0);
		if (this.item.isEmpty()) {
			return;
		}
		poseStack.pushPose();
		final PlayerModel model = this.getParentModel();
		model.root().translateAndRotate(poseStack);
		model.body.translateAndRotate(poseStack);
		poseStack.translate(0.0F, Y_OFFSET, Z_OFFSET + (state.chestEquipment.isEmpty() ? 0.0F : CHESTPLATE_Z_OFFSET));
		// A half turn about x: model up -> body up (body y points down), model north (the flap) -> away from the back,
		// so the straps on the model's south side rest against the player.
		poseStack.scale(SCALE, -SCALE, -SCALE);
		this.item.submit(poseStack, submitNodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		poseStack.popPose();
	}
}
