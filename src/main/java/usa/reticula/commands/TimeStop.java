package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.say;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelPipeline;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.common.ServerboundPongPacket;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChatAckPacket;
import net.minecraft.network.protocol.game.ServerboundChatCommandSignedPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundChunkBatchReceivedPacket;
import net.minecraft.network.protocol.game.ServerboundConfigurationAcknowledgedPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.ping.ServerboundPingRequestPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import usa.reticula.Reticula;

/**
 * {@code /timestop}: players, mobs, projectiles and lit TNT near the owner hang where they are, and a stopped player's
 * connection throws away what their game sends. That is a handler in the connection's own pipeline, so no mixin.
 */
final class TimeStop {
	private static final int RADIUS = 32;
	private static final int SECONDS = 10;
	private static final String FILTER = "reticula_time_stop";

	/** What something was doing when it stopped, to be given back. */
	private record Held(Entity entity, Vec3 position, Vec3 velocity, float yaw, float pitch, boolean noGravity, boolean noAi, double fallDistance, int fuse) {}

	private static final Map<UUID, Held> HELD = new HashMap<>();
	private static int ticksLeft;

	/**
	 * Drops all of a player's packets but the ones that keep the connection alive and in step. Chat and signed commands
	 * are let through and refused later: each signature counts on the server having seen the one before.
	 */
	private static final class Filter extends ChannelInboundHandlerAdapter {
		@Override
		public void channelRead(final ChannelHandlerContext context, final Object packet) throws Exception {
			if (packet instanceof ServerboundKeepAlivePacket || packet instanceof ServerboundPongPacket || packet instanceof ServerboundPingRequestPacket
					|| packet instanceof ServerboundAcceptTeleportationPacket || packet instanceof ServerboundChunkBatchReceivedPacket
					|| packet instanceof ServerboundPlayerLoadedPacket || packet instanceof ServerboundChatAckPacket
					|| packet instanceof ServerboundChatSessionUpdatePacket || packet instanceof ServerboundConfigurationAcknowledgedPacket
					|| packet instanceof ServerboundChatPacket || packet instanceof ServerboundChatCommandSignedPacket) {
				super.channelRead(context, packet);
			}
		}
	}

	private TimeStop() {}

	static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(TimeStop::tick);
		ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> !HELD.containsKey(sender.getUUID()));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> release(handler.player.getUUID()));
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> releaseAll());
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		refuseWhenStopped(dispatcher, "me", "action");
		refuseWhenStopped(dispatcher, "say", "message");
		refuseWhenStopped(dispatcher, "teammsg", "message");
		dispatcher.register(literal("timestop")
				.executes(context -> stop(context, SECONDS))
				.then(Commands.argument("seconds", IntegerArgument.integer(1, 60))
						.executes(context -> stop(context, IntegerArgument.getInteger(context, "seconds")))));
	}

	/** True for someone whose chat and commands should do nothing. */
	static boolean stopped(final CommandSourceStack source) {
		return source.getPlayer() != null && HELD.containsKey(source.getPlayer().getUUID());
	}

	/** Swaps only what an already registered command runs, as the whisper log does for {@code /msg}. */
	private static void refuseWhenStopped(final CommandDispatcher<CommandSourceStack> dispatcher, final String name, final String argument) {
		final var command = dispatcher.getRoot().getChild(name).getChild(argument).getCommand();
		dispatcher.register(Commands.literal(name)
				.then(Commands.argument(argument, MessageArgument.message())
						.executes(context -> stopped(context.getSource()) ? 0 : command.run(context))));
	}

	private static int stop(final CommandContext<CommandSourceStack> context, final int seconds) {
		final ServerPlayer owner = owner(context, "timestop");
		if (owner == null) {
			return 0;
		}
		if (!HELD.isEmpty()) {
			releaseAll();
			return say(owner, "Time moves again");
		}
		final List<Entity> near = owner.level().getEntities(owner, new AABB(owner.blockPosition()).inflate(RADIUS),
				entity -> entity.isAlive() && entity.distanceToSqr(owner) <= (double) RADIUS * RADIUS
						&& (entity instanceof final ServerPlayer player ? !player.isSpectator() : entity instanceof Mob || entity instanceof Projectile || entity instanceof PrimedTnt));
		near.forEach(TimeStop::hold);
		ticksLeft = seconds * 20;
		return say(owner, near.isEmpty() ? "Nothing near enough to stop" : "Stopped " + near.size() + " for " + seconds + " seconds. /timestop ends it early.");
	}

	private static void hold(final Entity entity) {
		if (entity instanceof final ServerPlayer player) {
			player.stopRiding();
			player.stopFallFlying();
			player.stopUsingItem();
			player.closeContainer();
			final ChannelPipeline pipeline = player.connection.connection.channel.pipeline();
			pipeline.addBefore(pipeline.context(player.connection.connection).name(), FILTER, new Filter());
		}
		HELD.put(entity.getUUID(), new Held(entity, entity.position(), entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(), entity.isNoGravity(),
				entity instanceof final Mob mob && mob.isNoAi(), entity.fallDistance, entity instanceof final PrimedTnt tnt ? tnt.getFuse() : 0));
		entity.setNoGravity(true);
		if (entity instanceof final Mob mob) {
			mob.setNoAi(true);
		}
		entity.setDeltaMovement(Vec3.ZERO);
		entity.syncVelocity = true;
	}

	private static void tick(final MinecraftServer server) {
		if (HELD.isEmpty()) {
			return;
		}
		if (--ticksLeft <= 0) {
			releaseAll();
			return;
		}
		HELD.values().removeIf(held -> !held.entity().isAlive() && !(held.entity() instanceof ServerPlayer));
		for (final Held held : List.copyOf(HELD.values())) {
			final Entity entity = held.entity();
			entity.setDeltaMovement(Vec3.ZERO);
			if (entity instanceof final ServerPlayer player) {
				if (!player.isAlive()) {
					release(player.getUUID());
					continue;
				}
				// Their own game still moves them, so they're put back every tick, looking the same way.
				player.teleportTo(player.level(), held.position().x, held.position().y, held.position().z, Set.of(), held.yaw(), held.pitch(), true);
				// Left set from a jump, this gets them kicked for flying.
				player.connection.clientIsFloating = false;
			} else {
				if (entity.position().distanceToSqr(held.position()) > 1.0E-4) {
					entity.setPos(held.position());
				}
				if (entity instanceof final Creeper creeper) {
					creeper.setSwellDir(-1);
				}
				if (entity instanceof final PrimedTnt tnt) {
					tnt.setFuse(held.fuse());
				}
			}
		}
	}

	private static void releaseAll() {
		List.copyOf(HELD.keySet()).forEach(TimeStop::release);
	}

	private static void release(final UUID id) {
		final Held held = HELD.remove(id);
		if (held == null) {
			return;
		}
		final Entity entity = held.entity();
		entity.setNoGravity(held.noGravity());
		if (entity instanceof final Mob mob) {
			mob.setNoAi(held.noAi());
		}
		entity.setDeltaMovement(held.velocity());
		entity.fallDistance = held.fallDistance();
		entity.syncVelocity = true;
		if (entity instanceof final ServerPlayer player) {
			final ChannelPipeline pipeline = player.connection.connection.channel.pipeline();
			if (pipeline.get(FILTER) != null) {
				pipeline.remove(FILTER);
			}
			// Their screen ran ahead of everything that was thrown away.
			player.inventoryMenu.sendAllDataToRemote();
			player.connection.send(new ClientboundSetHeldSlotPacket(player.getInventory().getSelectedSlot()));
			player.onUpdateAbilities();
		}
	}
}
