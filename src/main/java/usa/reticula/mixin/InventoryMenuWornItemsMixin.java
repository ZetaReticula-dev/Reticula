package usa.reticula.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.entities.PlayerWornItems;
import usa.reticula.entities.WornItemsContainer;
import usa.reticula.entities.WornItemSlot;
import usa.reticula.items.custom.ToolBeltContainer;
import usa.reticula.items.custom.ToolBeltContentSlot;

/**
 * Appends the belt (menu slot 46), back (47), and hat (48) slots to {@link InventoryMenu}, each placed one slot right of
 * the armor slot it pops out from (leggings, chestplate, helmet at x=8), over the player preview. They're hidden until
 * {@code WornSlotPopup} opens that armor slot's pop-up. Then the worn tool belt's 9 slots (49-57,
 * {@link ToolBeltContentSlot}), shown as a column beside the inventory while a belt is worn. Added after every vanilla slot so the hardcoded indices vanilla
 * uses for armor/offhand/hotbar in {@code quickMoveStack} and the creative screen stay valid; shift-clicking out of
 * them falls through to vanilla's default "move into 9..45" branch. A mixin because {@code Player} constructs its own
 * {@code InventoryMenu}, so there's no subclass to swap in.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuWornItemsMixin extends AbstractCraftingMenu {
	private InventoryMenuWornItemsMixin() {
		super(null, 0, 0, 0);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void reticula$addWornSlots(final Inventory inventory, final boolean active, final Player owner, final CallbackInfo ci) {
		final WornItemsContainer worn = new WornItemsContainer(owner);
		this.addSlot(new WornItemSlot(worn, PlayerWornItems.BELT, 26, 44, WornItemSlot.EMPTY_SLOT_BELT));
		this.addSlot(new WornItemSlot(worn, PlayerWornItems.BACK, 26, 26, WornItemSlot.EMPTY_SLOT_BACK));
		this.addSlot(new WornItemSlot(worn, PlayerWornItems.HAT, 26, 8, WornItemSlot.EMPTY_SLOT_HAT));
		final ToolBeltContainer belt = new ToolBeltContainer(worn);
		for (int i = 0; i < belt.getContainerSize(); i++) {
			this.addSlot(new ToolBeltContentSlot(belt, i));
		}
	}
}
