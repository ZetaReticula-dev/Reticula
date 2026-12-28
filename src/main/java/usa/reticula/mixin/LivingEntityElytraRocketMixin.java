package usa.reticula.mixin;

import java.util.List;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.entities.ElytraRocketBoost;
import usa.reticula.gamerules.ReticulaGameRules;

/**
 * Extends {@link LivingEntity#updateFallFlying()} so rocket-boosted gliding costs durability by distance rather than
 * time. Vanilla charges 1 durability per second of gliding regardless of speed, which makes rockets (~3x glide speed)
 * the cheapest way to cover ground. While {@code FireworkRocketEntityElytraBoostMixin} reports a boost, the vanilla
 * per-second charge is skipped and the glider is charged {@code distance / elytraRocketReferenceSpeed} instead, i.e.
 * the seconds plain gliding would have needed to cover the same ground.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityElytraRocketMixin implements ElytraRocketBoost {
	/**
	 * Faster than any real elytra flight (a straight dive tops out near 4 blocks/tick); a larger jump between ticks is
	 * a teleport, not flight, and must not be charged.
	 */
	@Unique
	private static final double reticula$MAX_TICK_DISTANCE = 8.0;

	@Unique
	private long reticula$rocketBoostTick = Long.MIN_VALUE;
	@Unique
	private long reticula$lastBoostedPosTick = Long.MIN_VALUE;
	@Unique
	private @Nullable Vec3 reticula$lastBoostedPos;
	@Unique
	private double reticula$pendingRocketDamage;

	@Override
	public void reticula$markRocketBoosted() {
		this.reticula$rocketBoostTick = ((LivingEntity) (Object) this).level().getGameTime();
	}

	/**
	 * Players tick from their connection and rockets from the level's entity loop, so either can run first in a given
	 * tick; a stamp from the previous tick still counts.
	 */
	@Unique
	private boolean reticula$isRocketBoosted(final long gameTime) {
		return this.reticula$rocketBoostTick >= gameTime - 1;
	}

	@WrapWithCondition(method = "updateFallFlying", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
	private boolean reticula$skipTimeChargeWhileBoosted(final ItemStack stack, final int amount, final LivingEntity owner,
			final EquipmentSlot slot) {
		return !this.reticula$isRocketBoosted(owner.level().getGameTime());
	}

	@Inject(method = "updateFallFlying", at = @At("TAIL"))
	private void reticula$chargeRocketDistance(final CallbackInfo ci) {
		final LivingEntity self = (LivingEntity) (Object) this;
		if (!(self.level() instanceof final ServerLevel level)) {
			return;
		}

		final long gameTime = level.getGameTime();
		if (!this.reticula$isRocketBoosted(gameTime)) {
			this.reticula$lastBoostedPos = null;
			return;
		}

		// Measured from actual position: a server player's delta movement isn't authoritative, its position is.
		final Vec3 pos = self.position();
		final Vec3 lastPos = this.reticula$lastBoostedPos;
		final boolean continuous = lastPos != null && this.reticula$lastBoostedPosTick == gameTime - 1;
		this.reticula$lastBoostedPos = pos;
		this.reticula$lastBoostedPosTick = gameTime;
		if (!continuous) {
			return;
		}

		final double distance = pos.distanceTo(lastPos);
		if (distance > reticula$MAX_TICK_DISTANCE) {
			return;
		}

		final int referenceSpeed = level.getGameRules().get(ReticulaGameRules.ELYTRA_ROCKET_REFERENCE_SPEED);
		this.reticula$pendingRocketDamage += distance / referenceSpeed;
		final int whole = (int) this.reticula$pendingRocketDamage;
		if (whole <= 0) {
			return;
		}
		this.reticula$pendingRocketDamage -= whole;

		final List<EquipmentSlot> gliderSlots = EquipmentSlot.VALUES.stream()
				.filter(slot -> LivingEntity.canGlideUsing(self.getItemBySlot(slot), slot))
				.toList();
		if (gliderSlots.isEmpty()) {
			return;
		}
		final EquipmentSlot slot = Util.getRandom(gliderSlots, self.getRandom());
		final ItemStack glider = self.getItemBySlot(slot);
		// Vanilla never breaks a glider mid-flight (canGlideUsing stops at 1 durability left); keep that.
		final int damage = Math.min(whole, glider.getMaxDamage() - glider.getDamageValue() - 1);
		if (damage > 0) {
			glider.hurtAndBreak(damage, self, slot);
		}
	}
}
