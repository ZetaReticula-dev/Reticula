package usa.reticula.commands;

import static usa.reticula.commands.ReticulaCommands.literal;
import static usa.reticula.commands.ReticulaCommands.owner;
import static usa.reticula.commands.ReticulaCommands.say;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import usa.reticula.Reticula;
import usa.reticula.entities.PlayerWornItems;
import usa.reticula.items.custom.ToolBeltContainer;

/** The owner's ways out of trouble: {@code /panic /laststand /god /extract /purge /nuke /recall /mend}. */
final class SurvivalCommands {
	private static final int PANIC_TICKS = 200;
	private static final int PURGE_RADIUS = 16;
	private static final int NUKE_REACH = 160;
	private static final int NUKE_SAFE = 50;
	private static final float NUKE_POWER = 24.0F;
	private static final int RECALL_WAIT = 100;

	/** The item entities that came out of the owner at their last death. */
	private record Dropped(ResourceKey<Level> dimension, BlockPos pos, List<UUID> items) {
		private static final Codec<Dropped> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Dropped::dimension),
				BlockPos.CODEC.fieldOf("pos").forGetter(Dropped::pos),
				UUIDUtil.CODEC.listOf().fieldOf("items").forGetter(Dropped::items))
				.apply(instance, Dropped::new));
	}

	private static final class Recall {
		private final Dropped dropped;
		private final Set<UUID> missing;
		private int ticks = RECALL_WAIT;
		private int stacks;

		private Recall(final Dropped dropped) {
			this.dropped = dropped;
			this.missing = new HashSet<>(dropped.items());
		}
	}

	private static final AttachmentType<Dropped> DROPPED = AttachmentRegistry.create(Reticula.id("dropped_items"),
			builder -> builder.persistent(Dropped.CODEC).copyOnDeath());
	private static final AttachmentType<Boolean> LAST_STAND = AttachmentRegistry.create(Reticula.id("last_stand"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	private static final Set<UUID> GODS = new HashSet<>();
	/** Server tick each panic's protection runs out on. */
	private static final Map<UUID, Integer> PANICKING = new HashMap<>();
	private static final Map<UUID, Recall> RECALLS = new HashMap<>();

	private SurvivalCommands() {}

	static void bootstrap() {
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !GODS.contains(entity.getUUID())
				&& !(entity instanceof final ServerPlayer player && PANICKING.getOrDefault(player.getUUID(), 0) > player.level().getServer().getTickCount()));
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (!(entity instanceof final ServerPlayer player) || !player.hasAttached(LAST_STAND)) {
				return true;
			}
			player.removeAttached(LAST_STAND);
			restore(player);
			player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
			player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
			player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
			// The totem's own flash and noise.
			player.level().broadcastEntityEvent(player, (byte) 35);
			// Standing back up in the void would only be dying twice.
			if (player.getY() < player.level().getMinY()) {
				extract(player);
			}
			say(player, "Last stand used");
			return false;
		});
		// Registered after PlayerWornItems, so the belt, backpack and hat are already on the ground.
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof final ServerPlayer player && ReticulaCommands.isOwner(player)) {
				final List<UUID> items = player.level()
						.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(12.0), item -> item.getAge() == 0)
						.stream().map(Entity::getUUID).toList();
				if (!items.isEmpty()) {
					player.setAttached(DROPPED, new Dropped(player.level().dimension(), player.blockPosition(), items));
				}
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(SurvivalCommands::recallTick);
	}

	static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(literal("panic").executes(SurvivalCommands::panic));
		dispatcher.register(literal("laststand").executes(SurvivalCommands::lastStand));
		dispatcher.register(literal("god").executes(SurvivalCommands::god));
		dispatcher.register(literal("extract").executes(SurvivalCommands::extract));
		dispatcher.register(literal("purge")
				.executes(context -> purge(context, PURGE_RADIUS))
				.then(Commands.argument("radius", IntegerArgument.integer(1, 64))
						.executes(context -> purge(context, IntegerArgument.getInteger(context, "radius")))));
		dispatcher.register(literal("nuke")
				.executes(context -> {
					final ServerPlayer owner = owner(context, "nuke");
					return owner == null ? 0 : say(owner, "This wrecks everything where you're looking, for good. /nuke confirm");
				})
				.then(Commands.literal("confirm").executes(SurvivalCommands::nuke)));
		dispatcher.register(literal("recall").executes(SurvivalCommands::recall));
		dispatcher.register(literal("mend").executes(SurvivalCommands::mend));
	}

	private static void restore(final ServerPlayer player) {
		player.setHealth(player.getMaxHealth());
		player.getFoodData().setFoodLevel(20);
		player.getFoodData().setSaturation(20.0F);
		player.clearFire();
		player.setAirSupply(player.getMaxAirSupply());
		player.resetFallDistance();
	}

	private static int panic(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "panic");
		if (owner == null) {
			return 0;
		}
		owner.removeAllEffects();
		restore(owner);
		PANICKING.put(owner.getUUID(), owner.level().getServer().getTickCount() + PANIC_TICKS);
		return say(owner, "Patched up, and untouchable for " + PANIC_TICKS / 20 + " seconds");
	}

	private static int lastStand(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "laststand");
		if (owner == null) {
			return 0;
		}
		if (owner.removeAttached(LAST_STAND) != null) {
			return say(owner, "Last stand off");
		}
		owner.setAttached(LAST_STAND, true);
		return say(owner, "Last stand armed. The next thing that would kill you won't.");
	}

	private static int god(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "god");
		if (owner == null) {
			return 0;
		}
		if (GODS.remove(owner.getUUID())) {
			return say(owner, "Mortal again");
		}
		GODS.add(owner.getUUID());
		restore(owner);
		return say(owner, "Nothing can hurt you until /god again or a restart");
	}

	private static int extract(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "extract");
		if (owner == null) {
			return 0;
		}
		extract(owner);
		return say(owner, "Extracted");
	}

	/** To where they would respawn: their bed or anchor, without using it up, or else the world spawn. */
	private static void extract(final ServerPlayer player) {
		player.stopRiding();
		final ServerPlayer moved = player.teleport(player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING));
		if (moved != null) {
			moved.resetFallDistance();
		}
	}

	private static int purge(final CommandContext<CommandSourceStack> context, final int radius) {
		final ServerPlayer owner = owner(context, "purge");
		if (owner == null) {
			return 0;
		}
		final ServerLevel level = owner.level();
		final List<LivingEntity> marked = level.getEntitiesOfClass(LivingEntity.class, new AABB(owner.blockPosition()).inflate(radius),
				entity -> entity != owner && entity.isAlive() && entity.distanceToSqr(owner) <= (double) radius * radius
						&& (entity instanceof final ServerPlayer player ? !player.isSpectator() : entity instanceof Enemy && !entity.hasCustomName()));
		marked.forEach(entity -> entity.kill(level));
		return say(owner, "Purged " + marked.size() + " within " + radius + " blocks");
	}

	private static int nuke(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "nuke");
		if (owner == null) {
			return 0;
		}
		if (!(owner.pick(NUKE_REACH, 1.0F, false) instanceof final BlockHitResult hit) || hit.getType() == HitResult.Type.MISS) {
			return say(owner, "Look at the ground within " + NUKE_REACH + " blocks");
		}
		if (!GODS.contains(owner.getUUID()) && !owner.isSpectator() && hit.getLocation().closerThan(owner.position(), NUKE_SAFE)) {
			return say(owner, "Too close, you'd die with it. Aim " + NUKE_SAFE + " blocks out, or /god first.");
		}
		owner.level().explode(null, hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, NUKE_POWER, true, Level.ExplosionInteraction.TNT);
		return say(owner, "Gone");
	}

	private static int recall(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "recall");
		if (owner == null) {
			return 0;
		}
		final Dropped dropped = owner.getAttached(DROPPED);
		if (dropped == null) {
			return say(owner, "Nothing of yours to recall");
		}
		final ServerLevel level = owner.level().getServer().getLevel(dropped.dimension());
		if (level == null) {
			return say(owner, "That dimension is gone");
		}
		// The items only exist while their chunks are loaded, and loading takes a few ticks.
		level.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(dropped.pos()), 2);
		RECALLS.put(owner.getUUID(), new Recall(dropped));
		return say(owner, "Calling your things back...");
	}

	private static void recallTick(final MinecraftServer server) {
		RECALLS.entrySet().removeIf(entry -> {
			final ServerPlayer owner = server.getPlayerList().getPlayer(entry.getKey());
			final Recall recall = entry.getValue();
			final ServerLevel level = server.getLevel(recall.dropped.dimension());
			if (owner == null || !owner.isAlive() || level == null) {
				return true;
			}
			recall.missing.removeIf(id -> {
				if (!(level.getEntity(id) instanceof final ItemEntity item) || !item.isAlive()) {
					return false;
				}
				// The real entity, so that nothing already picked up can be had twice.
				final ItemStack stack = item.getItem().copy();
				item.discard();
				if (!owner.getInventory().add(stack)) {
					owner.drop(stack, false, net.minecraft.util.Prediction.SERVER_ONLY);
				}
				recall.stacks++;
				return true;
			});
			if (!recall.missing.isEmpty() && --recall.ticks > 0) {
				return false;
			}
			owner.removeAttached(DROPPED);
			say(owner, "Got back " + recall.stacks + " stacks" + (recall.missing.isEmpty() ? "" : ". " + recall.missing.size() + " were already gone."));
			return true;
		});
	}

	private static int mend(final CommandContext<CommandSourceStack> context) {
		final ServerPlayer owner = owner(context, "mend");
		if (owner == null) {
			return 0;
		}
		final List<Container> carried = new ArrayList<>(List.of(owner.getInventory(), PlayerWornItems.of(owner)));
		final ToolBeltContainer belt = new ToolBeltContainer(PlayerWornItems.of(owner));
		if (belt.hasBelt()) {
			carried.add(belt);
		}
		int mended = 0;
		for (final Container container : carried) {
			for (int i = 0; i < container.getContainerSize(); i++) {
				final ItemStack stack = container.getItem(i);
				if (stack.isDamaged()) {
					stack.setDamageValue(0);
					mended++;
				}
			}
			container.setChanged();
		}
		return say(owner, "Mended " + mended + " items");
	}
}
