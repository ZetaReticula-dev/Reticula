package usa.reticula.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import usa.reticula.commands.OfflineInventory;

/** A player's save is about to be read, so {@code /invsee} has to be done writing it. */
@Mixin(PlayerList.class)
abstract class PlayerListOfflineInvseeMixin {
	@Shadow
	@Final
	private MinecraftServer server;

	@Inject(method = "loadPlayerData", at = @At("HEAD"))
	private void reticula$closeOfflineInvsee(final NameAndId nameAndId, final CallbackInfoReturnable<?> info) {
		OfflineInventory.release(this.server, nameAndId.id());
	}
}
