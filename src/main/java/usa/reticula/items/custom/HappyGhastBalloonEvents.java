package usa.reticula.items.custom;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Abilities;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * Holding a {@link ReticulaItems#HAPPY_GHAST_BALLOON} in either hand grants creative-style flight ({@code mayfly}) at
 * a happy ghast's ridden pace; letting go of it takes flight away again, mid-air included.
 * <p>
 * Polled every server tick rather than driven from {@code Item.inventoryTick}, since that only runs while the stack
 * is still in the inventory - dropping it, or it being moved into a container, would otherwise never revoke flight.
 * {@link #GRANTED} remembers that the balloon (and not a game mode or another mod) is what turned flight on, so it
 * only ever takes back what it gave; it's persistent so a balloon flyer who logs out mid-flight isn't left with
 * permanent {@code mayfly} once they log back in without it.
 * <p>
 * {@link #FLYING_SPEED}: a ridden happy ghast tops out at {@code 3.9 * 0.05 * (0.05 * 5 / 3) / (1 - 0.91)} ≈ 0.18
 * blocks/tick ({@code HappyGhast.getRiddenInput}/{@code travel}); a flying player's top speed is
 * {@code 0.98 * flyingSpeed / (1 - 0.91)}, so 0.0165 matches it (vanilla's default 0.05 is ~3x faster).
 */
public final class HappyGhastBalloonEvents {
	public static final AttachmentType<Boolean> GRANTED = AttachmentRegistry.create(Reticula.id("happy_ghast_balloon_flight"),
			builder -> builder.persistent(Codec.BOOL));

	private static final float FLYING_SPEED = 0.0165F;
	private static final float DEFAULT_FLYING_SPEED = new Abilities().getFlyingSpeed();

	private HappyGhastBalloonEvents() {}

	public static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(HappyGhastBalloonEvents::onServerTick);
	}

	private static void onServerTick(final MinecraftServer server) {
		for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
			tick(player);
		}
	}

	private static void tick(final ServerPlayer player) {
		final boolean granted = player.hasAttached(GRANTED);
		final Abilities abilities = player.getAbilities();

		if (player.isCreative() || player.isSpectator()) {
			if (granted) {
				player.removeAttached(GRANTED);
				abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
				player.onUpdateAbilities();
			}
			return;
		}

		final boolean holding = player.getMainHandItem().is(ReticulaItems.HAPPY_GHAST_BALLOON)
				|| player.getOffhandItem().is(ReticulaItems.HAPPY_GHAST_BALLOON);

		if (holding && !granted && !abilities.mayfly) {
			player.setAttached(GRANTED, true);
			abilities.mayfly = true;
			abilities.setFlyingSpeed(FLYING_SPEED);
			player.onUpdateAbilities();
		} else if (!holding && granted) {
			player.removeAttached(GRANTED);
			abilities.mayfly = false;
			abilities.flying = false;
			abilities.setFlyingSpeed(DEFAULT_FLYING_SPEED);
			player.onUpdateAbilities();
		}
	}
}
