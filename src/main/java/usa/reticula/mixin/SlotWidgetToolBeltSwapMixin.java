package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import usa.reticula.items.custom.client.ToolBeltSwap;

/** Moves the hotbar's items in menus as {@link ToolBeltSwap} says, leaving the hover highlight where it is. */
@Mixin(SlotWidget.class)
public abstract class SlotWidgetToolBeltSwapMixin {
	@Shadow
	@Final
	private Slot slot;

	@WrapOperation(
		method = "extractWidgetRenderState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V")
	)
	private void reticula$swapToolBeltItem(final GuiGraphicsExtractor graphics, final ItemStack stack, final int x, final int y, final int seed,
			final Operation<Void> original) {
		final int hotbar = this.reticula$hotbarSlot();
		if (hotbar < 0) {
			original.call(graphics, stack, x, y, seed);
		} else {
			ToolBeltSwap.draw(graphics, hotbar, stack, x, y, (shown, at) -> original.call(graphics, shown, x, at, seed));
		}
	}

	@WrapOperation(
		method = "extractWidgetRenderState",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
	)
	private void reticula$swapToolBeltCount(final GuiGraphicsExtractor graphics, final Font font, final ItemStack stack, final int x, final int y,
			final String count, final Operation<Void> original) {
		final int hotbar = this.reticula$hotbarSlot();
		if (hotbar < 0) {
			original.call(graphics, font, stack, x, y, count);
		} else {
			ToolBeltSwap.draw(graphics, hotbar, stack, x, y, (shown, at) -> original.call(graphics, font, shown, x, at, count));
		}
	}

	/** @return which of the player's hotbar slots this is, or -1 */
	@Unique
	private int reticula$hotbarSlot() {
		// The creative inventory tab wraps the real slots.
		final Slot real = this.slot instanceof final CreativeSlotWrapperAccessor wrapper ? wrapper.reticula$getTarget() : this.slot;
		return real.container instanceof Inventory && Inventory.isHotbarSlot(real.getContainerSlot()) ? real.getContainerSlot() : -1;
	}
}
