package usa.reticula.items.custom;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.ItemStack;

import usa.reticula.items.ReticulaItems;

/**
 * Hands every player the Field Guide the first time they join a world, so the slowed early game always comes with
 * its own instructions (the way Raspberry Flavoured and many packs give a starter book). A plain entity tag marks
 * players who already got one; vanilla saves entity tags with the player, so a lost or dropped guide isn't replaced
 * (it has a recipe for that).
 */
public final class FieldGuideEvents {
	private static final String GIVEN_TAG = "reticula.field_guide_given";

	public static void bootstrap() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> giveOnce(handler.player));
	}

	private static void giveOnce(final ServerPlayer player) {
		if (!player.addTag(GIVEN_TAG)) {
			return;
		}
		final ItemStack guide = new ItemStack(ReticulaItems.FIELD_GUIDE);
		player.getInventory().placeItemBackInInventory(guide, Prediction.SERVER_ONLY);
	}

	private FieldGuideEvents() {
	}
}
