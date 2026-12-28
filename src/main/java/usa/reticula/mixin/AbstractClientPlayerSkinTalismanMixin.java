package usa.reticula.mixin;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.component.ResolvableProfile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import usa.reticula.items.custom.SkinTalismanNetworking;

/**
 * Swaps {@link AbstractClientPlayer#getSkin} for the skin talisman's disguise, which every player render (world,
 * first-person arm, inventory preview) reads. Resolved through the shared {@link PlayerSkinRenderCache} the same
 * way {@code ClientMannequin} resolves its profile, so a name is only looked up once and is cached alongside player
 * heads. The player's own skin shows until the lookup finishes, and stays if it fails. A mixin because players are
 * constructed by vanilla, so there's no subclass to override {@code getSkin} in.
 */
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerSkinTalismanMixin {
	@Inject(method = "getSkin", at = @At("HEAD"), cancellable = true)
	private void reticula$useDisguise(final CallbackInfoReturnable<PlayerSkin> cir) {
		final ResolvableProfile disguise = ((AbstractClientPlayer) (Object) this).getAttached(SkinTalismanNetworking.DISGUISE);
		if (disguise == null) {
			return;
		}
		final CompletableFuture<Optional<PlayerSkinRenderCache.RenderInfo>> lookup = Minecraft.getInstance().playerSkinRenderCache().lookup(disguise);
		if (lookup.isDone() && !lookup.isCompletedExceptionally()) {
			lookup.join().ifPresent(info -> cir.setReturnValue(info.playerSkin()));
		}
	}
}
