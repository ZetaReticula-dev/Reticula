package usa.reticula.entities;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * {@link #DISPLAYED} tells every client whether a player has a tool belt in their belt slot, so
 * {@code ToolBeltLayer} can draw it. Same mirror-each-tick approach as {@link WornHat}, but only a flag: syncing the
 * stack itself would send the belt's nine stored tools to every nearby client.
 */
public final class WornToolBelt {
	public static final AttachmentType<Boolean> DISPLAYED = AttachmentRegistry.create(Reticula.id("worn_tool_belt"),
			builder -> builder.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

	private WornToolBelt() {}

	public static void bootstrap() {}

	public static void mirror(final ServerPlayer player) {
		final boolean worn = PlayerWornItems.of(player).getItem(PlayerWornItems.BELT).is(ReticulaItems.TOOL_BELT);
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
