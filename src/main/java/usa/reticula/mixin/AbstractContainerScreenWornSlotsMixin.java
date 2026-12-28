package usa.reticula.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

import usa.reticula.entities.client.WornSlotPopup;

/**
 * Hosts {@link WornSlotPopup} in the two screens that show the player's {@code InventoryMenu}: the survival inventory
 * and the creative inventory tab. Updates it at the start of {@code extractContents}, before the slot widgets are drawn,
 * so a just-opened pop-up's slot is drawn and hoverable the same frame; draws it at the head of
 * {@code extractCarriedItem}, between the slots and the carried item, re-drawing its two slots' own {@code SlotWidget}s
 * on top; and keeps the armor slots it overlaps from counting as hovered (and so clicked) through it by wrapping the hit
 * test in {@code getHoveredSlot}, which every click and drag goes through. Tooltips queued by covered slots are dropped by the pop-up itself. A mixin because there's no
 * Fabric hook for drawing over or hit-testing a container screen's slots.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenWornSlotsMixin<T extends AbstractContainerMenu> extends Screen {
	@Shadow
	@Final
	protected T menu;
	@Shadow
	protected int leftPos;
	@Shadow
	protected int topPos;
	@Shadow
	@Final
	private List<SlotGroup> slotGroups;

	@Unique
	private final WornSlotPopup reticula$wornSlotPopup = new WornSlotPopup();

	protected AbstractContainerScreenWornSlotsMixin(final Component title) {
		super(title);
	}

	@Inject(method = "extractContents", at = @At("HEAD"))
	private void reticula$updateWornSlotPopup(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		final Object self = this;
		final boolean showsInventory = self instanceof InventoryScreen || self instanceof CreativeModeInventoryScreen creative && creative.isInventoryOpen();
		if (!showsInventory || this.minecraft.player == null) {
			this.reticula$wornSlotPopup.close();
			return;
		}
		this.reticula$wornSlotPopup.update(this.menu, this.minecraft.player.inventoryMenu, graphics.mouseX() - this.leftPos,
				graphics.mouseY() - this.topPos);
	}

	@Inject(method = "extractCarriedItem", at = @At("HEAD"))
	private void reticula$extractWornSlotPopup(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		this.reticula$wornSlotPopup.extract(graphics, this.leftPos, this.topPos, slot -> {
			for (final SlotGroup group : this.slotGroups) {
				for (final SlotWidget widget : group.children()) {
					if (widget.slot() == slot) {
						widget.extractRenderState(graphics);
						return;
					}
				}
			}
		});
	}

	@WrapOperation(
		method = "getHoveredSlot",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;isMouseOver(DD)Z")
	)
	private boolean reticula$hoverThroughPopup(final SlotWidget widget, final double mouseX, final double mouseY, final Operation<Boolean> original) {
		if (this.reticula$wornSlotPopup.covers(this.menu, widget.slot(), mouseX - this.leftPos, mouseY - this.topPos)) {
			return false;
		}
		return original.call(widget, mouseX, mouseY);
	}
}
