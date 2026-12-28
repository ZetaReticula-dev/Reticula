package usa.reticula.blocks.custom.power;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.power.BatteryBlockEntity;
import usa.reticula.blocks.custom.motion.LargeBlock;
import usa.reticula.blocks.custom.power.PowerPart;
import usa.reticula.blocks.custom.power.Circuit;

/**
 * Real blocks as a {@link Circuit}: everything that's joined by cables, including grids that only share a machine. Stays right until one
 * of its blocks changes. A straight run of cable is a single wire, so a long ship isn't much more work than a short one.
 */
final class PowerNet {
	/** Batteries and generators that touch each other. They act as one. */
	record Bank(Circuit.Battery battery, List<BlockPos> cells) {
		private List<BatteryBlockEntity> found(final BlockGetter level) {
			final List<BatteryBlockEntity> found = new ArrayList<>();
			for (final BlockPos pos : this.cells) {
				if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
					found.add(battery);
				}
			}
			found.sort(Comparator.comparingDouble(BatteryBlockEntity::power));
			return found;
		}

		/** Drains the batteries evenly, so none of them runs out long before the rest. @return how much there was */
		double take(final BlockGetter level, final double amount) {
			// Emptiest first: what it's too empty to give is shared by those after it.
			final List<BatteryBlockEntity> cells = this.found(level);
			double left = amount;
			for (int i = 0; i < cells.size(); i++) {
				left -= cells.get(i).take(left / (cells.size() - i));
			}
			return amount - left;
		}

		/** Charges them evenly. Whatever doesn't fit is lost. */
		void give(final BlockGetter level, final double amount) {
			// Fullest first: what doesn't fit in it is shared by those after it.
			final List<BatteryBlockEntity> cells = this.found(level).reversed();
			double left = amount;
			for (int i = 0; i < cells.size(); i++) {
				left -= cells.get(i).add(left / (cells.size() - i));
			}
		}
	}

	/** A run of cable without branches. @param blocks every cable that's part of it, also the ones at its ends that are part of others */
	record Run(Circuit.Wire wire, List<BlockPos> blocks, double mostAmps) {
		/** 1 is all it can carry for good. */
		double load() {
			return Math.abs(this.wire.amps()) / this.mostAmps;
		}

		/** The one that gives out first. */
		BlockPos weakest() {
			return this.blocks.get(this.blocks.size() / 2);
		}
	}

	/** What about a block matters for the circuit. @param sides a bit for each side that cables fit on */
	private record Member(Block block, boolean passes, int sides) {
		private static Member of(final BlockState state) {
			final PowerPart part = (PowerPart) state.getBlock();
			int sides = 0;
			for (final Direction side : Direction.values()) {
				sides |= part.joinsCable(state, side) ? 1 << side.ordinal() : 0;
			}
			return new Member(state.getBlock(), part.passesPower(state), sides);
		}
	}

	private final Circuit circuit = new Circuit();
	private final Map<BlockPos, Member> members = new HashMap<>();
	private final Map<BlockPos, Integer> nodes = new HashMap<>();
	private final Map<BlockPos, Circuit.Load> users = new LinkedHashMap<>();
	private final Map<BlockPos, Circuit.Generator> generators = new LinkedHashMap<>();
	private final List<Bank> banks = new ArrayList<>();
	private final List<Run> runs = new ArrayList<>();
	private final List<BlockPos> measured = new ArrayList<>();
	private final Set<Long> chunks = new HashSet<>();
	private final Set<Long> missing = new HashSet<>();
	/** What it was last solved for. As long as that stays the same, so does the answer. */
	private List<Object> given = List.of();

	private PowerNet() {
	}

	/** @param aboard which blocks may be looked at. @return null if there's nothing to do with power at {@code start} */
	static @Nullable PowerNet of(final BlockGetter level, final BlockPos start, final Predicate<BlockPos> aboard) {
		if (!aboard.test(start) || !isPart(level.getBlockState(start))) {
			return null;
		}
		final PowerNet net = new PowerNet();
		net.follow(level, start, aboard);
		net.addNodes(level);
		net.addWires(level);
		net.addUsers(level);
		return net;
	}

	private static boolean isPart(final BlockState state) {
		return state.getBlock() instanceof PowerPart part && (part.passesPower() || part.usesPower());
	}

	private static boolean passes(final BlockState state) {
		return state.getBlock() instanceof PowerPart part && part.passesPower(state);
	}

	private static boolean isCable(final BlockState state) {
		return state.getBlock() instanceof PowerPart part && Double.isFinite(part.mostAmps());
	}

	private static boolean isUser(final BlockState state) {
		return state.getBlock() instanceof PowerPart part && part.usesPower();
	}

	/** Finds every block of it. */
	private void follow(final BlockGetter level, final BlockPos start, final Predicate<BlockPos> aboard) {
		final Deque<BlockPos> queue = new ArrayDeque<>();
		this.add(level, start, queue);
		while (!queue.isEmpty()) {
			final BlockPos pos = queue.remove();
			final BlockState state = level.getBlockState(pos);
			for (final Direction side : Direction.values()) {
				final BlockPos next = pos.relative(side);
				if (this.members.containsKey(next)) {
					continue;
				}
				if (!aboard.test(next)) {
					this.missing.add(ChunkPos.pack(next));
					continue;
				}
				final BlockState there = level.getBlockState(next);
				if (PowerPart.joined(state, side, there) && (passes(state) && (passes(there) || isUser(there)) || isUser(state) && passes(there))) {
					this.add(level, next, queue);
				}
			}
		}
	}

	/** Large engines come with all of their blocks, because cables can join any of them. */
	private void add(final BlockGetter level, final BlockPos pos, final Deque<BlockPos> queue) {
		final BlockState state = level.getBlockState(pos);
		final Iterable<BlockPos> blocks = state.getBlock() instanceof LargeBlock engine
				? engine.blocks(LargeBlock.middle(pos, state), state.getValue(LargeBlock.FACING)) : List.of(pos);
		for (final BlockPos block : blocks) {
			final BlockPos fixed = block.immutable();
			final BlockState there = level.getBlockState(fixed);
			// Half an engine can be missing for a moment, while it's being placed or broken.
			if (there.is(state.getBlock()) && !this.members.containsKey(fixed)) {
				this.members.put(fixed, Member.of(there));
				this.chunks.add(ChunkPos.pack(fixed));
				queue.add(fixed);
			}
		}
	}

	/** Blocks that power can flow to from here. */
	private List<BlockPos> next(final BlockGetter level, final BlockPos pos) {
		final List<BlockPos> next = new ArrayList<>();
		final BlockState state = level.getBlockState(pos);
		for (final Direction side : Direction.values()) {
			final BlockPos there = pos.relative(side);
			if (this.members.containsKey(there) && passes(level.getBlockState(there)) && PowerPart.joined(state, side, level.getBlockState(there))) {
				next.add(there);
			}
		}
		return next;
	}

	/** Batteries and generators that touch share a node. Meters and breakers have one each, and so do cables where something branches off. */
	private void addNodes(final BlockGetter level) {
		for (final BlockPos start : this.members.keySet()) {
			final BlockState state = level.getBlockState(start);
			if (this.nodes.containsKey(start) || !passes(state)) {
				continue;
			}
			if (isCable(state)) {
				if (this.next(level, start).size() != 2 || this.touchesUser(level, start)) {
					this.nodes.put(start, this.circuit.node());
				}
			} else if (((PowerPart) state.getBlock()).measuresPower()) {
				this.nodes.put(start, this.circuit.node());
				this.measured.add(start);
			} else {
				this.addBank(level, start);
			}
		}
	}

	private boolean touchesUser(final BlockGetter level, final BlockPos pos) {
		for (final Direction side : Direction.values()) {
			if (this.members.containsKey(pos.relative(side)) && isUser(level.getBlockState(pos.relative(side)))) {
				return true;
			}
		}
		return false;
	}

	private void addBank(final BlockGetter level, final BlockPos start) {
		final int node = this.circuit.node();
		final List<BlockPos> cells = new ArrayList<>();
		final Deque<BlockPos> queue = new ArrayDeque<>();
		queue.add(start);
		this.nodes.put(start, node);
		while (!queue.isEmpty()) {
			final BlockPos pos = queue.remove();
			if (level.getBlockEntity(pos) instanceof BatteryBlockEntity) {
				cells.add(pos);
			}
			if (((PowerPart) level.getBlockState(pos).getBlock()).makesPower()) {
				this.generators.put(pos, this.circuit.generator(node));
			}
			for (final BlockPos next : this.next(level, pos)) {
				final BlockState there = level.getBlockState(next);
				if (!isCable(there) && !((PowerPart) there.getBlock()).measuresPower() && this.nodes.putIfAbsent(next, node) == null) {
					queue.add(next);
				}
			}
		}
		if (!cells.isEmpty()) {
			this.banks.add(new Bank(this.circuit.battery(node, cells.size()), List.copyOf(cells)));
		}
	}

	private void addWires(final BlockGetter level) {
		final Set<BlockPos> done = new HashSet<>();
		for (final Map.Entry<BlockPos, Integer> start : this.nodes.entrySet()) {
			for (final BlockPos first : this.next(level, start.getKey())) {
				if (this.nodes.containsKey(first) ? start.getKey().compareTo(first) < 0 : !done.contains(first)) {
					this.addWire(level, start.getKey(), first, done);
				}
			}
		}
	}

	/** Follows a run of cable from one node to the next. */
	private void addWire(final BlockGetter level, final BlockPos start, final BlockPos first, final Set<BlockPos> done) {
		final List<BlockPos> path = new ArrayList<>(List.of(start));
		BlockPos before = start;
		BlockPos at = first;
		while (!this.nodes.containsKey(at)) {
			path.add(at);
			done.add(at);
			final List<BlockPos> next = this.next(level, at);
			final BlockPos onward = next.getFirst().equals(before) ? next.getLast() : next.getFirst();
			before = at;
			at = onward;
		}
		path.add(at);
		final int from = this.nodes.get(start);
		final int to = this.nodes.get(at);
		if (from == to) {
			return;
		}
		double ohms = 0.0;
		double mostAmps = Double.POSITIVE_INFINITY;
		final List<BlockPos> cables = new ArrayList<>();
		for (int i = 0; i < path.size(); i++) {
			final PowerPart part = (PowerPart) level.getBlockState(path.get(i)).getBlock();
			// From the middle of the first block to the middle of the last.
			ohms += i == 0 || i == path.size() - 1 ? part.ohms() / 2.0 : part.ohms();
			mostAmps = Math.min(mostAmps, part.mostAmps());
			if (Double.isFinite(part.mostAmps())) {
				cables.add(path.get(i));
			}
		}
		final double most = mostAmps;
		cables.removeIf(pos -> ((PowerPart) level.getBlockState(pos).getBlock()).mostAmps() > most);
		final Circuit.Wire wire = this.circuit.wire(from, to, ohms);
		if (!cables.isEmpty()) {
			this.runs.add(new Run(wire, List.copyOf(cables), mostAmps));
		}
	}

	private void addUsers(final BlockGetter level) {
		final Map<BlockPos, Set<Integer>> found = new LinkedHashMap<>();
		for (final BlockPos pos : this.members.keySet()) {
			final BlockState state = level.getBlockState(pos);
			if (isUser(state)) {
				final Set<Integer> plugs = found.computeIfAbsent(LargeBlock.middle(pos, state), middle -> new LinkedHashSet<>());
				this.next(level, pos).forEach(next -> plugs.add(this.nodes.get(next)));
			}
		}
		found.forEach((pos, plugs) -> {
			if (!plugs.isEmpty()) {
				this.users.put(pos, this.circuit.load(plugs.stream().mapToInt(Integer::intValue).toArray()));
			}
		});
	}

	/** Works out what flows where. @param wanted what each machine would use at full voltage, and {@code offered} what each generator could make, in kW */
	void solve(final BlockGetter level, final ToDoubleFunction<BlockPos> wanted, final ToDoubleFunction<BlockPos> offered) {
		final List<Object> now = new ArrayList<>();
		for (final Map.Entry<BlockPos, Circuit.Load> user : this.users.entrySet()) {
			final double kilowatts = wanted.applyAsDouble(user.getKey());
			user.getValue().set(kilowatts);
			now.add(kilowatts);
		}
		for (final Map.Entry<BlockPos, Circuit.Generator> generator : this.generators.entrySet()) {
			final double kilowatts = offered.applyAsDouble(generator.getKey());
			generator.getValue().set(kilowatts);
			now.add(kilowatts);
		}
		for (final Bank bank : this.banks) {
			boolean canGive = false;
			boolean canTake = false;
			for (final BlockPos pos : bank.cells) {
				if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
					canGive |= battery.power() > 0.0;
					canTake |= battery.power() < BatteryBlockEntity.CAPACITY;
				}
			}
			bank.battery.set(canGive, canTake);
			now.add(canGive);
			now.add(canTake);
		}
		if (!now.equals(this.given)) {
			this.given = now;
			this.circuit.solve();
		}
	}

	/** Whether it has to be worked out again because of what's at that spot now. */
	boolean isOutdated(final BlockPos pos, final BlockState now) {
		return !(now.getBlock() instanceof PowerPart) || !Member.of(now).equals(this.members.get(pos));
	}

	Set<BlockPos> members() {
		return this.members.keySet();
	}

	Map<BlockPos, Circuit.Load> users() {
		return this.users;
	}

	Map<BlockPos, Circuit.Generator> generators() {
		return this.generators;
	}

	List<Bank> banks() {
		return this.banks;
	}

	List<Run> runs() {
		return this.runs;
	}

	/** Meters and breakers. */
	List<BlockPos> measured() {
		return this.measured;
	}

	boolean isIn(final long chunk) {
		return this.chunks.contains(chunk);
	}

	/** Whether it might go on in a chunk that wasn't loaded. */
	boolean endsAt(final long chunk) {
		return this.missing.contains(chunk);
	}

	double volts(final BlockPos pos) {
		final Integer node = this.nodes.get(pos);
		return node == null ? 0.0 : this.circuit.volts(node);
	}

	double amps(final BlockPos pos) {
		final Integer node = this.nodes.get(pos);
		return node == null ? 0.0 : this.circuit.ampsThrough(node);
	}
}
