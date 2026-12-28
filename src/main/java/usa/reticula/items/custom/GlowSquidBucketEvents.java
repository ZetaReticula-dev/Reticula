package usa.reticula.items.custom;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Catches glow squids with a water bucket, the way fish and axolotls do it in their own {@code mobInteract}. Glow
 * squids don't override {@code mobInteract}, so this runs from Fabric's {@link UseEntityCallback} instead, which fires
 * on both sides just before {@code Player.interactOn} reaches the entity. The spectator and alive checks are the ones
 * {@code interactOn} and {@code Mob.interact} would have made before calling {@code mobInteract}.
 * <p>
 * The squid's {@link Bucketable} side (what's saved into the bucket and restored on release) is
 * {@code GlowSquidBucketableMixin}.
 */
public final class GlowSquidBucketEvents {
	private GlowSquidBucketEvents() {}

	public static void bootstrap() {
		UseEntityCallback.EVENT.register(GlowSquidBucketEvents::onUseEntity);
	}

	private static InteractionResult onUseEntity(final Player player, final Level level, final InteractionHand hand, final Entity entity,
			final EntityHitResult hitResult) {
		if (player.isSpectator() || !(entity instanceof GlowSquid) || !entity.isAlive()) {
			return InteractionResult.PASS;
		}
		final Object squid = entity;
		return Bucketable.bucketMobPickup(player, hand, (LivingEntity & Bucketable) squid).orElse(InteractionResult.PASS);
	}
}
