package usa.reticula.blocks.custom.power_armor.client;

import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.item.ItemStack;

import usa.reticula.blocks.custom.power_armor.PowerArmor;

/** The armor on a player. */
public final class PowerArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private static final RenderStateDataKey<SuitLook> LOOK = RenderStateDataKey.create(() -> "reticula power armor look");

	private final Map<SuitLook, SuitModel> models = new HashMap<>();

	PowerArmorLayer(final RenderLayerParent<AvatarRenderState, PlayerModel> renderer, final EntityModelSet models) {
		super(renderer);
		for (final SuitLook look : SuitLook.values()) {
			this.models.put(look, look.bake(models));
		}
	}

	/** Notes down that someone wears it, and leaves out everything that would stick through the copper. */
	public static void extract(final Avatar avatar, final AvatarRenderState state, final float partialTicks) {
		final ItemStack armor = PowerArmor.worn(avatar);
		if (armor.isEmpty()) {
			// Render states are used again for whoever comes next.
			state.setData(SuitModel.OPENNESS, null);
			return;
		}
		state.setData(LOOK, SuitLook.of(armor));
		state.setData(SuitModel.OPENNESS, PowerArmor.openness(armor, avatar.level().getGameTime(), partialTicks));
		state.headEquipment = ItemStack.EMPTY;
		state.chestEquipment = ItemStack.EMPTY;
		state.legsEquipment = ItemStack.EMPTY;
		state.feetEquipment = ItemStack.EMPTY;
		state.headItem.clear();
		state.wornHeadType = null;
		state.wornHeadProfile = null;
		state.showHat = false;
		state.showJacket = false;
		state.showLeftSleeve = false;
		state.showRightSleeve = false;
		state.showLeftPants = false;
		state.showRightPants = false;
		state.showCape = false;
		state.showExtraEars = false;
		state.arrowCount = 0;
		state.stingerCount = 0;
	}

	/** Whether the wearer is completely covered. While it opens or closes, you can see them in there. */
	public static boolean hides(final LivingEntityRenderState state) {
		final Float openness = state.getData(SuitModel.OPENNESS);
		return openness != null && SuitModel.isClosed(openness);
	}

	@Override
	public void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final AvatarRenderState state, final float yRot,
			final float xRot) {
		if (state.getData(SuitModel.OPENNESS) != null) {
			final SuitLook look = state.getDataOrDefault(LOOK, SuitLook.COPPER);
			look.submit(this.models.get(look), state, poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
		}
	}
}
