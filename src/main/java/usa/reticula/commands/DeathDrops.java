package usa.reticula.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import usa.reticula.Reticula;

/**
 * Marks what a player drops by dying, so that once {@code /restoreinv} has given a death back, the items still lying
 * on the ground from it are deleted. The mark is saved on the item, so one in an unloaded chunk goes when it next
 * loads. Items already picked up are not followed.
 */
public final class DeathDrops {
	private static final AttachmentType<UUID> DEATH = AttachmentRegistry.create(Reticula.id("dropped_by_death"),
			builder -> builder.persistent(UUIDUtil.CODEC));

	/** The deaths that have been given back, saved with the overworld. */
	private static final AttachmentType<List<UUID>> RESTORED = AttachmentRegistry.create(Reticula.id("restored_deaths"),
			builder -> builder.persistent(UUIDUtil.CODEC.listOf()));

	/** Each player's current death. Only read while they are dead. */
	private static final Map<UUID, UUID> DYING = new ConcurrentHashMap<>();

	private DeathDrops() {}

	static void dying(final ServerPlayer player, final UUID death) {
		DYING.put(player.getUUID(), death);
	}

	static void notDying(final ServerPlayer player) {
		DYING.remove(player.getUUID());
	}

	static void restored(final MinecraftServer server, final UUID death) {
		final List<UUID> restored = new ArrayList<>(server.overworld().getAttachedOrElse(RESTORED, List.of()));
		restored.add(death);
		server.overworld().setAttached(RESTORED, List.copyOf(restored));
	}

	public static void mark(final LivingEntity entity, final ItemEntity drop) {
		if (drop != null && entity instanceof final ServerPlayer player && player.isDeadOrDying()) {
			final UUID death = DYING.get(player.getUUID());
			if (death != null) {
				drop.setAttached(DEATH, death);
			}
		}
	}

	/** Whether this item's death has been given back, so it should no longer exist. */
	public static boolean isRestored(final ItemEntity item) {
		final UUID death = item.getAttached(DEATH);
		return death != null && item.level() instanceof final ServerLevel level
				&& level.getServer().overworld().getAttachedOrElse(RESTORED, List.of()).contains(death);
	}

	/** Stacks merge only with others from the same death, or one mark would swallow items it does not cover. */
	public static boolean sameDeath(final ItemEntity first, final ItemEntity second) {
		final UUID death = first.getAttached(DEATH);
		return death == null ? second.getAttached(DEATH) == null : death.equals(second.getAttached(DEATH));
	}
}
