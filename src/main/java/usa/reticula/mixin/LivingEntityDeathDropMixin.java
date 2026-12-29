package usa.reticula.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import usa.reticula.commands.DeathDrops;

/** Every way a player's items drop goes through here, so this is where death drops are marked. */
@Mixin(LivingEntity.class)
abstract class LivingEntityDeathDropMixin {
	@Inject(method = "createItemStackToDrop", at = @At("RETURN"))
	private void reticula$markDeathDrop(final ItemStack stack, final boolean randomly, final boolean thrownFromHand,
			final CallbackInfoReturnable<ItemEntity> info) {
		DeathDrops.mark((LivingEntity) (Object) this, info.getReturnValue());
	}
}
