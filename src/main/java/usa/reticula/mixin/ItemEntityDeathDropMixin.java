package usa.reticula.mixin;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import usa.reticula.commands.DeathDrops;

/** Deletes dropped items whose death has been given back. See {@link DeathDrops}. */
@Mixin(ItemEntity.class)
abstract class ItemEntityDeathDropMixin {
	@Inject(method = {"tick", "playerTouch"}, at = @At("HEAD"), cancellable = true)
	private void reticula$deleteRestored(final CallbackInfo info) {
		final ItemEntity item = (ItemEntity) (Object) this;
		if (DeathDrops.isRestored(item)) {
			item.discard();
			info.cancel();
		}
	}

	@Inject(method = "tryToMerge", at = @At("HEAD"), cancellable = true)
	private void reticula$keepDeathsApart(final ItemEntity other, final CallbackInfo info) {
		if (!DeathDrops.sameDeath((ItemEntity) (Object) this, other)) {
			info.cancel();
		}
	}
}
