package usa.reticula.items.custom;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.level.block.SuspiciousEffectHolder;

/**
 * Half the time a player hits someone wearing a flower crown, the wearer gets the effect that flower gives in a
 * suspicious stew. As in Nekoma's Fixed, but never for longer than the stew: five seconds of saturation is a full meal.
 */
public final class FlowerCrownEvents {
	private static final float CHANCE = 0.5F;
	private static final int MAX_TICKS = 100;

	private FlowerCrownEvents() {}

	public static void bootstrap() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
			if (!blocked && source.getDirectEntity() instanceof Player
					&& entity.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof final FlowerCrownItem crown
					&& entity.getRandom().nextFloat() < CHANCE) {
				applyFlower(entity, crown);
			}
		});
	}

	private static void applyFlower(final LivingEntity wearer, final FlowerCrownItem crown) {
		final SuspiciousEffectHolder flower = SuspiciousEffectHolder.tryGet(crown.flower());
		if (flower == null) {
			return;
		}
		for (final SuspiciousStewEffects.Entry entry : flower.getSuspiciousEffects().effects()) {
			wearer.addEffect(new MobEffectInstance(entry.effect(), Math.min(entry.duration(), MAX_TICKS)));
		}
	}
}
