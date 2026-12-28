package usa.reticula.items.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import usa.reticula.entities.custom.LashingPotatoHook;

/**
 * Port of the 24w14potato {@code LashingPotatoItem}, shaped like vanilla's {@code FishingRodItem}: using it casts a
 * {@link LashingPotatoHook}, using it again with a hook out reels the hook back in. Only casting costs durability.
 */
public class LashingPotatoItem extends Item {
	public LashingPotatoItem(final Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
		final ItemStack itemStack = player.getItemInHand(hand);
		final LashingPotatoHook hook = LashingPotatoHook.get(player);
		final boolean hooked = level instanceof final ServerLevel serverLevel
				? !LashingPotatoHook.getAll(serverLevel, player).isEmpty()
				: hook != null;
		if (hooked) {
			if (level instanceof final ServerLevel serverLevel) {
				LashingPotatoHook.getAll(serverLevel, player).forEach(LashingPotatoHook::discard);
			} else if (hook != null) {
				hook.discard();
			}
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F,
					0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			itemStack.causeUseVibration(player, GameEvent.ITEM_INTERACT_FINISH);
		} else {
			if (!level.isClientSide()) {
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}
			level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.NEUTRAL, 0.5F,
					0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
			if (level instanceof final ServerLevel serverLevel) {
				Projectile.spawnProjectile(new LashingPotatoHook(level, player), serverLevel, itemStack);
			}
			player.awardStat(Stats.ITEM_USED.get(this));
			itemStack.causeUseVibration(player, GameEvent.ITEM_INTERACT_START);
		}
		return InteractionResult.SUCCESS;
	}
}
