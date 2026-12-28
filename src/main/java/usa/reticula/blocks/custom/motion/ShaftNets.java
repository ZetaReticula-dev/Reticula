package usa.reticula.blocks.custom.motion;

import usa.reticula.blocks.custom.power.Surroundings;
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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.motion.LargeBlock;
import usa.reticula.blocks.custom.power.Drive;
import usa.reticula.blocks.custom.power.PowerNets;

/** Everything that turns in one world. Moves on a few times a second, right after the power grids. */
public final class ShaftNets {
	private static final Map<ServerLevel, ShaftNets> LEVELS = new IdentityHashMap<>();
	private static final int TICKS_BETWEEN_STEPS = 5;
	private static final double SECONDS_PER_STEP = TICKS_BETWEEN_STEPS / 20.0;
	private static final int STEPS_BETWEEN_LOOKS = 2;
	/** Offers and wishes last a little longer than a step, so that there's no gap. */
	private static final int TICKS_ASKED = 2 * TICKS_BETWEEN_STEPS;
	/** Players only hear about it when a speed changes by more than this part of it. */
	private static final double WORTH_TELLING = 0.02;

	/** Something that pushes until the tick {@code until}. */
	private record Push(double level, long until) {
	}

	/** What a machine takes from a shaft. */
	private static final class Load {
		/** In kW, until the tick {@code until}. */
		private double kilowatts;
		/** Whether that's what it takes at the shaft's best speed, instead of at full speed. */
		private boolean shares;
		private long until;
		/** In kJ, since the machine last looked. */
		private double moved;
	}

	/** @param speed in turns a minute. @param kilowatts what it pushes, makes or uses */
	public record Reading(double speed, double kilowatts, boolean jammed) {
		private static final Reading NOTHING = new Reading(0.0, 0.0, false);
	}

	private final ServerLevel level;
	private final Map<BlockPos, ShaftNet> nets = new HashMap<>();
	private final Map<BlockPos, Push> pushes = new HashMap<>();
	private final Map<BlockPos, Load> loads = new HashMap<>();
	/** Of dynamos, motors and machines, in kW. */
	private final Map<BlockPos, Double> power = new HashMap<>();
	/** How fast things turned when what they were part of changed. They go on at that speed. */
	private final Map<BlockPos, Double> speeds = new HashMap<>();
	private long ticks;

	private ShaftNets(final ServerLevel level) {
		this.level = level;
	}

	public static ShaftNets of(final ServerLevel level) {
		return LEVELS.computeIfAbsent(level, ShaftNets::new);
	}

	/** Has to come after the power grids', so that dynamos hear how much was used of what they've just offered. */
	public static void register() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.tickRateManager().runsNormally()) {
				List.copyOf(LEVELS.values()).forEach(ShaftNets::tick);
			}
		});
		ServerLevelEvents.UNLOAD.register((server, level) -> LEVELS.remove(level));
		ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE.register((level, chunk, before, after) -> {
			final ShaftNets nets = LEVELS.get(level);
			if (nets != null && (before == FullChunkStatus.INACCESSIBLE) != (after == FullChunkStatus.INACCESSIBLE)) {
				final long pos = chunk.getPos().pack();
				nets.all().stream().filter(net -> net.isIn(pos) || net.endsAt(pos)).forEach(nets::drop);
			}
		});
	}

	/** Called for every block change in every dimension, so it has to give up quickly. */
	public static void blockChanged(final ServerLevel level, final BlockPos pos) {
		final ShaftNets nets = LEVELS.get(level);
		if (nets == null || nets.nets.isEmpty()) {
			return;
		}
		final BlockState now = level.getBlockState(pos);
		final ShaftNet net = nets.nets.get(pos);
		if (net == null ? !MotionPart.isPart(now.getBlock()) : !net.isOutdated(pos, now)) {
			return;
		}
		nets.drop(net);
		for (final Direction side : Direction.values()) {
			nets.drop(nets.nets.get(pos.relative(side)));
		}
	}

	private Set<ShaftNet> all() {
		final Set<ShaftNet> all = Collections.newSetFromMap(new IdentityHashMap<>());
		all.addAll(this.nets.values());
		return all;
	}

	private void drop(final @Nullable ShaftNet net) {
		if (net != null) {
			net.parts().forEach(pos -> this.speeds.put(pos, Math.abs(net.speed(pos))));
			net.blocks().forEach(pos -> this.nets.remove(pos, net));
		}
	}

	private @Nullable ShaftNet net(final BlockPos pos) {
		final ShaftNet known = this.nets.get(pos);
		if (known != null) {
			return known;
		}
		final ShaftNet made = ShaftNet.of(this.level, pos, this.level::isLoaded);
		if (made != null) {
			made.blocks().forEach(block -> this.nets.put(block, made));
			// A flywheel that's let into something that stands still has to share what it has.
			double energy = 0.0;
			for (final BlockPos part : made.parts()) {
				final double speed = this.speeds.getOrDefault(part, 0.0) / Drive.FULL_SPEED;
				energy += ((MotionPart) this.level.getBlockState(part).getBlock()).inertia() * speed * speed;
			}
			made.drive().setEnergy(made.jammed() ? 0.0 : energy);
		}
		return made;
	}

	/** Makes sure that what this block is part of moves at all. Anything that pushes, and every dynamo and motor, has to call it now and then. */
	void wake(final BlockPos pos) {
		this.net(pos);
	}

	/** Lets something push for a while. @param level how much of its power it has, where 1 is all */
	public void push(final BlockPos source, final double level, final int ticks) {
		this.pushes.put(source.immutable(), new Push(level, this.ticks + ticks));
		this.net(source);
	}

	/** Lets a machine take work out of a shaft for a while. A slow shaft gives less. @param kilowatts what it takes at full speed */
	public void load(final BlockPos bearing, final double kilowatts, final int ticks) {
		this.load(bearing, kilowatts, false, ticks);
	}

	/**
	 * The same for a machine that works at any speed, so that a water wheel or a crank can go right on it. It never takes more than what pushes the
	 * shaft can give, so it gets slower but doesn't stall it. Machines on one shaft share what there is.
	 */
	public void share(final BlockPos machine, final double kilowatts, final int ticks) {
		this.load(machine, kilowatts, true, ticks);
	}

	private void load(final BlockPos machine, final double kilowatts, final boolean shares, final int ticks) {
		final Load load = this.loads.computeIfAbsent(machine.immutable(), pos -> new Load());
		load.kilowatts = kilowatts;
		load.shares = shares;
		load.until = this.ticks + ticks;
		this.net(machine);
	}

	/** What a machine really got since the last time it asked this, in kJ. */
	public double collect(final BlockPos bearing) {
		final Load load = this.loads.get(bearing);
		if (load == null) {
			return 0.0;
		}
		final double moved = load.moved;
		load.moved = 0.0;
		return moved;
	}

	/** Works for any block of a wheel. */
	public Reading read(final BlockPos pos) {
		final BlockPos part = LargeBlock.middle(pos, this.level.getBlockState(pos));
		final ShaftNet net = this.net(part);
		if (net == null) {
			return Reading.NOTHING;
		}
		final Drive.Source source = net.sources().get(part);
		return new Reading(Math.abs(net.speed(part)), source == null ? this.power.getOrDefault(part, 0.0) : source.made(), net.jammed());
	}

	/** For ships, whose blocks are swapped without telling anyone. Whatever turned there before has nothing to do with them. */
	public void forget(final Iterable<BlockPos> blocks) {
		blocks.forEach(pos -> this.drop(this.nets.get(pos)));
		blocks.forEach(this.speeds::remove);
	}

	private void tick() {
		if (++this.ticks % TICKS_BETWEEN_STEPS != 0) {
			return;
		}
		// What's left of something that came apart has to run down, and be drawn as it is.
		for (final BlockPos pos : List.copyOf(this.speeds.keySet())) {
			this.net(pos);
		}
		this.speeds.clear();
		this.pushes.values().removeIf(push -> push.until < this.ticks);
		this.loads.values().removeIf(load -> load.until < this.ticks);
		this.power.clear();
		final boolean look = this.ticks % (TICKS_BETWEEN_STEPS * STEPS_BETWEEN_LOOKS) == 0;
		for (final ShaftNet net : this.all()) {
			this.step(net);
			// A flying ship is drawn from its block models alone, and each change would mean drawing all of it again.
			if (look && !Surroundings.get().isMoving(this.level)) {
				this.show(net);
			}
		}
	}

	private void step(final ShaftNet net) {
		final PowerNets grids = PowerNets.of(this.level);
		double given = 0.0;
		for (final BlockPos motor : net.motors().keySet()) {
			final double used = grids.collect(motor);
			given += used * Drive.EFFICIENCY;
			net.motors().get(motor).set(this.level.hasNeighborSignal(motor) ? 0.0 : 1.0);
			this.power.put(motor, used / SECONDS_PER_STEP);
		}
		double taken = 0.0;
		for (final BlockPos dynamo : net.dynamos()) {
			final double made = grids.collectMade(dynamo);
			taken += made / Drive.EFFICIENCY;
			this.power.put(dynamo, made / SECONDS_PER_STEP);
		}
		net.sources().forEach((pos, source) -> {
			final Push push = this.pushes.get(pos);
			source.set(push == null ? 0.0 : push.level);
		});
		taken += this.work(net);
		net.step(SECONDS_PER_STEP, given, taken);
		for (final BlockPos motor : net.motors().keySet()) {
			final boolean off = net.jammed() || this.level.hasNeighborSignal(motor);
			grids.run(motor, off ? 0.0 : MotorBlock.POWER_USE * Drive.motor(Math.abs(net.speed(motor))), TICKS_ASKED);
		}
		for (final BlockPos dynamo : net.dynamos()) {
			grids.offer(dynamo, DynamoBlock.POWER * Drive.dynamo(Math.abs(net.speed(dynamo))), TICKS_ASKED);
		}
	}

	/**
	 * How much of what the sharing machines asked for they get. A shaft that's held to its best speed gives the most, so they take all of it there, and
	 * much less when it's slower, so that it always gets back up. Asking for less than there is lets it run faster.
	 */
	private double share(final ShaftNet net) {
		double asked = 0.0;
		for (final BlockPos machine : net.workers()) {
			final Load load = this.loads.get(machine);
			asked += load != null && load.shares ? load.kilowatts : 0.0;
		}
		if (asked <= 0.0) {
			return 0.0;
		}
		final Drive.Best best = net.drive().best(net.motors().values());
		final double speed = net.drive().turnsPerMinute() / Drive.FULL_SPEED;
		if (best.kilowatts() <= 0.0) {
			// Nothing pushes. It lives off a flywheel.
			return Math.min(1.0, speed);
		}
		final double slower = speed / best.speed();
		return Math.min(1.0, Math.min(1.0, best.kilowatts() / asked) * slower * slower);
	}

	/** What machines take in one step. Never more than half of what's in the shaft, or it would stop and start all the time. @return in kJ */
	private double work(final ShaftNet net) {
		final Map<BlockPos, Double> wanted = new HashMap<>();
		double all = 0.0;
		final double share = this.share(net);
		for (final BlockPos machine : net.workers()) {
			final Load load = this.loads.get(machine);
			if (load != null) {
				final double work = load.kilowatts * (load.shares ? share : Math.min(1.0, Math.abs(net.speed(machine)) / Drive.FULL_SPEED)) * SECONDS_PER_STEP;
				wanted.put(machine, work);
				all += work;
			}
		}
		final double most = net.drive().energy() / 2.0;
		final double part = all > most ? most / all : 1.0;
		wanted.forEach((machine, work) -> {
			this.loads.get(machine).moved += work * part;
			this.power.put(machine, work * part / SECONDS_PER_STEP);
		});
		return all * part;
	}

	/** Tells players how fast everything turns now, if that has changed enough to see. */
	private void show(final ShaftNet net) {
		final double now = net.drive().turnsPerMinute();
		if (now == net.shown || now > 0.0 && net.shown > 0.0 && Math.abs(now - net.shown) < WORTH_TELLING * net.shown) {
			return;
		}
		net.shown = now;
		final long time = this.level.getGameTime();
		for (final BlockPos pos : List.copyOf(net.parts())) {
			final BlockState state = this.level.getBlockState(pos);
			final BlockState next = MotionPart.turning(state, now > 0.0);
			if (next != state) {
				this.level.setBlock(pos, next, Block.UPDATE_CLIENTS);
			}
			if (this.level.getBlockEntity(pos) instanceof ShownTurning part) {
				part.show(net.speed(pos), net.angle(pos), time);
			}
		}
	}
}
