package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.player;
import static usa.reticula.commands.ReticulaCommands.say;
import static usa.reticula.commands.ReticulaCommands.target;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import usa.reticula.Reticula;

/** {@code /freeze}, {@code /vanish}, {@code /unvanish} and {@code /gm}. */
final class ControlCommands {
	private record Frozen(ServerLevel level, Vec3 position) {}

	/** Until thawed, or until the server restarts. */
	private static final Map<UUID, Frozen> FROZEN = new ConcurrentHashMap<>();
	private static final List<Holder<Attribute>> HELD = List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH, Attributes.GRAVITY);

	private static final List<ServerPlayer> JOINED = new ArrayList<>();

	/** There while vanished: the game mode to go back to. */
	private static final AttachmentType<String> VANISHED = AttachmentRegistry.create(Reticula.id("vanished"),
			builder -> builder.persistent(Codec.STRING).copyOnDeath());
	/** Vanished with {@code fake}: off the player list too, as if they had left. */
	private static final AttachmentType<Boolean> GONE = AttachmentRegistry.create(Reticula.id("vanished_fake"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	private ControlCommands() {}

	static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(ControlCommands::hold);
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> FROZEN.remove(entity.getUUID()));
		// The join event comes before the newcomer is sent the player list, so the correcting waits for the end of the tick.
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> JOINED.add(handler.player));
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			JOINED.forEach(ControlCommands::keepHidden);
			JOINED.clear();
		});
	}

	/** Hides the vanished from someone who has just joined, and hides them again if they are the one vanished. */
	private static void keepHidden(final ServerPlayer joined) {
		for (final ServerPlayer other : joined.level().getServer().getPlayerList().getPlayers()) {
			if (other != joined && other.getAttached(VANISHED) != null) {
				joined.connection.send(other.hasAttached(GONE) ? new ClientboundPlayerInfoRemovePacket(List.of(other.getUUID())) : disguise(other));
			}
		}
		if (joined.getAttached(VANISHED) != null) {
			sendOthers(joined, joined.hasAttached(GONE) ? new ClientboundPlayerInfoRemovePacket(List.of(joined.getUUID())) : disguise(joined));
		}
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("freeze").then(player().executes(ControlCommands::freeze)));
		dispatcher.register(literal("vanish")
				.executes(ControlCommands::vanish)
				.then(Commands.literal("fake").executes(ControlCommands::vanishFake)));
		dispatcher.register(literal("unvanish")
				.executes(context -> unvanish(context, false))
				.then(Commands.literal("fake").executes(context -> unvanish(context, true))));
		final LiteralArgumentBuilder<CommandSourceStack> gm = literal("gm");
		for (final GameType type : GameType.values()) {
			gm.then(Commands.literal(type.getName()).executes(context -> gameMode(context, type)));
		}
		dispatcher.register(gm);
	}

	private static int freeze(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "freeze");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		final String name = player.getGameProfile().name();
		if (FROZEN.remove(player.getUUID()) != null) {
			for (final Holder<Attribute> attribute : HELD) {
				player.getAttribute(attribute).removeModifier(Reticula.id("frozen"));
			}
			return say(owner, "Thawed " + name);
		}
		player.stopRiding();
		FROZEN.put(player.getUUID(), new Frozen(player.level(), player.position()));
		return say(owner, "Froze " + name + ". Run it again to thaw them.");
	}

	private static void hold(final MinecraftServer server) {
		FROZEN.forEach((id, frozen) -> {
			final ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player == null || !player.isAlive()) {
				return;
			}
			// Put back each tick in case they relogged, which forgets these.
			for (final Holder<Attribute> attribute : HELD) {
				final AttributeInstance instance = player.getAttribute(attribute);
				instance.addOrUpdateTransientModifier(new AttributeModifier(Reticula.id("frozen"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			}
			if (player.level() != frozen.level() || player.position().distanceToSqr(frozen.position()) > 0.01) {
				player.stopRiding();
				player.teleportTo(frozen.level(), frozen.position().x, frozen.position().y, frozen.position().z, Set.of(), player.getYRot(), player.getXRot(), true);
			}
		});
	}

	/**
	 * The game never sends a spectator to anyone who isn't one, so vanishing is being a spectator. What's left is the
	 * player list, where the others are told the old game mode, so the name isn't greyed out and slanted.
	 */
	private static int vanish(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "vanish");
		if (owner == null) {
			return 0;
		}
		if (owner.getAttached(VANISHED) != null) {
			reappear(owner);
			return say(owner, "You're visible again");
		}
		hide(owner);
		sendOthers(owner, disguise(owner));
		return say(owner, "You're vanished, and still on the player list. /unvanish to come back.");
	}

	private static int vanishFake(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "vanish");
		if (owner == null) {
			return 0;
		}
		if (owner.hasAttached(GONE)) {
			return say(owner, "You've already left, as far as they know");
		}
		if (owner.getAttached(VANISHED) == null) {
			hide(owner);
		}
		owner.setAttached(GONE, true);
		sendOthers(owner, new ClientboundPlayerInfoRemovePacket(List.of(owner.getUUID())));
		announce(owner, "multiplayer.player.left");
		return say(owner, "You're vanished and look to have left. /unvanish fake to come back.");
	}

	private static int unvanish(final CommandContext<CommandSourceStack> context, final boolean fake) {
		final ServerPlayer owner = owner(context, "unvanish");
		if (owner == null) {
			return 0;
		}
		if (owner.getAttached(VANISHED) == null) {
			return say(owner, "You aren't vanished");
		}
		final boolean gone = owner.hasAttached(GONE);
		reappear(owner);
		if (!fake) {
			return say(owner, "You're visible again");
		}
		if (!gone) {
			return say(owner, "You're visible again. No join message: you never left the list.");
		}
		announce(owner, "multiplayer.player.joined");
		return 1;
	}

	private static void hide(final ServerPlayer owner) {
		owner.setAttached(VANISHED, owner.gameMode().getName());
		owner.setGameMode(GameType.SPECTATOR);
		retrack(owner);
	}

	/** The same words and colour as the real thing. */
	private static void announce(final ServerPlayer player, final String key) {
		player.level().getServer().getPlayerList()
				.broadcastSystemMessage(Component.translatable(key, player.getDisplayName()).withStyle(ChatFormatting.YELLOW), false);
	}

	/**
	 * A player list update that says they're in the game mode they vanished from. The packet can only be made from
	 * the player as they are now, so it's written out, its last byte (the game mode) is changed, and it's read back.
	 */
	private static ClientboundPlayerInfoUpdatePacket disguise(final ServerPlayer player) {
		final GameType before = GameType.byName(player.getAttachedOrElse(VANISHED, ""), GameType.SURVIVAL);
		final RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
		ClientboundPlayerInfoUpdatePacket.STREAM_CODEC.encode(buffer,
				new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, player));
		buffer.setByte(buffer.writerIndex() - 1, (before == GameType.SPECTATOR ? GameType.SURVIVAL : before).getId());
		return ClientboundPlayerInfoUpdatePacket.STREAM_CODEC.decode(buffer);
	}

	private static void sendOthers(final ServerPlayer about, final Packet<?> packet) {
		for (final ServerPlayer other : about.level().getServer().getPlayerList().getPlayers()) {
			if (other != about) {
				other.connection.send(packet);
			}
		}
	}

	private static void reappear(final ServerPlayer owner) {
		final GameType before = GameType.byName(owner.getAttachedOrElse(VANISHED, ""), GameType.SURVIVAL);
		reappear(owner, before);
	}

	private static void reappear(final ServerPlayer owner, final GameType type) {
		final boolean gone = owner.hasAttached(GONE);
		owner.removeAttached(VANISHED);
		owner.removeAttached(GONE);
		// The list entry has to be back before the player is, or other games won't draw them.
		if (gone) {
			sendOthers(owner, ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(owner)));
		}
		owner.setGameMode(type);
		// Said again in case the mode didn't change, which would leave the others believing the disguise.
		sendOthers(owner, new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_GAME_MODE, owner));
		retrack(owner);
	}

	/**
	 * Who can see a player is only worked out again when one of them moves into another chunk section, so a change of
	 * game mode alone leaves them drawn, or missing, until then.
	 */
	private static void retrack(final ServerPlayer player) {
		final ServerChunkCache chunks = player.level().getChunkSource();
		chunks.removeEntity(player);
		chunks.addEntity(player);
	}

	private static int gameMode(final CommandContext<CommandSourceStack> context, final GameType type) {
		final ServerPlayer owner = owner(context, "gm");
		if (owner == null) {
			return 0;
		}
		if (owner.getAttached(VANISHED) != null && type != GameType.SPECTATOR) {
			reappear(owner, type);
		} else {
			owner.setGameMode(type);
		}
		return say(owner, "Game mode: " + type.getName());
	}
}
