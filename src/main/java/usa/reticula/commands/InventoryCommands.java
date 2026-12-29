package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.say;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.BackpackMenu;
import usa.reticula.items.custom.ToolBeltContainer;

/** {@code /invsee}: somebody's inventory, ender chest, backpack or tool belt, live. The first
 * two work on somebody who's away too. */
final class InventoryCommands {
	private InventoryCommands() {}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		// A name rather than a player selector, so that it can be somebody who isn't on.
		dispatcher.register(literal("invsee")
				.then(Commands.argument("player", StringArgument.word())
						.suggests(ReticulaCommands.onlineNames())
						.executes(context -> open(context, false))
						.then(Commands.literal("ender").executes(context -> open(context, true)))
						.then(Commands.literal("backpack").executes(InventoryCommands::backpack))
						.then(Commands.literal("belt").executes(InventoryCommands::belt))));
	}

	/** Their inventory or ender chest, from their save if they aren't on. */
	private static int open(final CommandContext<CommandSourceStack> context, final boolean ender) {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final MinecraftServer server = context.getSource().getServer();
		final String name = context.getArgument("player", String.class);
		final String what = ender ? "ender chest" : "inventory";
		final ServerPlayer player = server.getPlayerList().getPlayerByName(name);
		final InvseeMenu.Target target;
		final String title;
		if (player != null) {
			target = InvseeMenu.Target.of(player);
			title = player.getGameProfile().name() + "'s " + what;
		} else {
			final NameAndId who = server.services().nameToIdCache().get(name).orElse(null);
			final OfflineInventory offline;
			try {
				offline = who == null ? null : OfflineInventory.read(server, who);
			} catch (final IllegalStateException e) {
				Reticula.LOGGER.warn("Couldn't read the offline inventory of {}", name, e);
				return say(owner, "Couldn't read all of " + who.name() + "'s items, so their save is left alone");
			}
			if (offline == null) {
				return say(owner, "Nobody called " + name + " has played here");
			}
			if (!offline.away()) {
				return say(owner, who.name() + " is joining. Try again in a moment.");
			}
			target = InvseeMenu.Target.of(offline);
			title = who.name() + "'s " + what + " (offline)";
		}
		owner.openMenu(new SimpleMenuProvider((id, inventory, p) -> ender
				? InvseeMenu.ender(id, inventory, target)
				: InvseeMenu.all(id, inventory, target), Component.literal(title)));
		return 1;
	}

	/** For the backpack and belt, which only open on somebody who's on. */
	private static ServerPlayer online(final CommandContext<CommandSourceStack> context, final ServerPlayer owner) {
		final String name = context.getArgument("player", String.class);
		final ServerPlayer player = context.getSource().getServer().getPlayerList().getPlayerByName(name);
		if (player == null) {
			say(owner, name + " isn't on. Only their inventory and ender chest open while they're away.");
		}
		return player;
	}

	private static int backpack(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = online(context, owner);
		if (player == null) {
			return 0;
		}
		final ItemStack worn = PlayerWornItems.of(player).getItem(PlayerWornItems.BACK);
		if (!worn.is(ReticulaItems.BACKPACK)) {
			return say(owner, player.getGameProfile().name() + " isn't wearing a backpack");
		}
		if (player != owner && player.containerMenu instanceof BackpackMenu) {
			return say(owner, player.getGameProfile().name() + " has a backpack open. Try again when they close it.");
		}
		// The menu works on its own copy of the contents, so it shuts if they open theirs: two copies would duplicate items.
		owner.openMenu(new SimpleMenuProvider((id, inventory, p) -> new BackpackMenu(id, inventory, worn,
				viewer -> InvseeMenu.online(player) && PlayerWornItems.of(player).getItem(PlayerWornItems.BACK) == worn
						&& !(player != viewer && player.containerMenu instanceof BackpackMenu)), title(player, "backpack")));
		return 1;
	}

	private static int belt(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = online(context, owner);
		if (player == null) {
			return 0;
		}
		final ToolBeltContainer belt = new ToolBeltContainer(PlayerWornItems.of(player));
		if (!belt.hasBelt()) {
			return say(owner, player.getGameProfile().name() + " isn't wearing a tool belt");
		}
		owner.openMenu(new SimpleMenuProvider((id, inventory, p) -> InvseeMenu.belt(id, inventory, player, belt), title(player, "tool belt")));
		return 1;
	}

	private static Component title(final ServerPlayer player, final String what) {
		return Component.literal(player.getGameProfile().name() + "'s " + what);
	}
}
