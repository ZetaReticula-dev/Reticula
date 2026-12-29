package usa.reticula.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.Prediction;
import net.minecraft.world.Container;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.gamerules.GameRules;
import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;

/**
 * Keeps what each player carried at their last few deaths, saved with the player, and {@code /restoreinv} gives one
 * of them back. A death can only be given back once, and what it left on the ground is deleted ({@link DeathDrops}).
 */
final class DeathRecords {
	private static final int KEPT = 5;

	private record Death(Optional<UUID> id, long time, List<ItemStackWithSlot> inventory, List<ItemStackWithSlot> worn) {
		private static final Codec<Death> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				UUIDUtil.CODEC.optionalFieldOf("id").forGetter(Death::id),
				Codec.LONG.fieldOf("time").forGetter(Death::time),
				ItemStackWithSlot.CODEC.listOf().fieldOf("inventory").forGetter(Death::inventory),
				ItemStackWithSlot.CODEC.listOf().fieldOf("worn").forGetter(Death::worn))
				.apply(instance, Death::new));
	}

	private static final AttachmentType<List<Death>> ATTACHMENT = AttachmentRegistry.create(Reticula.id("deaths"),
			builder -> builder.persistent(Death.CODEC.listOf()).copyOnDeath());

	/** Taken while the items are still there, and only kept if the player really dies. */
	private static final Map<UUID, Death> PENDING = new ConcurrentHashMap<>();

	private DeathRecords() {}

	static void bootstrap() {
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (entity instanceof final ServerPlayer player) {
				DeathDrops.notDying(player);
				if (!player.isSpectator() && !player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
					final Death death = snapshot(player);
					PENDING.put(player.getUUID(), death);
					death.id().ifPresent(id -> DeathDrops.dying(player, id));
				}
			}
			return true;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			final Death death = PENDING.remove(entity.getUUID());
			// Dying again with nothing must not push the death that mattered off the end.
			if (death == null || death.inventory().isEmpty() && death.worn().isEmpty()) {
				return;
			}
			final List<Death> deaths = new ArrayList<>(entity.getAttachedOrElse(ATTACHMENT, List.of()));
			deaths.addFirst(death);
			entity.setAttached(ATTACHMENT, List.copyOf(deaths.subList(0, Math.min(KEPT, deaths.size()))));
		});
	}

	private static Death snapshot(final ServerPlayer player) {
		final List<ItemStackWithSlot> inventory = copy(player.getInventory());
		final ItemStack carried = player.containerMenu.getCarried();
		if (keeps(carried)) {
			inventory.add(new ItemStackWithSlot(player.getInventory().getContainerSize(), carried.copy()));
		}
		return new Death(Optional.of(UUID.randomUUID()), System.currentTimeMillis(), inventory, copy(PlayerWornItems.of(player)));
	}

	private static List<ItemStackWithSlot> copy(final Container container) {
		final List<ItemStackWithSlot> items = new ArrayList<>();
		for (int i = 0; i < container.getContainerSize(); i++) {
			final ItemStack stack = container.getItem(i);
			if (keeps(stack)) {
				items.add(new ItemStackWithSlot(i, stack.copy()));
			}
		}
		return items;
	}

	private static boolean keeps(final ItemStack stack) {
		return !stack.isEmpty() && !EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP);
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("restoreinv")
				.requires(ReticulaCommands.ownerOnly())
				.then(Commands.argument("player", EntityArgument.player())
						.executes(context -> restore(context, 1))
						.then(Commands.argument("deaths_ago", IntegerArgument.integer(1, KEPT))
								.executes(context -> restore(context, IntegerArgument.getInteger(context, "deaths_ago"))))));
	}

	private static int restore(final CommandContext<CommandSourceStack> context, final int ago) throws CommandSyntaxException {
		final ServerPlayer owner = ReticulaCommands.owner(context, "restoreinv");
		if (owner == null) {
			return 0;
		}
		// Not EntityArgument.getPlayer: it wants operator level for selectors, which the owner may not have.
		final ServerPlayer player = context.getArgument("player", EntitySelector.class)
				.findSinglePlayer(context.getSource().withPermission(LevelBasedPermissionSet.GAMEMASTER));
		final List<Death> deaths = new ArrayList<>(player.getAttachedOrElse(ATTACHMENT, List.of()));
		final String name = player.getGameProfile().name();
		if (ago > deaths.size()) {
			owner.sendSystemMessage(Component.literal(deaths.isEmpty() ? "No deaths to restore for " + name : "Only " + deaths.size() + " deaths saved for " + name));
			return 0;
		}
		final Death death = deaths.remove(ago - 1);
		player.setAttached(ATTACHMENT, List.copyOf(deaths));
		death.id().ifPresent(id -> DeathDrops.restored(player.level().getServer(), id));
		give(player, player.getInventory(), death.inventory());
		give(player, PlayerWornItems.of(player), death.worn());
		player.containerMenu.broadcastChanges();
		final long minutes = Duration.ofMillis(System.currentTimeMillis() - death.time()).toMinutes();
		owner.sendSystemMessage(Component.literal("Gave " + name + " back " + (death.inventory().size() + death.worn().size()) + " stacks from " + minutes + " minutes ago"));
		return 1;
	}

	/** Back into the slot it came from. Whatever has moved in there since stays, and the old item goes elsewhere. */
	private static void give(final ServerPlayer player, final Container container, final List<ItemStackWithSlot> items) {
		for (final ItemStackWithSlot item : items) {
			final ItemStack stack = item.stack().copy();
			if (item.slot() < container.getContainerSize() && container.getItem(item.slot()).isEmpty()) {
				container.setItem(item.slot(), stack);
			} else if (!player.getInventory().add(stack)) {
				player.drop(stack, false, Prediction.SERVER_ONLY);
			}
		}
	}
}
