package usa.reticula.entities;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;

import usa.reticula.Reticula;

/**
 * The belt, back, and hat slots every player carries. Kept as its own container rather than growing vanilla's
 * {@code Inventory}, whose 41-slot layout is hardcoded across networking, menus, and save data.
 * <p>
 * Stored as a persistent {@link #ATTACHMENT}, so Fabric saves it with the player and carries it across
 * {@code ServerPlayer.restoreFrom} ({@code copyOnDeath}: always on returning from the End, and on respawn too;
 * {@link #dropOnDeath} has already emptied it whenever vanilla would drop the inventory). The attachment object can be
 * replaced (loading, respawn), so nothing should hold on to the returned container: {@code InventoryMenu}'s slots go
 * through {@link WornItemsContainer}, which looks it up on every access.
 */
public final class PlayerWornItems {
	public static final int BELT = 0;
	public static final int BACK = 1;
	public static final int HAT = 2;
	public static final int SIZE = 3;

	/** Slot-indexed the way {@code PlayerEnderChestContainer} saves, skipping empty slots. */
	private static final Codec<SimpleContainer> CODEC = ItemStackWithSlot.CODEC.listOf().xmap(PlayerWornItems::fromSaved, PlayerWornItems::toSaved);

	public static final AttachmentType<SimpleContainer> ATTACHMENT = AttachmentRegistry.create(Reticula.id("worn_items"),
			builder -> builder.initializer(() -> new SimpleContainer(SIZE)).persistent(CODEC).copyOnDeath());

	private PlayerWornItems() {}

	public static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(PlayerWornItems::mirrorAll);
		ServerLivingEntityEvents.AFTER_DEATH.register(PlayerWornItems::dropOnDeath);
	}

	public static SimpleContainer of(final Player player) {
		return player.getAttachedOrCreate(ATTACHMENT);
	}

	private static SimpleContainer fromSaved(final List<ItemStackWithSlot> saved) {
		final SimpleContainer worn = new SimpleContainer(SIZE);
		for (final ItemStackWithSlot item : saved) {
			if (item.isValidInContainer(SIZE)) {
				worn.setItem(item.slot(), item.stack());
			}
		}
		return worn;
	}

	private static List<ItemStackWithSlot> toSaved(final SimpleContainer worn) {
		final List<ItemStackWithSlot> saved = new ArrayList<>();
		for (int i = 0; i < worn.getContainerSize(); i++) {
			final ItemStack stack = worn.getItem(i);
			if (!stack.isEmpty()) {
				saved.add(new ItemStackWithSlot(i, stack.copy()));
			}
		}
		return saved;
	}

	/**
	 * Re-mirrors the hat, belt and back slots into {@link WornHat#DISPLAYED}, {@link WornToolBelt#DISPLAYED} and
	 * {@link WornBackpack#DISPLAYED} once a tick,
	 * rather than hooking every path that can change a slot (clicks, creative packets, hotbar swaps, commands, death).
	 */
	private static void mirrorAll(final MinecraftServer server) {
		for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
			WornHat.mirror(player);
			WornToolBelt.mirror(player);
			WornBackpack.mirror(player);
		}
	}

	/**
	 * Same rules as vanilla's {@code Player.dropEquipment} for the main inventory: nothing with {@code keepInventory},
	 * nothing for spectators ({@code Player.die} skips the loot drop for them), and Curse of Vanishing items are
	 * destroyed instead of dropped.
	 */
	private static void dropOnDeath(final LivingEntity entity, final DamageSource source) {
		if (!(entity instanceof final ServerPlayer player) || player.isSpectator()) {
			return;
		}
		final ServerLevel level = player.level();
		if (level.getGameRules().get(GameRules.KEEP_INVENTORY)) {
			return;
		}
		final SimpleContainer worn = of(player);
		for (int i = 0; i < worn.getContainerSize(); i++) {
			final ItemStack stack = worn.removeItemNoUpdate(i);
			if (stack.isEmpty() || EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
				continue;
			}
			final ItemEntity drop = player.createItemStackToDrop(stack, true, false);
			if (drop != null) {
				level.addFreshEntity(drop);
			}
		}
	}
}
