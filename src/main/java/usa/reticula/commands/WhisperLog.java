package usa.reticula.commands;

import com.google.gson.Gson;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.MessageArgument;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import usa.reticula.Reticula;

/**
 * Writes every {@code /msg} between players to {@code whisper_logs/} in the server folder, one file a day and one
 * message a line, and {@code /whispers} reads the last day back.
 */
final class WhisperLog {
	private static final Gson GSON = new Gson();
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault());

	private record Whisper(String time, String from, String to, String message) {}

	private WhisperLog() {}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		logMessages(dispatcher);
		final SuggestionProvider<CommandSourceStack> online = SuggestionProviders.serverOnly((server, context, builder) -> {
			for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
				final String name = player.getGameProfile().name();
				if (name.regionMatches(true, 0, builder.getRemaining(), 0, builder.getRemaining().length())) {
					builder.suggest(name);
				}
			}
			return builder.buildFuture();
		});
		// Plain words, not player selectors, so that someone who has logged off can still be looked up.
		dispatcher.register(Commands.literal("whispers")
				.requires(ReticulaCommands.ownerOnly())
				.then(Commands.argument("sender", StringArgument.word()).suggests(online)
						.then(Commands.argument("receiver", StringArgument.word()).suggests(online)
								.executes(WhisperLog::show))));
	}

	/**
	 * Puts the log in front of vanilla's {@code /msg}, which {@code /tell} and {@code /w} lead to as well. Registering
	 * the same path again swaps only what it runs, so vanilla still does the sending.
	 */
	private static void logMessages(final CommandDispatcher<CommandSourceStack> dispatcher) {
		final CommandNode<CommandSourceStack> node = dispatcher.getRoot().getChild("msg").getChild("targets").getChild("message");
		final Command<CommandSourceStack> send = node.getCommand();
		dispatcher.register(Commands.literal("msg")
				.then(Commands.argument("targets", EntityArgument.players())
						.then(Commands.argument("message", MessageArgument.message())
								.executes(context -> {
									if (TimeStop.stopped(context.getSource())) {
										return 0;
									}
									final int sent = send.run(context);
									record(context);
									return sent;
								}))));
	}

	private static void record(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer sender = context.getSource().getPlayer();
		if (sender == null) {
			return;
		}
		final String text = context.getArgument("message", MessageArgument.Message.class).text();
		final List<String> lines = new ArrayList<>();
		for (final ServerPlayer target : EntityArgument.getPlayers(context, "targets")) {
			lines.add(GSON.toJson(new Whisper(Instant.now().toString(), sender.getGameProfile().name(), target.getGameProfile().name(), text)));
		}
		final Path file = file(context.getSource().getServer(), LocalDate.now());
		try {
			Files.createDirectories(file.getParent());
			Files.write(file, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (final IOException exception) {
			Reticula.LOGGER.error("Couldn't write the whisper log {}", file, exception);
		}
	}

	private static Path file(final MinecraftServer server, final LocalDate day) {
		return server.getServerDirectory().resolve("whisper_logs").resolve("whispers-" + day + ".jsonl");
	}

	private static int show(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = ReticulaCommands.owner(context, "whispers");
		if (owner == null) {
			return 0;
		}
		final String first = StringArgument.getString(context, "sender");
		final String second = StringArgument.getString(context, "receiver");
		final Instant since = Instant.now().minus(Duration.ofHours(24));
		final List<Component> found = new ArrayList<>();
		// Twenty-four hours can reach back two dates when the clocks change.
		for (int ago = 2; ago >= 0; ago--) {
			final Path file = file(context.getSource().getServer(), LocalDate.now().minusDays(ago));
			if (!Files.exists(file)) {
				continue;
			}
			try {
				for (final String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
					final Whisper whisper = parse(line);
					if (whisper != null && Instant.parse(whisper.time()).isAfter(since) && between(whisper, first, second)) {
						found.add(Component.literal(CLOCK.format(Instant.parse(whisper.time())) + " ").withStyle(ChatFormatting.GRAY)
								.append(Component.literal(whisper.from() + " > " + whisper.to() + ": ").withStyle(ChatFormatting.AQUA))
								.append(Component.literal(whisper.message()).withStyle(ChatFormatting.WHITE)));
					}
				}
			} catch (final IOException exception) {
				Reticula.LOGGER.error("Couldn't read the whisper log {}", file, exception);
				owner.sendSystemMessage(Component.literal("Couldn't read " + file.getFileName()));
			}
		}
		owner.sendSystemMessage(Component.literal(found.isEmpty()
				? "No whispers between " + first + " and " + second + " in the last 24 hours"
				: "Whispers between " + first + " and " + second + ", last 24 hours:").withStyle(ChatFormatting.GOLD));
		found.forEach(owner::sendSystemMessage);
		return found.size();
	}

	/** @return null for a line that was cut off, say by a crash while it was written */
	private static Whisper parse(final String line) {
		try {
			return GSON.fromJson(line, Whisper.class);
		} catch (final RuntimeException exception) {
			return null;
		}
	}

	private static boolean between(final Whisper whisper, final String first, final String second) {
		return whisper.from().equalsIgnoreCase(first) && whisper.to().equalsIgnoreCase(second)
				|| whisper.from().equalsIgnoreCase(second) && whisper.to().equalsIgnoreCase(first);
	}
}
