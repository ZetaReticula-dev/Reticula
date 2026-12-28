package usa.reticula.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import usa.reticula.entities.WornItemSlot;
import usa.reticula.items.custom.ToolBeltContentSlot;

/**
 * Places the belt/back/hat slots in the creative inventory tab. {@code showTab} lays out every {@link InventoryMenu}
 * slot by index and lumps anything past the offhand (45) in with the hotbar row, so without this they would sit on
 * top of hotbar slots 2-4. Each goes one slot right of the armor slot it pops out from, matching the survival
 * inventory: hat beside the helmet (54, 6), back beside the chestplate (54, 33), belt beside the leggings (108, 6).
 * {@code WornSlotPopup} shows them and draws their frames. The tool belt's column ({@link ToolBeltContentSlot}) is
 * survival-inventory only, so its slots are parked off-screen, where they can't be drawn or hovered.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenWornItemsMixin {
	@Unique
	private static final int reticula$HAT_X = 72;
	@Unique
	private static final int reticula$HAT_Y = 6;
	@Unique
	private static final int reticula$BACK_X = 72;
	@Unique
	private static final int reticula$BACK_Y = 33;
	@Unique
	private static final int reticula$BELT_X = 126;
	@Unique
	private static final int reticula$BELT_Y = 6;
	@Unique
	private static final int reticula$OFF_SCREEN = -10000;

	@ModifyArg(
		method = "showTab",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"),
		index = 2
	)
	private int reticula$wornSlotX(final Slot target, final int index, final int x, final int y) {
		return switch (index) {
			case WornItemSlot.HAT_MENU_SLOT -> reticula$HAT_X;
			case WornItemSlot.BACK_MENU_SLOT -> reticula$BACK_X;
			case WornItemSlot.BELT_MENU_SLOT -> reticula$BELT_X;
			default -> index >= ToolBeltContentSlot.FIRST_MENU_SLOT ? reticula$OFF_SCREEN : x;
		};
	}

	@ModifyArg(
		method = "showTab",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V"),
		index = 3
	)
	private int reticula$wornSlotY(final Slot target, final int index, final int x, final int y) {
		return switch (index) {
			case WornItemSlot.HAT_MENU_SLOT -> reticula$HAT_Y;
			case WornItemSlot.BACK_MENU_SLOT -> reticula$BACK_Y;
			case WornItemSlot.BELT_MENU_SLOT -> reticula$BELT_Y;
			default -> index >= ToolBeltContentSlot.FIRST_MENU_SLOT ? reticula$OFF_SCREEN : y;
		};
	}
}
