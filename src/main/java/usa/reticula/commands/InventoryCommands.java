package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.player;
import static usa.reticula.commands.ReticulaCommands.say;
import static usa.reticula.commands.ReticulaCommands.target;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.BackpackMenu;
import usa.reticula.items.custom.ToolBeltContainer;

/** {@code /invsee}: somebody's inventory, ender chest, backpack or tool belt, live. */
final class InventoryCommands {
	private InventoryCommands() {}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("invsee")
				.then(player().executes(InventoryCommands::inventory)
						.then(Commands.literal("ender").executes(InventoryCommands::ender))
						.then(Commands.literal("backpack").executes(InventoryCommands::backpack))
						.then(Commands.literal("belt").executes(InventoryCommands::belt))));
	}

	private static int inventory(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		owner.openMenu(new SimpleMenuProvider((id, inventory, p) -> InvseeMenu.all(id, inventory, player), title(player, "inventory")));
		return 1;
	}

	private static int ender(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		owner.openMenu(new SimpleMenuProvider((id, inventory, p) -> InvseeMenu.ender(id, inventory, player),
				title(player, "ender chest")));
		return 1;
	}

	private static int backpack(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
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

	private static int belt(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "invsee");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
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
