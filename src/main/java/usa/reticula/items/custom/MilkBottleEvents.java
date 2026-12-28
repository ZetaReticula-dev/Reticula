package usa.reticula.items.custom;

import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import usa.reticula.items.ReticulaItems;

/**
 * Cows give milk bottles to empty glass bottles, the way they give milk to buckets. Milk bottles are the dairy ingredient
 * in doughs, cocoa and cheesecakes; vanilla has no bottle-sized milk, so this fills the gap with a plain use-on-entity event.
 */
public final class MilkBottleEvents {
	public static void bootstrap() {
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			final ItemStack held = player.getItemInHand(hand);
			if (!held.is(Items.GLASS_BOTTLE) || !(entity instanceof Cow cow) || cow.isBaby() || player.isSpectator()) {
				return InteractionResult.PASS;
			}
			player.playSound(SoundEvents.COW_MILK, 1.0F, 1.0F);
			if (!level.isClientSide()) {
				held.consume(1, player);
				final ItemStack milk = new ItemStack(ReticulaItems.MILK_BOTTLE);
				if (held.isEmpty()) {
					player.setItemInHand(hand, milk);
				} else if (!player.getInventory().add(milk)) {
					net.minecraft.world.Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), milk);
				}
			}
			return InteractionResult.SUCCESS;
		});
	}

	private MilkBottleEvents() {
	}
}
