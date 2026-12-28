package usa.reticula.items.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import usa.reticula.Reticula;

/**
 * The stamina a {@link GliderItem} runs on. Gliding drains it; it refills on the ground, in water or while riding, but
 * never in mid-air, so letting go for a moment doesn't stretch a flight. Running dry marks the player
 * {@link #exhausted}: the glider won't open again until the wheel is completely full.
 * <p>
 * The server owns it. A player without {@link #ATTACHMENT} is at full stamina, which is also why it isn't copied on
 * death; it is persistent so relogging doesn't refill it.
 */
public record GliderStamina(int amount, boolean exhausted) {
	/** Ticks of gliding on a full wheel. */
	public static final int MAX = 200;
	private static final int REFILL_PER_TICK = 2;
	private static final GliderStamina FULL = new GliderStamina(MAX, false);

	private static final Codec<GliderStamina> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.intRange(0, MAX).fieldOf("amount").forGetter(GliderStamina::amount),
			Codec.BOOL.fieldOf("exhausted").forGetter(GliderStamina::exhausted)
	).apply(i, GliderStamina::new));
	private static final StreamCodec<ByteBuf, GliderStamina> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, GliderStamina::amount,
			ByteBufCodecs.BOOL, GliderStamina::exhausted,
			GliderStamina::new);

	public static final AttachmentType<GliderStamina> ATTACHMENT = AttachmentRegistry.create(Reticula.id("glider_stamina"),
			builder -> builder.persistent(CODEC).syncWith(STREAM_CODEC, AttachmentSyncPredicate.targetOnly()));

	public static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(GliderStamina::tick));
	}

	public static GliderStamina of(final Player player) {
		return player.getAttachedOrElse(ATTACHMENT, FULL);
	}

	private static void tick(final ServerPlayer player) {
		if (GliderItem.isGliding(player)) {
			if (!player.hasInfiniteMaterials()) {
				drain(player);
			}
		} else if (player.hasAttached(ATTACHMENT) && (player.onGround() || player.isInWater() || player.isPassenger())) {
			refill(player);
		}
	}

	private static void drain(final ServerPlayer player) {
		final int left = Math.max(0, of(player).amount - 1);
		player.setAttached(ATTACHMENT, new GliderStamina(left, left == 0));
		if (left == 0) {
			player.stopUsingItem();
		}
	}

	private static void refill(final ServerPlayer player) {
		final GliderStamina stamina = of(player);
		final int amount = stamina.amount + REFILL_PER_TICK;
		if (amount >= MAX) {
			player.removeAttached(ATTACHMENT);
		} else {
			player.setAttached(ATTACHMENT, new GliderStamina(amount, stamina.exhausted));
		}
	}
}
