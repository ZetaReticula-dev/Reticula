package usa.reticula.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import usa.reticula.entities.PlayerWornItems;

/**
 * Widens {@code handleSetCreativeModeSlot}'s "slot 1..45" check to include the belt/back slots appended by
 * {@code InventoryMenuWornItemsMixin}. The creative inventory tab edits {@code inventoryMenu} client-side and syncs
 * each change through this packet, so without this the server rejects edits to those two slots and they snap back.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplWornItemsMixin {
	@ModifyConstant(method = "handleSetCreativeModeSlot", constant = @Constant(intValue = 45))
	private int reticula$allowWornSlots(final int lastSlot) {
		return lastSlot + PlayerWornItems.SIZE;
	}
}
