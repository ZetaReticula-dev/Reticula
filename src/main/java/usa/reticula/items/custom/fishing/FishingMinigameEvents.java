package usa.reticula.items.custom.fishing;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.netty.buffer.ByteBuf;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import usa.reticula.Reticula;
import usa.reticula.gamerules.ReticulaGameRules;

/**
 * Puts the {@link FishingMinigame} between hooking something and getting it. Reeling in while something bites rolls
 * the catch, keeps it on the hook and opens the minigame on that player's client; winning then reels in the ordinary
 * vanilla way (rod wear, XP, stats and advancements included) with the catch that was already rolled. Reeling in without a
 * bite, or a hooked mob, is left to vanilla.
 */
public final class FishingMinigameEvents {
	/** Vanilla lets go of the hook when its nibble timer runs out, so it's topped up for as long as the minigame runs. */
	private static final int HELD_NIBBLE = 20;
	private static final int SPLASH_INTERVAL = 8;
	/** Ticks allowed on top of the minigame's own limits, for lag. */
	private static final int LAG_ALLOWANCE = 100;
	private static final int EARLY_ALLOWANCE = 5;

	private static final Map<UUID, Fight> FIGHTS = new HashMap<>();
	private static int nextId;
	/** The fight being reeled in right now, whose catch replaces what vanilla rolls. */
	private static @Nullable Fight landing;
	/** Whether a catch is only being picked for the minigame: it isn't caught yet, so the bestiary must not count it. */
	private static boolean rolling;

	private static final class Fight {
		private final int id;
		private final ServerPlayer player;
		private final InteractionHand hand;
		private final FishingHook hook;
		private final List<ItemStack> items;
		private final FishingMinigame.Setup setup;
		private int ticks;

		private Fight(final int id, final ServerPlayer player, final InteractionHand hand, final FishingHook hook, final List<ItemStack> items,
				final FishingMinigame.Setup setup) {
			this.id = id;
			this.player = player;
			this.hand = hand;
			this.hook = hook;
			this.items = items;
			this.setup = setup;
		}
	}

	private static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(final E[] values) {
		return ByteBufCodecs.VAR_INT.map(i -> values[Math.clamp(i, 0, values.length - 1)], Enum::ordinal);
	}

	/** Server to client: something bit, play this. */
	public record StartPayload(int id, FishingMinigame.Setup setup) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<StartPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("start_fishing_minigame"));
		public static final StreamCodec<RegistryFriendlyByteBuf, StartPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, StartPayload::id,
				StreamCodec.composite(
						enumCodec(FishingMinigame.Kind.values()), FishingMinigame.Setup::kind,
						enumCodec(FishingMinigame.Motion.values()), FishingMinigame.Setup::motion,
						ByteBufCodecs.FLOAT, FishingMinigame.Setup::difficulty,
						ByteBufCodecs.FLOAT, FishingMinigame.Setup::luck,
						ByteBufCodecs.VAR_LONG, FishingMinigame.Setup::seed,
						FishingMinigame.Setup::new), StartPayload::setup,
				StartPayload::new);

		@Override
		public CustomPacketPayload.Type<StartPayload> type() {
			return TYPE;
		}
	}

	/** Server to client: the hook is gone, close the minigame. */
	public record StopPayload(int id) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<StopPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("stop_fishing_minigame"));
		public static final StreamCodec<RegistryFriendlyByteBuf, StopPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, StopPayload::id, StopPayload::new);

		@Override
		public CustomPacketPayload.Type<StopPayload> type() {
			return TYPE;
		}
	}

	/** Client to server: how it went. */
	public record ResultPayload(int id, boolean won) implements CustomPacketPayload {
		public static final CustomPacketPayload.Type<ResultPayload> TYPE = new CustomPacketPayload.Type<>(Reticula.id("fishing_minigame_result"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ResultPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, ResultPayload::id,
				ByteBufCodecs.BOOL, ResultPayload::won,
				ResultPayload::new);

		@Override
		public CustomPacketPayload.Type<ResultPayload> type() {
			return TYPE;
		}
	}

	public static void bootstrap() {
		PayloadTypeRegistry.clientboundPlay().register(StartPayload.TYPE, StartPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(StopPayload.TYPE, StopPayload.CODEC);
		PayloadTypeRegistry.serverboundPlay().register(ResultPayload.TYPE, ResultPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ResultPayload.TYPE, (payload, context) -> finish(context.player(), payload));
		UseItemCallback.EVENT.register(FishingMinigameEvents::reelIn);
		ServerTickEvents.END_SERVER_TICK.register(server -> tick());
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> FIGHTS.clear());
		LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
			if (rolling || !holder.is(BuiltInLootTables.FISHING) || !(context.getOptional(LootContextParams.THIS_ENTITY) instanceof final FishingHook hook)) {
				return;
			}
			if (landing != null && hook == landing.hook) {
				drops.clear();
				drops.addAll(landing.items);
			}
			if (hook.getPlayerOwner() instanceof final ServerPlayer angler) {
				FishBestiary.record(angler, drops);
			}
		});
	}

	private static InteractionResult reelIn(final Player user, final Level level, final InteractionHand hand) {
		if (!(user instanceof final ServerPlayer player) || !(level instanceof final ServerLevel serverLevel)) {
			return InteractionResult.PASS;
		}
		final ItemStack rod = player.getItemInHand(hand);
		final FishingHook hook = player.fishing;
		if (hook == null || !(rod.getItem() instanceof FishingRodItem)) {
			return InteractionResult.PASS;
		}
		final Fight running = FIGHTS.get(player.getUUID());
		if (running != null && running.hook == hook) {
			return InteractionResult.SUCCESS;
		}
		if (hook.nibble <= 0 || !serverLevel.getGameRules().get(ReticulaGameRules.FISHING_MINIGAME)
				|| !ServerPlayNetworking.canSend(player, StartPayload.TYPE)) {
			return InteractionResult.PASS;
		}

		// The same roll as FishingHook.retrieve, just earlier: how the catch fights depends on what it is.
		final float luck = EnchantmentHelper.getFishingLuckBonus(serverLevel, rod, player) + player.getLuck();
		final LootParams params = new LootParams.Builder(serverLevel)
				.withParameter(LootContextParams.ORIGIN, hook.position())
				.withParameter(LootContextParams.TOOL, rod)
				.withParameter(LootContextParams.THIS_ENTITY, hook)
				.withLuck(luck)
				.create(LootContextParamSets.FISHING);
		final List<ItemStack> items;
		rolling = true;
		try {
			items = serverLevel.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.FISHING).getRandomItems(params);
		} finally {
			rolling = false;
		}
		if (items.isEmpty()) {
			return InteractionResult.PASS;
		}

		final Fight fight = new Fight(nextId++, player, hand, hook, items, FishingCatches.setup(items.getFirst(), luck, player.getRandom()));
		FIGHTS.put(player.getUUID(), fight);
		hook.nibble = HELD_NIBBLE;
		ServerPlayNetworking.send(player, new StartPayload(fight.id, fight.setup));
		level.playSound(null, hook.getX(), hook.getY(), hook.getZ(), SoundEvents.FISHING_BOBBER_SPLASH, SoundSource.NEUTRAL, 0.25F, 0.8F);
		return InteractionResult.SUCCESS;
	}

	private static void tick() {
		for (final Iterator<Fight> iterator = FIGHTS.values().iterator(); iterator.hasNext();) {
			final Fight fight = iterator.next();
			fight.ticks++;
			if (fight.player.hasDisconnected()) {
				iterator.remove();
			} else if (fight.hook.isRemoved() || fight.player.isRemoved() || fight.ticks > FishingMinigame.MAX_TICKS + LAG_ALLOWANCE) {
				iterator.remove();
				fight.hook.discard();
				ServerPlayNetworking.send(fight.player, new StopPayload(fight.id));
			} else {
				fight.hook.nibble = HELD_NIBBLE;
				if (fight.ticks % SPLASH_INTERVAL == 0 && fight.hook.level() instanceof final ServerLevel level) {
					level.sendParticles(ParticleTypes.FISHING, fight.hook.getX(), fight.hook.getY() + 0.3, fight.hook.getZ(), 4, 0.2, 0.0, 0.2, 0.1);
				}
			}
		}
	}

	private static void finish(final ServerPlayer player, final ResultPayload result) {
		final Fight fight = FIGHTS.get(player.getUUID());
		if (fight == null || fight.id != result.id()) {
			return;
		}
		FIGHTS.remove(player.getUUID());
		if (fight.hook.isRemoved() || player.fishing != fight.hook) {
			return;
		}
		final ItemStack rod = player.getItemInHand(fight.hand);
		if (result.won() && rod.getItem() instanceof FishingRodItem && fight.ticks + EARLY_ALLOWANCE >= FishingMinigame.minTicks(fight.setup)) {
			landing = fight;
			try {
				rod.use(player.level(), player, fight.hand);
			} finally {
				landing = null;
			}
		} else {
			fight.hook.discard();
			player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.NEUTRAL, 1.0F, 0.6F);
			player.sendOverlayMessage(Component.translatable("fishing.reticula.got_away"));
		}
	}

	private FishingMinigameEvents() {
	}
}
