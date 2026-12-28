package usa.reticula.blocks.custom.power_armor.client;

import usa.reticula.Reticula;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltInBlockModelsCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BuiltInBlockModels;
import net.minecraft.client.renderer.block.model.EmptyBlockModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.core.Registry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import usa.reticula.blocks.custom.power_armor.PowerArmor;
import usa.reticula.blocks.custom.power_armor.PowerArmorBlock;
import usa.reticula.blocks.custom.power_armor.PowerArmorBlockEntity;
import usa.reticula.blocks.custom.power_armor.PowerSuit;

public final class PowerArmorClient {
	private static final KeyMapping STEP_OUT = new KeyMapping("key.reticula.step_out", InputConstants.KEY_H, KeyMapping.Category.GAMEPLAY);

	private static final int BAR_WIDTH = 40;
	private static final int BAR_HEIGHT = 5;
	/** From the middle of the screen: past the hotbar, the off hand and the attack indicator. */
	private static final int BAR_LEFT = 124;
	private static final int DARK = 0xFF271913;
	private static final int RED = 0xFFE0503C;
	private static final int WHITE = 0xFFFFFFFF;

	private static final Map<SuitLook, SuitModel> ARMS = new HashMap<>();
	/** Whether we moved the camera out of the player's head to show the armor closing, and so have to put it back. */
	private static boolean showing;
	private static int showingFor;
	private static boolean wore;

	private PowerArmorClient() {
	}

	public static void register() {
		for (final SuitLook look : SuitLook.values()) {
			ModelLayerRegistry.registerModelLayer(look.layer(), look::shape);
		}
		// Has to have the same name as the block entity type.
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Reticula.id("copper_power_armor"),
				(BlockEntityRendererProvider<PowerArmorBlockEntity, PowerArmorBlockRenderer.State>) PowerArmorBlockRenderer::new);
		Registry.register(BuiltInClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, Reticula.id("copper_power_armor"), PowerArmorSpecialRenderer.Unbaked.MAP_CODEC);
		// What a moving ship draws, because it has no block entities.
		BuiltInBlockModelsCallback.EVENT.register(builder -> {
			for (final SuitLook look : SuitLook.values()) {
				builder.put((BuiltInBlockModels.SpecialModelFactory) state -> state.getValue(PowerArmorBlock.HALF) == DoubleBlockHalf.UPPER
						? new EmptyBlockModel.Unbaked()
						: BuiltInBlockModels.special(new PowerArmorSpecialRenderer.Unbaked(look, state.getValue(PowerArmorBlock.OPEN) ? 1.0F : 0.0F),
								new Transformation(SuitModel.standing(state.getValue(PowerArmorBlock.FACING)))),
						look.block());
			}
		});
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatars) {
				helper.register(new PowerArmorLayer(avatars, context.getModelSet()));
				for (final SuitLook look : SuitLook.values()) {
					ARMS.put(look, look.bake(context.getModelSet()));
				}
			}
		});
		KeyMappingHelper.registerKeyMapping(STEP_OUT);
		ClientTickEvents.END_CLIENT_TICK.register(PowerArmorClient::tick);
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Reticula.id("power_armor"), PowerArmorClient::drawPower);
	}

	private static void tick(final Minecraft minecraft) {
		final LocalPlayer player = minecraft.player;
		if (player == null) {
			wore = false;
			stopShowing(minecraft);
			return;
		}
		final ItemStack armor = PowerArmor.worn(player);
		final boolean wears = !armor.isEmpty();
		while (STEP_OUT.consumeClick()) {
			if (wears) {
				ClientPlayNetworking.send(PowerArmor.StepOut.INSTANCE);
			}
		}
		// Going in or out is the best part, and you'd miss it if you only saw the inside of the helmet.
		final boolean gotIn = wears && !wore && PowerArmor.openness(armor, player.level().getGameTime(), 0.0F) > 0.5F;
		final boolean gotOut = !wears && wore && player.level().getBlockState(player.blockPosition()).getBlock() instanceof PowerArmorBlock;
		wore = wears;
		if ((gotIn || gotOut) && minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
			minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			showing = true;
			showingFor = PowerArmor.MOVING_TICKS + 4;
		} else if (showing && --showingFor <= 0) {
			stopShowing(minecraft);
		}
	}

	private static void stopShowing(final Minecraft minecraft) {
		// Unless they've chosen another view in the meantime.
		if (showing && minecraft.options.getCameraType() == CameraType.THIRD_PERSON_BACK) {
			minecraft.options.setCameraType(CameraType.FIRST_PERSON);
		}
		showing = false;
	}

	/** Draws the armor's arm instead of the one you'd see yourself. Says whether there was one. */
	public static boolean submitArm(final PoseStack poseStack, final SubmitNodeCollector collector, final int lightCoords, final boolean left) {
		final LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		final ItemStack armor = PowerArmor.worn(player);
		final SuitLook look = SuitLook.of(armor);
		if (armor.isEmpty() || !ARMS.containsKey(look)) {
			return false;
		}
		look.submitArm(ARMS.get(look).firstPersonArm(left), poseStack, collector, lightCoords);
		return true;
	}

	private static void drawPower(final GuiGraphicsExtractor graphics) {
		final Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.player.isSpectator()) {
			return;
		}
		final ItemStack armor = PowerArmor.worn(minecraft.player);
		final PowerSuit suit = PowerArmor.suit(armor);
		if (suit == null) {
			return;
		}
		final SuitLook look = SuitLook.of(armor);
		final float full = (float) PowerArmor.power(armor) / suit.capacity();
		final int left = graphics.guiWidth() / 2 + BAR_LEFT;
		final int top = graphics.guiHeight() - BAR_HEIGHT - 5;
		final int colour = full > 0.1F ? look.fill() : RED;
		drawBar(graphics, left, top, full, look.frame(), colour);
		graphics.text(minecraft.font, (int) Math.ceil(full * 100.0F) + "%", left, top - 12, full > 0.1F ? WHITE : RED);
	}

	private static void drawBar(final GuiGraphicsExtractor graphics, final int left, final int top, final float full, final int frame, final int colour) {
		graphics.fill(left - 2, top - 2, left + BAR_WIDTH + 2, top + BAR_HEIGHT + 2, DARK);
		graphics.fill(left - 1, top - 1, left + BAR_WIDTH + 1, top + BAR_HEIGHT + 1, frame);
		graphics.fill(left, top, left + BAR_WIDTH, top + BAR_HEIGHT, DARK);
		graphics.fill(left, top, left + Math.round(BAR_WIDTH * full), top + BAR_HEIGHT, colour);
	}
}
