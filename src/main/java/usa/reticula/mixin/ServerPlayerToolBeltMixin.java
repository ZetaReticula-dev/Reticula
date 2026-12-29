package usa.reticula.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.items.custom.ToolBeltSlots;

/** Adds the tool belt's slots to each menu a player opens, before its contents are first sent. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerToolBeltMixin {
	@Inject(method = "initMenu", at = @At("HEAD"))
	private void reticula$addToolBeltSlots(final AbstractContainerMenu menu, final CallbackInfo ci) {
		ToolBeltSlots.append(menu, (ServerPlayer) (Object) this, ToolBeltSlots.WINDOW_WIDTH, ToolBeltSlots.WINDOW_HEIGHT,
				((AbstractContainerMenuAccessor) menu)::reticula$addSlot);
	}
}
