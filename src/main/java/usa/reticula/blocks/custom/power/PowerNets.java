package usa.reticula.blocks.custom.power;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.power.BreakerBlock;
import usa.reticula.blocks.custom.power.PowerPart;
import usa.reticula.blocks.custom.power.Circuit;
import usa.reticula.blocks.custom.power.WireHeat;

/**
 * Every live grid in one world. Works the same for a base on the ground and for a flying ship, whose real blocks are in the ship dimension.
 * Machines ask for power and are told how much of it they get, and generators offer some and are told how much of that was used. What flows
 * is worked out a few times a second, from what was asked for since the last time.
 */
public final class PowerNets {
	private static final Map<ServerLevel, PowerNets> LEVELS = new IdentityHashMap<>();
	private static final int TICKS_BETWEEN_STEPS = 5;
	private static final double TICKS_PER_SECOND = 20.0;
	private static final double SECONDS_PER_STEP = TICKS_BETWEEN_STEPS / TICKS_PER_SECOND;
	private static final int TICKS_UNTIL_FORGOTTEN = 200;
	private static final double WARNING_DISTANCE = 32.0;

	/** @param volts and {@code amps} right at that block */
	public record Reading(double volts, double amps) {
		private static final Reading NOTHING = new Reading(0.0, 0.0);
	}

	/** One machine or generator. It's kept apart from the grid, because that's thrown away whenever a block of it changes. */
	private static final class Account {
		/** In kW, until the tick {@code until}. */
		private double rate;
		private long until = Long.MIN_VALUE;
		/** In kJ, on top of that. */
		private double once;
		/** What that came to in the last step, in kW. */
		private double last;
		/** In kJ, since somebody last looked. */
		private double moved;
		private long lastUsed;

		private double settle(final long now) {
			this.last = this.once / SECONDS_PER_STEP + (this.until >= now ? this.rate : 0.0);
			this.once = 0.0;
			return this.last;
		}

		private double collect() {
			final double collected = this.moved;
			this.moved = 0.0;
			return collected;
		}
	}

	private final ServerLevel level;
	private final Map<BlockPos, PowerNet> nets = new HashMap<>();
	private final Map<BlockPos, Account> machines = new HashMap<>();
	private final Map<BlockPos, Account> generators = new HashMap<>();
	/** Only cables that are warmer than they should be. */
	private final Map<BlockPos, Double> heat = new HashMap<>();
	private long ticks;

	private PowerNets(final ServerLevel level) {
		this.level = level;
	}

	public static PowerNets of(final ServerLevel level) {
		return LEVELS.computeIfAbsent(level, PowerNets::new);
	}

	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.tickRateManager().runsNormally()) {
				List.copyOf(LEVELS.values()).forEach(PowerNets::tick);
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> LEVELS.remove(level));
		ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE.register((level, chunk, before, after) -> {
			final PowerNets nets = LEVELS.get(level);
			if (nets != null && (before == FullChunkStatus.INACCESSIBLE) != (after == FullChunkStatus.INACCESSIBLE)) {
				final long pos = chunk.getPos().pack();
				nets.all().stream().filter(net -> net.isIn(pos) || net.endsAt(pos)).forEach(nets::drop);
			}
		});
	}

	/** Called for every block change in every dimension, so it has to give up quickly. */
	public static void blockChanged(final ServerLevel level, final BlockPos pos) {
		final PowerNets nets = LEVELS.get(level);
		if (nets == null || nets.nets.isEmpty()) {
			return;
		}
		final BlockState now = level.getBlockState(pos);
		final PowerNet net = nets.nets.get(pos);
		// Batteries and fans change their looks all the time. That makes no difference to the grid.
		if (net == null ? !(now.getBlock() instanceof PowerPart) : !net.isOutdated(pos, now)) {
			return;
		}
		nets.drop(net);
		for (final Direction side : Direction.values()) {
			nets.drop(nets.nets.get(pos.relative(side)));
		}
	}

	private Set<PowerNet> all() {
		final Set<PowerNet> all = Collections.newSetFromMap(new IdentityHashMap<>());
		all.addAll(this.nets.values());
		return all;
	}

	/** It's made again as soon as somebody needs it. */
	private void drop(final @Nullable PowerNet net) {
		if (net != null) {
			net.members().forEach(pos -> this.nets.remove(pos, net));
		}
	}

	private @Nullable PowerNet net(final BlockPos pos) {
		final PowerNet known = this.nets.get(pos);
		if (known != null) {
			return known;
		}
		final PowerNet made = PowerNet.of(this.level, pos, this.level::isLoaded);
		if (made != null) {
			made.members().forEach(member -> this.nets.put(member, made));
			// Goes by what everything was doing a moment ago, so that nothing flickers when a block is placed.
			made.solve(this.level, user -> last(this.machines, user), generator -> last(this.generators, generator));
		}
		return made;
	}

	private static double last(final Map<BlockPos, Account> accounts, final BlockPos pos) {
		final Account account = accounts.get(pos);
		return account == null ? 0.0 : account.last;
	}

	private Account account(final Map<BlockPos, Account> accounts, final BlockPos pos) {
		final Account account = accounts.computeIfAbsent(pos.immutable(), at -> new Account());
		account.lastUsed = this.ticks;
		return account;
	}

	/** How well a machine works on the voltage it gets, from 0 to 1. For a large engine that's asked of its middle. */
	public double strength(final BlockPos machine) {
		final PowerNet net = this.net(machine);
		final Circuit.Load load = net == null ? null : net.users().get(machine);
		return load == null ? 0.0 : load.strength();
	}

	/** Runs a machine for one tick. @param kilowatts what it uses at full voltage. @return {@link #strength}. It uses that much less, too */
	public double run(final BlockPos machine, final double kilowatts) {
		this.account(this.machines, machine).once += kilowatts / TICKS_PER_SECOND;
		return this.strength(machine);
	}

	/** The same, but for a while. Replaces what the machine asked for before. */
	public double run(final BlockPos machine, final double kilowatts, final int ticks) {
		final Account account = this.account(this.machines, machine);
		account.rate = kilowatts;
		account.until = this.ticks + ticks;
		return this.strength(machine);
	}

	/** What a machine really got since the last time it asked this, in kJ. */
	public double collect(final BlockPos machine) {
		return this.account(this.machines, machine).collect();
	}

	/** Lets a generator make up to this much for a while. Replaces what it offered before. */
	public void offer(final BlockPos generator, final double kilowatts, final int ticks) {
		final Account account = this.account(this.generators, generator);
		account.rate = kilowatts;
		account.until = this.ticks + ticks;
		this.net(generator);
	}

	/** What a generator really made since the last time it asked this, in kJ. */
	public double collectMade(final BlockPos generator) {
		return this.account(this.generators, generator).collect();
	}

	/** Only for blocks that {@link PowerPart#measuresPower}. */
	public Reading read(final BlockPos pos) {
		final PowerNet net = this.net(pos);
		return net == null ? Reading.NOTHING : new Reading(net.volts(pos), net.amps(pos));
	}

	/** For ships, whose blocks are swapped without telling anyone. */
	void forget(final Iterable<BlockPos> blocks) {
		blocks.forEach(pos -> this.drop(this.nets.get(pos)));
	}

	private void tick() {
		if (++this.ticks % TICKS_BETWEEN_STEPS != 0) {
			return;
		}
		for (final PowerNet net : this.all()) {
			this.step(net);
		}
		if (this.ticks % TICKS_UNTIL_FORGOTTEN == 0) {
			this.machines.values().removeIf(account -> this.ticks - account.lastUsed > TICKS_UNTIL_FORGOTTEN);
			this.generators.values().removeIf(account -> this.ticks - account.lastUsed > TICKS_UNTIL_FORGOTTEN);
		}
	}

	private void step(final PowerNet net) {
		net.solve(this.level, user -> this.settle(this.machines, user), generator -> this.settle(this.generators, generator));
		double wanted = 0.0;
		double got = 0.0;
		for (final PowerNet.Bank bank : net.banks()) {
			final double amount = bank.battery().given() * SECONDS_PER_STEP;
			if (amount > 0.0) {
				wanted += amount;
				got += bank.take(this.level, amount);
			} else if (amount < 0.0) {
				bank.give(this.level, -amount);
			}
		}
		for (final Map.Entry<BlockPos, Circuit.Generator> generator : net.generators().entrySet()) {
			final double made = generator.getValue().made() * SECONDS_PER_STEP;
			final Account account = this.generators.get(generator.getKey());
			if (account != null) {
				account.moved += made;
			}
			wanted += made;
			got += made;
		}
		// Less than all of it only when a battery ran out halfway.
		final double part = wanted > 0.0 ? got / wanted : 0.0;
		for (final Map.Entry<BlockPos, Circuit.Load> user : net.users().entrySet()) {
			final Account account = this.machines.get(user.getKey());
			if (account != null) {
				account.moved += user.getValue().used() * SECONDS_PER_STEP * part;
			}
		}
		if (!this.tripBreakers(net)) {
			this.warmUp(net);
		}
	}

	private double settle(final Map<BlockPos, Account> accounts, final BlockPos pos) {
		final Account account = accounts.get(pos);
		return account == null ? 0.0 : account.settle(this.ticks);
	}

	/** @return whether any did. Then the grid isn't what it was, and has to be left alone */
	private boolean tripBreakers(final PowerNet net) {
		boolean tripped = false;
		for (final BlockPos pos : net.measured()) {
			final BlockState state = this.level.getBlockState(pos);
			if (state.getBlock() instanceof BreakerBlock && net.amps(pos) > BreakerBlock.mostAmps(state)) {
				BreakerBlock.trip(state, this.level, pos);
				tripped = true;
			}
		}
		return tripped;
	}

	private void warmUp(final PowerNet net) {
		// Where cables branch, one block can be the weakest of several runs. The busiest of them counts.
		final Map<BlockPos, Double> loads = new HashMap<>();
		net.runs().forEach(run -> loads.merge(run.weakest(), run.load(), Math::max));
		for (final Map.Entry<BlockPos, Double> cable : loads.entrySet()) {
			final BlockPos pos = cable.getKey();
			final double before = this.heat.getOrDefault(pos, 0.0);
			final double load = cable.getValue();
			if (before <= 0.0 && load <= 1.0) {
				continue;
			}
			final double now = WireHeat.after(before, load, SECONDS_PER_STEP);
			if (now >= WireHeat.BURNS) {
				this.heat.remove(pos);
				this.burn(pos);
				// Without that cable everything flows differently.
				return;
			}
			if (now <= 0.0) {
				this.heat.remove(pos);
				continue;
			}
			this.heat.put(pos, now);
			if (now >= WireHeat.SMOKES) {
				this.level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 2, 0.15, 0.1, 0.15, 0.01);
				if (before < WireHeat.SMOKES) {
					this.level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.4F, 1.6F);
					tellNearby(this.level, pos, Component.translatable("message.reticula.cable.hot").withStyle(ChatFormatting.GOLD));
				}
			}
		}
	}

	private void burn(final BlockPos pos) {
		this.level.destroyBlock(pos, false);
		this.level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.8F);
		tellNearby(this.level, pos, Component.translatable("message.reticula.cable.burnt").withStyle(ChatFormatting.RED));
	}

	/** Tells players beside a block, or everyone on its ship if it's on one. */
	public static void tellNearby(final ServerLevel level, final BlockPos pos, final Component text) {
		Collection<ServerPlayer> heard = Surroundings.get().crew(level, pos);
		if (heard == null) {
			heard = level.players().stream().filter(player -> player.position().distanceTo(Vec3.atCenterOf(pos)) < WARNING_DISTANCE).toList();
		}
		heard.forEach(player -> player.sendSystemMessage(text));
	}
}
