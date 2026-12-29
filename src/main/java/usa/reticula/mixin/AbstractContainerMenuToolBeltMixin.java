package usa.reticula.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import usa.reticula.items.custom.ToolBeltContentSlot;
import usa.reticula.items.custom.ToolBeltSlots;

/**
 * Shift-clicking with the tool belt's slots on the end of a menu. Menus move stacks to "everything after my own slots",
 * which would now take in the belt, so those ranges are cut off before it. And no menu knows what to do with a click on
 * a belt slot, so that moves the stack into the player's inventory here. {@code InventoryMenu} already copes.
 */
@Mixin(AbstractContainerMenu.class)
public abstract class AbstractContainerMenuToolBeltMixin {
	@Shadow
	@Final
	public NonNullList<Slot> slots;

	@Shadow
	protected abstract boolean moveItemStackTo(ItemStack stack, int startSlot, int endSlot, boolean backwards);

	@ModifyVariable(method = "moveItemStackTo", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private int reticula$stopBeforeToolBelt(final int endSlot) {
		final int belt = ToolBeltSlots.first((AbstractContainerMenu) (Object) this);
		return belt >= 0 ? Math.min(endSlot, belt) : endSlot;
	}

	@WrapOperation(
		method = "doClick",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;")
	)
	private ItemStack reticula$quickMoveFromToolBelt(final AbstractContainerMenu menu, final Player player, final int index,
			final Operation<ItemStack> original) {
		final Slot slot = this.slots.get(index);
		if (menu instanceof InventoryMenu || !(slot instanceof ToolBeltContentSlot)) {
			return original.call(menu, player, index);
		}
		if (!slot.hasItem() || !slot.mayPickup(player)) {
			return ItemStack.EMPTY;
		}
		final ItemStack stack = slot.getItem();
		final ItemStack before = stack.copy();
		boolean moved = false;
		// Main inventory first, then the hotbar. Not every menu lists them in one run.
		for (int hotbar = 0; hotbar < 2; hotbar++) {
			for (int i = 0; i < this.slots.size() && !stack.isEmpty(); i++) {
				final Slot target = this.slots.get(i);
				if (target.container == player.getInventory() && Inventory.isHotbarSlot(target.getContainerSlot()) == (hotbar == 1)) {
					moved |= this.moveItemStackTo(stack, i, i + 1, false);
				}
			}
		}
		if (!moved) {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) {
			slot.setByPlayer(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}
		return before;
	}
}
