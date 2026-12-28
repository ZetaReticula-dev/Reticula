package usa.reticula.entities;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * {@link #DISPLAYED} tells every client whether a player has a backpack in their back slot, so {@code BackpackLayer}
 * can draw it. Same flag-only mirror as {@link WornToolBelt}: syncing the stack would send its 27 stored items to
 * every nearby client.
 */
public final class WornBackpack {
	public static final AttachmentType<Boolean> DISPLAYED = AttachmentRegistry.create(Reticula.id("worn_backpack"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	private WornBackpack() {}

	public static void bootstrap() {}

	public static void mirror(final ServerPlayer player) {
		final boolean worn = PlayerWornItems.of(player).getItem(PlayerWornItems.BACK).is(ReticulaItems.BACKPACK);
		if (worn == player.hasAttached(DISPLAYED)) {
			return;
		}
		if (worn) {
			player.setAttached(DISPLAYED, true);
		} else {
			player.removeAttached(DISPLAYED);
		}
	}
}
