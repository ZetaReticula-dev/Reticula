package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.items.custom.client.ToolBeltSwap;

/** Rolls the HUD's hotbar as {@link ToolBeltSwap} says. The selection box and the offhand stay where they are. */
@Mixin(Hud.class)
public abstract class HudToolBeltSwapMixin {
	@WrapOperation(
		method = "extractItemHotbar",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0)
	)
	private void reticula$rollHotbar(final GuiGraphicsExtractor graphics, final GuiPipeline pipeline, final Identifier sprite, final int x, final int y,
			final int width, final int height, final Operation<Void> original) {
		ToolBeltSwap.rollBar(graphics, x, y, width, at -> original.call(graphics, pipeline, sprite, x, at, width, height));
	}

	/** Only the first call: the others draw the offhand. */
	@WrapOperation(
		method = "extractItemHotbar",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0)
	)
	private void reticula$rollHotbarItem(final Hud hud, final GuiGraphicsExtractor graphics, final int x, final int y, final Player player, final ItemStack stack,
			final int seed, final Operation<Void> original) {
		// The seed is the slot's number, counted from 1.
		ToolBeltSwap.rollItem(graphics, seed - 1, stack, x, y, (shown, at) -> original.call(hud, graphics, x, at, player, shown, seed));
	}
}
