package usa.reticula.commands;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

/** The server owner's private commands. They ask for no operator level, only for the owner's name. */
public final class ReticulaCommands {
	/** Only proves who it is on a server with {@code online-mode=true}. */
	private static final String OWNER = "ZetaReticula";

	private ReticulaCommands() {}

	public static void bootstrap() {
		DeathRecords.bootstrap();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			DeathRecords.register(dispatcher);
			WhisperLog.register(dispatcher);
		});
	}

	static boolean isOwner(final CommandSourceStack source) {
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
