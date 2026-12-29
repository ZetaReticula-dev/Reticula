package usa.reticula.mixin;

import java.util.ArrayList;
import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.ToolBeltContentSlot;
import usa.reticula.items.custom.ToolBeltSlots;
import usa.reticula.items.custom.client.ToolBeltColumn;

/**
 * Hosts {@link ToolBeltColumn} in container screens. Adds the belt's slots to the menu as the screen is made, before its
 * slot widgets are (the creative inventory keeps its own layout). Draws the drawer at the head of {@code extractSlots},
 * before the slots on top of it, and keeps {@code hasClickedOutside} from counting clicks on it as outside the window,
 * which would throw the carried item. {@code AbstractRecipeBookScreen}'s override ANDs this result with its own, so it
 * covers those screens too. A mixin because there's no Fabric hook for any of it.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenToolBeltMixin extends Screen {
	/** After the hotbar's, 11. */
	@Unique
	private static final int reticula$TAB_GROUP = 12;

	@Shadow
	@Final
	private List<SlotGroup> slotGroups;

	@Unique
	private final List<SlotWidget> reticula$beltWidgets = new ArrayList<>();
	@Unique
	private @Nullable SlotGroup reticula$beltGroup;
	/** Whether the left button went down on the drawer's tab or edge, and hasn't come up yet. */
	@Unique
	private boolean reticula$pressedToolBelt;

	protected AbstractContainerScreenToolBeltMixin(final Component title) {
		super(title);
	}

	@Inject(method = "<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;II)V", at = @At("TAIL"))
	private void reticula$addToolBeltSlots(final AbstractContainerMenu menu, final Inventory inventory, final Component title, final int width,
			final int height, final CallbackInfo ci) {
		if (!((Object) this instanceof CreativeModeInventoryScreen)) {
			ToolBeltSlots.append(menu, inventory.player, width, height, ((AbstractContainerMenuAccessor) menu)::reticula$addSlot);
		}
	}

	/**
	 * Keeps the belt's slots out of the hotbar's group. A group takes every click in the rectangle around its slots, and
	 * one around both the hotbar and the column would cover most of the window, recipe book button and all.
	 */
	@WrapOperation(method = "setSlotWidgets", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", ordinal = 0))
	private boolean reticula$takeBeltWidget(final List<Object> group, final Object widget, final Operation<Boolean> original) {
		if (widget instanceof final SlotWidget slotWidget && slotWidget.slot() instanceof ToolBeltContentSlot) {
			return this.reticula$beltWidgets.add(slotWidget);
		}
		return original.call(group, widget);
	}

	@Inject(method = "setSlotWidgets", at = @At("TAIL"))
	private void reticula$addBeltGroup(final List<SlotWidget> widgets, final CallbackInfo ci) {
		this.reticula$beltGroup = null;
		if (!this.reticula$beltWidgets.isEmpty()) {
			this.reticula$beltGroup = this.addWidget(new SlotGroup(Component.translatable(ReticulaItems.TOOL_BELT.getDescriptionId()), List.copyOf(this.reticula$beltWidgets)));
			this.reticula$beltGroup.setTabOrderGroup(reticula$TAB_GROUP);
			this.slotGroups.add(this.reticula$beltGroup);
			this.reticula$beltWidgets.clear();
		}
	}

	@Inject(method = "extractSlots", at = @At("HEAD"))
	private void reticula$extractToolBelt(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
		if (this.reticula$beltGroup != null) {
			// With the drawer shut, or no belt, a click there is outside the window again.
			final boolean shown = ToolBeltColumn.showsSlots((AbstractContainerScreen<?>) (Object) this);
			this.reticula$beltGroup.setVisible(shown);
			this.reticula$beltGroup.children().forEach(widget -> widget.setVisible(shown));
		}
		ToolBeltColumn.extract(graphics, (AbstractContainerScreen<?>) (Object) this);
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void reticula$clickToolBelt(final MouseButtonEvent event, final boolean doubleClick, final CallbackInfoReturnable<Boolean> cir) {
		this.reticula$pressedToolBelt = event.isLeftMouse() && ToolBeltColumn.click((AbstractContainerScreen<?>) (Object) this, event.x(), event.y());
		if (this.reticula$pressedToolBelt) {
			cir.setReturnValue(true);
		}
	}

	/** Closing the drawer leaves the mouse outside the window, where letting go would throw the carried item. */
	@Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
	private void reticula$releaseToolBelt(final MouseButtonEvent event, final CallbackInfoReturnable<Boolean> cir) {
		if (this.reticula$pressedToolBelt && event.isLeftMouse()) {
			this.reticula$pressedToolBelt = false;
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "hasClickedOutside", at = @At("RETURN"), cancellable = true)
	private void reticula$insideToolBelt(final double mouseX, final double mouseY, final CallbackInfoReturnable<Boolean> cir) {
		final Rect2i panel = ToolBeltColumn.panel((AbstractContainerScreen<?>) (Object) this);
		if (cir.getReturnValueZ() && panel != null
				&& panel.contains((int) Math.floor(mouseX), (int) Math.floor(mouseY))) {
			cir.setReturnValue(false);
		}
	}
}
