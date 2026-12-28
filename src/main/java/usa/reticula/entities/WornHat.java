package usa.reticula.entities;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import usa.reticula.Reticula;

/**
 * {@link #DISPLAYED} mirrors whatever is in a player's hat slot to every client, since the worn-items container
 * itself only reaches its owner (through {@code inventoryMenu}'s slot sync). Not persisted: the container is the
 * saved copy, and {@link PlayerWornItems} re-mirrors it each tick, which also covers login and respawn.
 * Same synced-attachment approach as {@code SkinTalismanNetworking.DISGUISE}.
 * <p>
 * {@link #displayedHeadItem} is what the player renderers read in place of the real head slot (see
 * {@code LivingEntityRendererWornHatMixin}/{@code HumanoidMobRendererWornHatMixin}), so a hat replaces the helmet
 * visually without touching its armor/enchantment effects.
 */
public final class WornHat {
	public static final AttachmentType<ItemStack> DISPLAYED = AttachmentRegistry.create(Reticula.id("worn_hat"),
			builder -> builder.syncWith(ItemStack.OPTIONAL_STREAM_CODEC, AttachmentSyncPredicate.all()));

	private WornHat() {}

	public static void bootstrap() {}

	public static void mirror(final ServerPlayer player) {
		final ItemStack hat = PlayerWornItems.of(player).getItem(PlayerWornItems.HAT);
		final ItemStack shown = player.getAttachedOrElse(DISPLAYED, ItemStack.EMPTY);
		if (ItemStack.matches(hat, shown)) {
			return;
		}
		if (hat.isEmpty()) {
			player.removeAttached(DISPLAYED);
		} else {
			player.setAttached(DISPLAYED, hat.copy());
		}
	}

	public static ItemStack displayedHeadItem(final LivingEntity entity, final EquipmentSlot slot, final ItemStack headSlot) {
		if (slot != EquipmentSlot.HEAD || !(entity instanceof Player)) {
			return headSlot;
		}
		final ItemStack hat = entity.getAttachedOrElse(DISPLAYED, ItemStack.EMPTY);
		return hat.isEmpty() ? headSlot : hat;
	}
}
