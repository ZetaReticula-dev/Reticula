package usa.reticula.mixin;

import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.items.custom.ToolBeltLessons;

/** The client sends this for its own inventory too, which the server otherwise never knows is open. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerToolBeltMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleContainerClose", at = @At("TAIL"))
	private void reticula$teachToolBelt(final ServerboundContainerClosePacket packet, final CallbackInfo ci) {
		ToolBeltLessons.remind(this.player);
	}
}
