package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.player;
import static usa.reticula.commands.ReticulaCommands.say;
import static usa.reticula.commands.ReticulaCommands.target;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.time.Duration;
import java.util.Set;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import usa.reticula.Reticula;

/** {@code /goto}, {@code /bring}, {@code /lastdeath} and {@code /unstuck}. */
final class TravelCommands {
	private static final int SEARCH = 16;

	private record Place(ResourceKey<Level> dimension, Vec3 position, float yaw, float pitch) {
		private static final Codec<Place> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Place::dimension),
				Vec3.CODEC.fieldOf("position").forGetter(Place::position),
				Codec.FLOAT.fieldOf("yaw").forGetter(Place::yaw),
				Codec.FLOAT.fieldOf("pitch").forGetter(Place::pitch))
				.apply(instance, Place::new));

		private static Place of(final ServerPlayer player) {
			return new Place(player.level().dimension(), player.position(), player.getYRot(), player.getXRot());
		}
	}

	private record LastDeath(Place place, String message, long time) {
		private static final Codec<LastDeath> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Place.CODEC.fieldOf("place").forGetter(LastDeath::place),
				Codec.STRING.fieldOf("message").forGetter(LastDeath::message),
				Codec.LONG.fieldOf("time").forGetter(LastDeath::time))
				.apply(instance, LastDeath::new));
	}

	/** Where the owner was before the first teleport since they last returned. */
	private static final AttachmentType<Place> RETURN = AttachmentRegistry.create(Reticula.id("return_point"),
			builder -> builder.persistent(Place.CODEC).copyOnDeath());
	private static final AttachmentType<LastDeath> DEATH = AttachmentRegistry.create(Reticula.id("last_death"),
			builder -> builder.persistent(LastDeath.CODEC).copyOnDeath());

	private TravelCommands() {}

	static void bootstrap() {
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof final ServerPlayer player) {
				player.setAttached(DEATH, new LastDeath(Place.of(player), source.getLocalizedDeathMessage(player).getString(), System.currentTimeMillis()));
			}
		});
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("goto")
				.then(net.minecraft.commands.Commands.literal("return").executes(TravelCommands::goBack))
				.then(player().executes(TravelCommands::goTo)));
		dispatcher.register(literal("bring").then(player().executes(TravelCommands::bring)));
		dispatcher.register(literal("lastdeath").then(player().executes(TravelCommands::lastDeath)));
		dispatcher.register(literal("unstuck").then(player().executes(TravelCommands::unstick)));
	}

	private static int goTo(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "goto");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		remember(owner);
		move(owner, Place.of(player));
		return say(owner, "Went to " + player.getGameProfile().name() + ". /goto return takes you back.");
	}

	private static int goBack(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "goto");
		if (owner == null) {
			return 0;
		}
		final Place place = owner.getAttached(RETURN);
		if (place == null) {
			return say(owner, "Nowhere to return to");
		}
		owner.removeAttached(RETURN);
		move(owner, place);
		return say(owner, "Returned");
	}

	private static int bring(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "bring");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		move(player, Place.of(owner));
		return say(owner, "Brought " + player.getGameProfile().name());
	}

	private static int lastDeath(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "lastdeath");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		final LastDeath death = player.getAttached(DEATH);
		if (death == null) {
			return say(owner, "No death recorded for " + player.getGameProfile().name());
		}
		final Place place = death.place();
		final BlockPos pos = BlockPos.containing(place.position());
		final ServerLevel level = owner.level().getServer().getLevel(place.dimension());
		say(owner, death.message() + ", " + Duration.ofMillis(System.currentTimeMillis() - death.time()).toMinutes() + " minutes ago, at "
				+ pos.getX() + " " + pos.getY() + " " + pos.getZ() + " in " + place.dimension().identifier());
		if (level == null) {
			return 1;
		}
		Vec3 spot = safeSpot(level, pos, 0);
		if (spot == null) {
			if (!owner.isCreative() && !owner.isSpectator()) {
				return say(owner, "Nowhere safe to stand there. Switch to spectator with /gm and run it again.");
			}
			spot = place.position();
		}
		remember(owner);
		move(owner, new Place(place.dimension(), spot, place.yaw(), place.pitch()));
		return 1;
	}

	private static int unstick(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		final ServerPlayer owner = owner(context, "unstuck");
		if (owner == null) {
			return 0;
		}
		final ServerPlayer player = target(context);
		// Never where they already are: that's what they're stuck in.
		final Vec3 spot = safeSpot(player.level(), player.blockPosition(), 1);
		if (spot == null) {
			return say(owner, "Nowhere safe within " + SEARCH + " blocks. Try /bring.");
		}
		move(player, new Place(player.level().dimension(), spot, player.getYRot(), player.getXRot()));
		return say(owner, "Moved " + player.getGameProfile().name());
	}

	private static void remember(final ServerPlayer owner) {
		if (owner.getAttached(RETURN) == null) {
			owner.setAttached(RETURN, Place.of(owner));
		}
	}

	private static void move(final ServerPlayer player, final Place place) {
		final ServerLevel level = player.level().getServer().getLevel(place.dimension());
		if (level == null) {
			return;
		}
		player.stopRiding();
		player.teleportTo(level, place.position().x, place.position().y, place.position().z, Set.of(), place.yaw(), place.pitch(), true);
		player.resetFallDistance();
	}

	/** The nearest place to stand, at least {@code from} blocks away in some direction, or null. */
	static Vec3 safeSpot(final ServerLevel level, final BlockPos around, final int from) {
		for (int distance = from; distance <= SEARCH; distance++) {
			// The same height first, then up and down by turns, so that a cave far below isn't picked over the ground.
			for (int step = 0; step <= distance * 2; step++) {
				final int y = step % 2 == 1 ? (step + 1) / 2 : -step / 2;
				for (int x = -distance; x <= distance; x++) {
					for (int z = -distance; z <= distance; z++) {
						final BlockPos pos = around.offset(x, y, z);
						if (Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) == distance && safe(level, pos)) {
							return Vec3.atBottomCenterOf(pos);
						}
					}
				}
			}
		}
		return null;
	}

	private static boolean safe(final ServerLevel level, final BlockPos pos) {
		if (level.isOutsideBuildHeight(pos)) {
			return false;
		}
		final BlockState floor = level.getBlockState(pos.below());
		if (floor.getCollisionShape(level, pos.below()).isEmpty() || floor.is(Blocks.MAGMA_BLOCK) || floor.is(Blocks.CACTUS) || floor.is(BlockTags.CAMPFIRES)) {
			return false;
		}
		for (final BlockPos body : new BlockPos[] {pos, pos.above()}) {
			final BlockState state = level.getBlockState(body);
			if (state.is(BlockTags.FIRE) || state.is(Blocks.POWDER_SNOW) || state.is(Blocks.COBWEB) || state.is(Blocks.SWEET_BERRY_BUSH)) {
				return false;
			}
		}
		final AABB body = new AABB(pos.getX() + 0.2, pos.getY(), pos.getZ() + 0.2, pos.getX() + 0.8, pos.getY() + 1.8, pos.getZ() + 0.8);
		return level.noCollision(body) && !level.containsAnyLiquid(body);
	}
}
