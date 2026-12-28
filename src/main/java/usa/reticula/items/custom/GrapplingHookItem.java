package usa.reticula.items.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import usa.reticula.entities.custom.GrapplingHook;

/**
 * Hold use to fire a {@link GrapplingHook} and swing on it; let go to release. Shaped like vanilla's {@code BowItem}
 * (start using in {@code use}, act in {@code releaseUsing}) rather than the lashing potato's fishing-rod toggle, so the
 * swing lasts exactly as long as the button is held.
 */
public class GrapplingHookItem extends Item {
	private static final int USE_DURATION = 72000;

	public GrapplingHookItem(final Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack itemStack = player.getItemInHand(hand);
		if (level instanceof final ServerLevel serverLevel) {
			GrapplingHook.getAll(serverLevel, player).forEach(GrapplingHook::discard);
			itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			Projectile.spawnProjectile(new GrapplingHook(level, player), serverLevel, itemStack);
		} else {
			final GrapplingHook hook = GrapplingHook.get(player);
			if (hook != null) {
				hook.discard();
			}
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.6F,
				0.6F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		player.awardStat(Stats.ITEM_USED.get(this));
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(final ItemStack itemStack, final LivingEntity user) {
		return USE_DURATION;
	}

	@Override
	public boolean releaseUsing(final ItemStack itemStack, final Level level, final LivingEntity entity, final int remainingTime) {
		if (!(entity instanceof final Player player)) {
			return false;
		}
		if (level instanceof final ServerLevel serverLevel) {
			GrapplingHook.getAll(serverLevel, player).forEach(hook -> hook.release(player));
		} else {
			final GrapplingHook hook = GrapplingHook.get(player);
			if (hook != null) {
				hook.release(player);
			}
		}
		level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F,
				0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		return true;
	}
}
