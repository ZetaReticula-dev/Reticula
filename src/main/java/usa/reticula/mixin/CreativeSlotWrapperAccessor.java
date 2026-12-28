package usa.reticula.mixin;

import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the {@code InventoryMenu} slot a creative inventory tab {@code SlotWrapper} stands in for. Since 26.4
 * {@code showTab} skips the crafting slots, so the tab's slot list no longer lines up index-for-index with
 * {@code InventoryMenu}; {@code WornSlotPopup} finds its slots by wrapped target instead.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
public interface CreativeSlotWrapperAccessor {
	@Accessor("target")
	Slot reticula$getTarget();
}
