package usa.reticula.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import usa.reticula.Reticula;

/** The server owner's private commands. They ask for no operator level, only for the owner's name. */
public final class ReticulaCommands {
	/** Only proves who it is on a server with {@code online-mode=true}. */
	private static final String OWNER = "ZetaReticula";

	private ReticulaCommands() {}

	/** Asked of Fabric's permission API, because the game only takes permission checks as a command's requirement. */
	private static final Identifier PERMISSION = Reticula.id("owner");

	public static void bootstrap() {
		PermissionEvents.ON_REQUEST.register(new PermissionEvents.OnRequest() {
			@Override
			@SuppressWarnings("unchecked")
			public <T> T handlePermissionRequest(final PermissionContext context, final PermissionNode<T> node) {
				return node.key().equals(PERMISSION) && context.type() == PermissionContext.Type.PLAYER && OWNER.equals(context.get(PermissionContext.NAME))
						? (T) Boolean.TRUE
						: null;
			}
		});
		DeathRecords.bootstrap();
		TravelCommands.bootstrap();
		ControlCommands.bootstrap();
		ContainerLog.bootstrap();
		SurvivalCommands.bootstrap();
		TimeStop.bootstrap();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			DeathRecords.register(dispatcher);
			WhisperLog.register(dispatcher);
			TravelCommands.register(dispatcher);
			ControlCommands.register(dispatcher);
			FunCommands.register(dispatcher, registryAccess);
			InventoryCommands.register(dispatcher);
			ContainerLog.register(dispatcher);
			SurvivalCommands.register(dispatcher);
			TimeStop.register(dispatcher);
		});
	}

	static boolean isOwner(final ServerPlayer player) {
		return player.getGameProfile().name().equals(OWNER);
	}

	static Predicate<CommandSourceStack> ownerOnly() {
		return PermissionPredicates.require(PERMISSION, false);
	}

	private static boolean isOwner(final CommandSourceStack source) {
		return source.getPlayer() != null && isOwner(source.getPlayer());
	}

	/**
	 * The owner, if they typed this themselves. {@code /execute as} would let an operator borrow their name, so a
	 * command that arrived that way is turned down.
	 */
	static ServerPlayer owner(final CommandContext<CommandSourceStack> context, final String command) {
		return isOwner(context.getSource()) && (context.getInput().replaceFirst("^/", "") + " ").startsWith(command + " ")
				? context.getSource().getPlayer()
				: null;
	}

	/** Tab completion for an argument that is a plain name, so that it can also be somebody who isn't on. */
	static SuggestionProvider<CommandSourceStack> onlineNames() {
		return SuggestionProviders.serverOnly((server, context, builder) -> {
			for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
				final String name = player.getGameProfile().name();
				if (name.regionMatches(true, 0, builder.getRemaining(), 0, builder.getRemaining().length())) {
					builder.suggest(name);
				}
			}
			return builder.buildFuture();
		});
	}

	static LiteralArgumentBuilder<CommandSourceStack> literal(final String name) {
		return Commands.literal(name).requires(ownerOnly());
	}

	static RequiredArgumentBuilder<CommandSourceStack, EntitySelector> player() {
		return Commands.argument("player", EntityArgument.player());
	}

	/** Not {@code EntityArgument.getPlayer}: it wants operator level for selectors, which the owner may not have. */
	static ServerPlayer target(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		return context.getArgument("player", EntitySelector.class)
				.findSinglePlayer(context.getSource().withPermission(LevelBasedPermissionSet.GAMEMASTER));
	}

	/** Only to the owner: command feedback would be shown to operators as well. */
	static int say(final ServerPlayer owner, final String message) {
		owner.sendSystemMessage(Component.literal(message));
		return 1;
	}
}
