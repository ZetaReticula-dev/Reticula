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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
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

/** {@code /freeze}, {@code /vanish} and {@code /gm}. */
final class ControlCommands {
	private record Frozen(ServerLevel level, Vec3 position) {}

	/** Until thawed, or until the server restarts. */
	private static final Map<UUID, Frozen> FROZEN = new ConcurrentHashMap<>();
	private static final List<Holder<Attribute>> HELD = List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH, Attributes.GRAVITY);

	/** There while vanished: the game mode to go back to. */
	private static final AttachmentType<String> VANISHED = AttachmentRegistry.create(Reticula.id("vanished"),
			builder -> builder.persistent(Codec.STRING).copyOnDeath());

	private ControlCommands() {}

	static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(ControlCommands::hold);
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> FROZEN.remove(entity.getUUID()));
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			final ServerPlayer joined = handler.player;
			for (final ServerPlayer other : server.getPlayerList().getPlayers()) {
				if (other != joined && other.getAttached(VANISHED) != null) {
					joined.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(other.getUUID())));
				}
			}
			if (joined.getAttached(VANISHED) != null) {
				unlist(joined);
			}
		});
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("freeze").then(player().executes(ControlCommands::freeze)));
		dispatcher.register(literal("vanish").executes(ControlCommands::vanish));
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
	 * The game never sends a spectator to anyone who isn't one, so vanishing is being a spectator who is also off the
	 * other players' lists.
	 */
	private static int vanish(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "vanish");
		if (owner == null) {
			return 0;
		}
		final String before = owner.getAttached(VANISHED);
		if (before != null) {
			reappear(owner, GameType.byName(before, GameType.SURVIVAL));
			return say(owner, "You're visible again");
		}
		owner.setAttached(VANISHED, owner.gameMode().getName());
		owner.setGameMode(GameType.SPECTATOR);
		retrack(owner);
		unlist(owner);
		return say(owner, "You're vanished. /vanish again to come back.");
	}

	private static void unlist(final ServerPlayer hidden) {
		for (final ServerPlayer other : hidden.level().getServer().getPlayerList().getPlayers()) {
			if (other != hidden) {
				other.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(hidden.getUUID())));
			}
		}
	}

	private static void reappear(final ServerPlayer owner, final GameType type) {
		owner.removeAttached(VANISHED);
		// The list entry has to be back before the player is, or other games won't draw them.
		for (final ServerPlayer other : owner.level().getServer().getPlayerList().getPlayers()) {
			if (other != owner) {
				other.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(owner)));
			}
		}
		owner.setGameMode(type);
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
