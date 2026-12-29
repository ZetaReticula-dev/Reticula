package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.player;
import static usa.reticula.commands.ReticulaCommands.say;
import static usa.reticula.commands.ReticulaCommands.target;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.phys.Vec3;

/** {@code /smite} and {@code /spawnfor}. */
final class FunCommands {
	private static final double BEHIND = 3.0;

	private FunCommands() {}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext registries) {
		dispatcher.register(literal("smite")
				.then(player().executes(context -> smite(context, false))
						.then(Commands.literal("damage").executes(context -> smite(context, true)))));
		dispatcher.register(literal("spawnfor")
				.then(player().then(Commands.argument("mob", ResourceArgument.resource(Registries.ENTITY_TYPE))
						.executes(FunCommands::spawnFor))));
	}

	private static int smite(final CommandContext<CommandSourceStack> context, final boolean damage) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "smite");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		final ServerLevel level = player.level();
		final LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.COMMAND);
		bolt.snapTo(player.position());
		bolt.setVisualOnly(!damage);
		level.addFreshEntity(bolt);
		return say(owner, "Smote " + player.getGameProfile().name());
	}

	private static int spawnFor(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "spawnfor");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		final EntityType<?> type = ResourceArgument.getSummonableEntityType(context, "mob").value();
		final Vec3 behind = player.position().subtract(Vec3.directionFromRotation(0.0F, player.getYRot()).scale(BEHIND));
		final Vec3 spot = TravelCommands.safeSpot(player.level(), BlockPos.containing(behind), 0);
		final Entity spawned = type.spawn(player.level(), spot == null ? player.blockPosition() : BlockPos.containing(spot), EntitySpawnReason.COMMAND);
		return say(owner, spawned == null ? "Couldn't spawn that there" : "Spawned behind " + player.getGameProfile().name());
	}
}
