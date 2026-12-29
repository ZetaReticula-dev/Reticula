package usa.reticula.commands;

import com.mojang.brigadier.context.CommandContext;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionEvents;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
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
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			DeathRecords.register(dispatcher);
			WhisperLog.register(dispatcher);
		});
	}

	static Predicate<CommandSourceStack> ownerOnly() {
		return PermissionPredicates.require(PERMISSION, false);
	}

	private static boolean isOwner(final CommandSourceStack source) {
		final ServerPlayer player = source.getPlayer();
		return player != null && player.getGameProfile().name().equals(OWNER);
	}

	/**
	 * The owner, if they typed this themselves. {@code /execute as} would let an operator borrow their name, so a
	 * command that arrived that way is turned down.
	 */
	static ServerPlayer owner(final CommandContext<CommandSourceStack> context, final String command) {
		return isOwner(context.getSource()) && context.getInput().replaceFirst("^/", "").startsWith(command + " ")
				? context.getSource().getPlayer()
				: null;
	}
}
