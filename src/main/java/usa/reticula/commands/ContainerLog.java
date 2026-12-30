package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.say;

import com.google.gson.Gson;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.custom.ToolBeltContainer;

/**
 * Who took what from which container, written to {@code container_logs/} in the server folder, and read back by
 * {@code /whotook}. What's open is compared tick by tick, and a change is put down to the viewer whose own inventory
 * changed the other way. Hoppers, explosions and minecart chests aren't recorded.
 */
final class ContainerLog {
	private static final Gson GSON = new Gson();
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault());
	private static final int DAYS = 30;
	private static final int SHOWN = 25;
	private static final int NEARBY = 8;

	/** {@code count} is negative for taken. {@code unsure} is something gone that didn't turn up in their inventory. */
	private record Entry(String time, String player, String dimension, int x, int y, int z, String item, int count, boolean unsure, boolean broke) {}

	private static final class Session {
		private final BlockPos pos;
		private final AbstractContainerMenu menu;
		private final String player;
		private final String dimension;
		private final Map<Item, Integer> net = new HashMap<>();
		private final Map<Item, Integer> unsure = new HashMap<>();
		private Map<Item, Integer> inside;
		private Map<Item, Integer> held;

		private Session(final ServerPlayer viewer, final BlockPos pos) {
			this.pos = pos;
			this.menu = viewer.containerMenu;
			this.player = viewer.getGameProfile().name();
			this.dimension = viewer.level().dimension().identifier().toString();
			this.inside = inside(viewer, this.menu);
			this.held = held(viewer, this.menu);
		}
	}

	private static final Map<UUID, BlockPos> CLICKED = new HashMap<>();
	private static final Map<UUID, Session> OPEN = new HashMap<>();

	private ContainerLog() {}

	static void bootstrap() {
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			if (player instanceof ServerPlayer && level.getBlockEntity(hit.getBlockPos()) instanceof Container) {
				CLICKED.put(player.getUUID(), hit.getBlockPos().immutable());
			}
			return InteractionResult.PASS;
		});
		ServerTickEvents.END_SERVER_TICK.register(ContainerLog::tick);
		ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
			OPEN.values().forEach(session -> close(server, session));
			OPEN.clear();
			CLICKED.clear();
		});
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> {
			if (player instanceof final ServerPlayer breaker && entity instanceof final Container container) {
				final Map<Item, Integer> contents = new HashMap<>();
				for (int i = 0; i < container.getContainerSize(); i++) {
					count(contents, container.getItem(i));
				}
				final List<Entry> entries = new ArrayList<>();
				contents.forEach((item, amount) -> entries.add(entry(breaker.getGameProfile().name(), level.dimension().identifier().toString(), pos, item, -amount, false, true)));
				write(breaker.level().getServer(), entries);
			}
			return true;
		});
	}

	private static void tick(final MinecraftServer server) {
		OPEN.entrySet().removeIf(open -> {
			final ServerPlayer player = server.getPlayerList().getPlayer(open.getKey());
			final Session session = open.getValue();
			if (player != null && player.containerMenu == session.menu) {
				compare(player, session);
				return false;
			}
			close(server, session);
			return true;
		});
		CLICKED.forEach((id, pos) -> {
			final ServerPlayer player = server.getPlayerList().getPlayer(id);
			if (player != null && player.containerMenu != player.inventoryMenu) {
				OPEN.computeIfAbsent(id, key -> new Session(player, pos));
			}
		});
		CLICKED.clear();
	}

	private static void compare(final ServerPlayer player, final Session session) {
		final Map<Item, Integer> inside = inside(player, session.menu);
		final Map<Item, Integer> held = held(player, session.menu);
		final boolean alone = OPEN.values().stream().filter(other -> other.pos.equals(session.pos)).count() == 1;
		final Map<Item, Integer> items = new HashMap<>(session.inside);
		inside.forEach(items::putIfAbsent);
		for (final Item item : items.keySet()) {
			final int change = inside.getOrDefault(item, 0) - session.inside.getOrDefault(item, 0);
			final int mine = held.getOrDefault(item, 0) - session.held.getOrDefault(item, 0);
			if (change == 0) {
				continue;
			}
			if (Integer.signum(change) == -Integer.signum(mine)) {
				session.net.merge(item, change, Integer::sum);
			} else if (alone && change < 0) {
				session.unsure.merge(item, change, Integer::sum);
			}
		}
		session.inside = inside;
		session.held = held;
	}

	private static Map<Item, Integer> inside(final ServerPlayer player, final AbstractContainerMenu menu) {
		return contents(menu, slot -> slot.container != player.getInventory());
	}

	private static Map<Item, Integer> held(final ServerPlayer player, final AbstractContainerMenu menu) {
		final Map<Item, Integer> held = contents(menu, slot -> slot.container == player.getInventory());
		// So trading the hotbar with it doesn't look like taking things or putting them in.
		new ToolBeltContainer(PlayerWornItems.of(player)).forEach(stack -> count(held, stack));
		count(held, menu.getCarried());
		return held;
	}

	private static Map<Item, Integer> contents(final AbstractContainerMenu menu, final Predicate<Slot> which) {
		final Map<Item, Integer> items = new HashMap<>();
		menu.slots.stream().filter(which).forEach(slot -> count(items, slot.getItem()));
		return items;
	}

	private static void count(final Map<Item, Integer> items, final ItemStack stack) {
		if (!stack.isEmpty()) {
			items.merge(stack.getItem(), stack.getCount(), Integer::sum);
		}
	}

	private static Entry entry(final String player, final String dimension, final BlockPos pos, final Item item, final int count, final boolean unsure,
			final boolean broke) {
		return new Entry(Instant.now().toString(), player, dimension, pos.getX(), pos.getY(), pos.getZ(), BuiltInRegistries.ITEM.getKey(item).toString(), count,
				unsure, broke);
	}

	private static void close(final MinecraftServer server, final Session session) {
		final List<Entry> entries = new ArrayList<>();
		session.net.forEach((item, count) -> {
			if (count != 0) {
				entries.add(entry(session.player, session.dimension, session.pos, item, count, false, false));
			}
		});
		session.unsure.forEach((item, count) -> entries.add(entry(session.player, session.dimension, session.pos, item, count, true, false)));
		write(server, entries);
	}

	private static Path file(final MinecraftServer server, final LocalDate day) {
		return server.getServerDirectory().resolve("container_logs").resolve("containers-" + day + ".jsonl");
	}

	private static void write(final MinecraftServer server, final List<Entry> entries) {
		if (entries.isEmpty()) {
			return;
		}
		final Path file = file(server, LocalDate.now());
		try {
			Files.createDirectories(file.getParent());
			Files.write(file, entries.stream().map(GSON::toJson).toList(), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (final IOException exception) {
			Reticula.LOGGER.error("Couldn't write the container log {}", file, exception);
		}
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		// "nearby" is for a chest that isn't there to look at any more.
		dispatcher.register(literal("whotook")
				.executes(ContainerLog::lookedAt)
				.then(Commands.literal("nearby").executes(ContainerLog::nearby)));
	}

	private static int lookedAt(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "whotook");
		if (owner == null) {
			return 0;
		}
		if (!(owner.pick(8.0, 1.0F, false) instanceof final BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) {
			return say(owner, "Look at a container, or use /whotook nearby");
		}
		final BlockPos pos = hit.getBlockPos();
		final BlockState state = owner.level().getBlockState(pos);
		final boolean doubled = state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
		final Set<BlockPos> halves = doubled ? Set.of(pos, pos.relative(ChestBlock.getConnectedDirection(state))) : Set.of(pos);
		return show(owner, halves::contains, false);
	}

	private static int nearby(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "whotook");
		return owner == null ? 0 : show(owner, pos -> pos.closerThan(owner.blockPosition(), NEARBY), true);
	}

	private static int show(final ServerPlayer owner, final Predicate<BlockPos> where, final boolean places) {
		final String dimension = owner.level().dimension().identifier().toString();
		final List<String> found = new ArrayList<>();
		for (int ago = DAYS; ago >= 0; ago--) {
			final Path file = file(owner.level().getServer(), LocalDate.now().minusDays(ago));
			if (!Files.exists(file)) {
				continue;
			}
			try {
				for (final String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
					final Entry entry = parse(line);
					if (entry != null && entry.dimension().equals(dimension) && where.test(new BlockPos(entry.x(), entry.y(), entry.z()))) {
						found.add(CLOCK.format(Instant.parse(entry.time())) + " " + entry.player()
								+ (entry.broke() ? " broke it with " : entry.count() < 0 ? " took " : " put in ")
								+ Math.abs(entry.count()) + " " + entry.item().replaceFirst("^[a-z_]+:", "")
								+ (entry.unsure() ? " (not seen in their inventory)" : "")
								+ (places ? " at " + entry.x() + " " + entry.y() + " " + entry.z() : ""));
					}
				}
			} catch (final IOException exception) {
				Reticula.LOGGER.error("Couldn't read the container log {}", file, exception);
				say(owner, "Couldn't read " + file.getFileName());
			}
		}
		say(owner, found.isEmpty() ? "Nothing recorded there in the last " + DAYS + " days" : "Last " + Math.min(SHOWN, found.size()) + " of " + found.size() + ":");
		found.subList(Math.max(0, found.size() - SHOWN), found.size()).forEach(line -> say(owner, line));
		return found.size();
	}

	/** @return null for a line that was cut off, say by a crash while it was written */
	private static Entry parse(final String line) {
		try {
			return GSON.fromJson(line, Entry.class);
		} catch (final RuntimeException exception) {
			return null;
		}
	}
}
