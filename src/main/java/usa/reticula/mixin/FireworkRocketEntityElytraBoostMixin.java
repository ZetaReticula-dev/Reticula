package usa.reticula.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.entities.ElytraRocketBoost;

/**
 * Extends {@link FireworkRocketEntity#tick()} to tell the entity it is attached to that it was rocket-boosted this
 * tick, so {@code LivingEntityElytraRocketMixin} can charge elytra durability by distance instead of time. The rocket
 * is the only side that knows a boost is happening ({@code attachedToEntity} is private and one-way).
 */
@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEntityElytraBoostMixin {
	@Shadow
	private @Nullable LivingEntity attachedToEntity;

	@Inject(method = "tick", at = @At("TAIL"))
	private void reticula$markElytraBoost(final CallbackInfo ci) {
		final LivingEntity boosted = this.attachedToEntity;
		if (boosted != null && !boosted.level().isClientSide() && boosted.isFallFlying()) {
			((ElytraRocketBoost) boosted).reticula$markRocketBoosted();
		}
	}
}
