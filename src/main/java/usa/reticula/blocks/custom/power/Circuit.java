package usa.reticula.blocks.custom.power;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * Batteries, generators and machines joined by wires that have resistance. Works out the voltage everywhere and what flows where.
 * There are no return wires: the hull is the way back. Power is in kW, which is what the rest of the mod calls power a second.
 */
public final class Circuit {
	/** What batteries give and machines want, in volts. */
	public static final double VOLTS = 100.0;
	/** Generators push a little harder than batteries, or they could never charge one. */
	public static final double GENERATOR_VOLTS = 110.0;
	/** Down to this part of its voltage a machine works as well as ever. */
	public static final double FULL_ABOVE = 0.9;
	/** And at this part it stops. */
	public static final double STOPS_AT = 0.5;
	/** Inside one battery. Ten side by side have a tenth of it. */
	private static final double BATTERY_OHMS = 0.005;
	private static final double GENERATOR_OHMS = 0.01;
	private static final double WATTS = 1000.0;

	private static final int MOST_ROUNDS = 60;
	/** After this many rounds without an answer it takes smaller and smaller steps, so that it can't swing back and forth forever. */
	private static final int PATIENT_ROUNDS = 10;
	private static final int MOST_MOVES = 4;
	private static final double LONGEST_STEP = 20.0;
	private static final double CLOSE_ENOUGH = 1.0E-4;
	private static final double WORTH_MOVING = 0.5;
	private static final double EXACT = 1.0E-10;

	/** Joins two nodes. */
	public static final class Wire {
		private final int from;
		private final int to;
		private final double siemens;
		private double amps;

		private Wire(final int from, final int to, final double ohms) {
			this.from = from;
			this.to = to;
			this.siemens = 1.0 / ohms;
		}

		public int from() {
			return this.from;
		}

		public int to() {
			return this.to;
		}

		/** Below zero if it flows from {@link #to} to {@link #from}. */
		public double amps() {
			return this.amps;
		}
	}

	/** One battery or several that touch. */
	public static final class Battery {
		private final int node;
		private final double siemens;
		private boolean canGive;
		private boolean canTake;
		private boolean joined;
		private double given;

		private Battery(final int node, final int cells) {
			this.node = node;
			this.siemens = cells / BATTERY_OHMS;
		}

		/** @param canGive whether there's anything in it, and {@code canTake} whether there's room for more */
		public void set(final boolean canGive, final boolean canTake) {
			this.canGive = canGive;
			this.canTake = canTake;
		}

		/** In kW. Below zero while it's charging. */
		public double given() {
			return this.given;
		}
	}

	/** Makes as much as is asked of it, up to what it can. */
	public static final class Generator {
		private final int node;
		private double most;
		private boolean flatOut;
		private double made;

		private Generator(final int node) {
			this.node = node;
		}

		/** @param most in kW, or 0 when it isn't running */
		public void set(final double most) {
			this.most = most;
		}

		/** In kW. */
		public double made() {
			return this.made;
		}
	}

	/** A machine. If it touches several nodes it runs on whichever has the highest voltage, and never passes power from one to another. */
	public static final class Load {
		private final int[] nodes;
		private int node;
		private double wanted;
		private double strength;

		private Load(final int[] nodes) {
			this.nodes = nodes;
			this.node = nodes[0];
		}

		/** @param wanted in kW, at full voltage */
		public void set(final double wanted) {
			this.wanted = wanted;
		}

		/** How well it works, from 0 to 1. It also uses that much less. */
		public double strength() {
			return this.strength;
		}

		/** In kW. */
		public double used() {
			return this.wanted * this.strength;
		}
	}

	private final List<Wire> wires = new ArrayList<>();
	private final List<Battery> batteries = new ArrayList<>();
	private final List<Generator> generators = new ArrayList<>();
	private final List<Load> loads = new ArrayList<>();
	private int nodes;
	private double[] volts = new double[0];

	/** Every wire at each node, and which nodes hang together. Only made once, by the first {@link #solve}. */
	private Wire[][] around = new Wire[0][];
	private int[] island = new int[0];
	private int islands;

	public int node() {
		return this.nodes++;
	}

	public Wire wire(final int from, final int to, final double ohms) {
		final Wire wire = new Wire(from, to, ohms);
		this.wires.add(wire);
		return wire;
	}

	public Battery battery(final int node, final int cells) {
		final Battery battery = new Battery(node, cells);
		this.batteries.add(battery);
		return battery;
	}

	public Generator generator(final int node) {
		final Generator generator = new Generator(node);
		this.generators.add(generator);
		return generator;
	}

	public Load load(final int... at) {
		final Load load = new Load(at);
		this.loads.add(load);
		return load;
	}

	public double volts(final int node) {
		return this.volts[node];
	}

	/** Everything that goes through a node, in amps. */
	public double ampsThrough(final int node) {
		double in = 0.0;
		double out = 0.0;
		for (final Wire wire : this.around[node]) {
			final double leaving = wire.from == node ? wire.amps : -wire.amps;
			in += Math.max(0.0, -leaving);
			out += Math.max(0.0, leaving);
		}
		return Math.max(in, out);
	}

	/** How well a machine works at some voltage, from 0 to 1. */
	static double strength(final double volts) {
		return Math.clamp((volts / VOLTS - STOPS_AT) / (FULL_ABOVE - STOPS_AT), 0.0, 1.0);
	}

	/** Works everything out again, starting from the last answer, so it's quick when little has changed. */
	public void solve() {
		if (this.volts.length != this.nodes) {
			this.prepare();
		}
		for (int move = 0; move < MOST_MOVES; move++) {
			this.balance();
			if (!this.moveLoads()) {
				break;
			}
		}
		for (final Wire wire : this.wires) {
			wire.amps = (this.volts[wire.from] - this.volts[wire.to]) * wire.siemens;
		}
		for (final Battery battery : this.batteries) {
			final double at = this.volts[battery.node];
			battery.given = battery.joined ? (VOLTS - at) * battery.siemens * at / WATTS : 0.0;
		}
		for (final Generator generator : this.generators) {
			final double at = this.volts[generator.node];
			generator.made = generator.most <= 0.0 ? 0.0 : Math.clamp((GENERATOR_VOLTS - at) / GENERATOR_OHMS * at / WATTS, 0.0, generator.most);
		}
		for (final Load load : this.loads) {
			load.strength = strength(this.volts[load.node]);
		}
	}

	private void prepare() {
		this.volts = new double[this.nodes];
		Arrays.fill(this.volts, VOLTS);
		final List<List<Wire>> found = new ArrayList<>();
		for (int i = 0; i < this.nodes; i++) {
			found.add(new ArrayList<>());
		}
		for (final Wire wire : this.wires) {
			found.get(wire.from).add(wire);
			found.get(wire.to).add(wire);
		}
		this.around = found.stream().map(list -> list.toArray(Wire[]::new)).toArray(Wire[][]::new);
		this.island = new int[this.nodes];
		Arrays.fill(this.island, -1);
		this.islands = 0;
		final Deque<Integer> queue = new ArrayDeque<>();
		for (int start = 0; start < this.nodes; start++) {
			if (this.island[start] >= 0) {
				continue;
			}
			this.island[start] = this.islands;
			queue.add(start);
			while (!queue.isEmpty()) {
				final int node = queue.remove();
				for (final Wire wire : this.around[node]) {
					final int next = wire.from == node ? wire.to : wire.from;
					if (this.island[next] < 0) {
						this.island[next] = this.islands;
						queue.add(next);
					}
				}
			}
			this.islands++;
		}
	}

	/** @return whether any machine is better off somewhere else than where it was */
	private boolean moveLoads() {
		boolean moved = false;
		for (final Load load : this.loads) {
			for (final int node : load.nodes) {
				if (this.volts[node] > this.volts[load.node] + WORTH_MOVING) {
					load.node = node;
					moved = true;
				}
			}
		}
		return moved;
	}

	/**
	 * What a machine draws depends on its voltage, and the voltage on what everything draws. So this guesses, draws a straight line through
	 * the guess, solves that exactly, and guesses again from there.
	 */
	private void balance() {
		for (final Battery battery : this.batteries) {
			battery.joined = battery.canGive || battery.canTake;
		}
		for (final Generator generator : this.generators) {
			generator.flatOut = false;
		}
		final double[] pull = new double[this.nodes];
		final double[] push = new double[this.nodes];
		for (int round = 0; round < MOST_ROUNDS; round++) {
			Arrays.fill(pull, 0.0);
			Arrays.fill(push, 0.0);
			final boolean[] live = this.addSources(pull, push);
			for (final Load load : this.loads) {
				this.addLoad(load, pull, push);
			}
			// Without a source the sums have no answer, but it's an easy one.
			for (int i = 0; i < this.nodes; i++) {
				if (!live[this.island[i]]) {
					this.volts[i] = 0.0;
				}
			}
			final double[] next = this.solveStraight(pull, push, live);
			final double most = round < PATIENT_ROUNDS ? LONGEST_STEP : LONGEST_STEP * PATIENT_ROUNDS / (round * 2.0);
			double step = 0.0;
			for (int i = 0; i < this.nodes; i++) {
				final double change = next[i] - this.volts[i];
				step = Math.max(step, Math.abs(change));
				this.volts[i] = Math.max(0.0, this.volts[i] + Math.clamp(change, -most, most));
			}
			if (!this.switchSources() && step < CLOSE_ENOUGH) {
				return;
			}
		}
	}

	private boolean[] addSources(final double[] pull, final double[] push) {
		final boolean[] live = new boolean[this.islands];
		for (final Battery battery : this.batteries) {
			if (battery.joined) {
				live[this.island[battery.node]] = true;
				pull[battery.node] += battery.siemens;
				push[battery.node] += battery.siemens * VOLTS;
			}
		}
		for (final Generator generator : this.generators) {
			if (generator.most <= 0.0) {
				continue;
			}
			live[this.island[generator.node]] = true;
			if (generator.flatOut) {
				// It gives the same power at any voltage, so fewer amps the higher that is.
				final double at = Math.max(1.0, this.volts[generator.node]);
				final double amps = generator.most * WATTS / at;
				pull[generator.node] += amps / at;
				push[generator.node] += 2.0 * amps;
			} else {
				pull[generator.node] += 1.0 / GENERATOR_OHMS;
				push[generator.node] += GENERATOR_VOLTS / GENERATOR_OHMS;
			}
		}
		return live;
	}

	private void addLoad(final Load load, final double[] pull, final double[] push) {
		final double at = this.volts[load.node];
		final double strength = strength(at);
		if (load.wanted <= 0.0 || strength <= 0.0) {
			return;
		}
		final double amps = load.wanted * WATTS * strength / at;
		// How much more it draws for each volt more. At full strength it's the other way round, but only slightly, and leaving that out is safer.
		final double steepness = strength < 1.0 ? load.wanted * WATTS * STOPS_AT * VOLTS / ((FULL_ABOVE - STOPS_AT) * VOLTS * at * at) : 0.0;
		pull[load.node] += steepness;
		push[load.node] += steepness * at - amps;
	}

	/** Cuts off batteries that are asked for something they can't do, and tells generators whether they have to hold back. @return whether any changed */
	private boolean switchSources() {
		boolean changed = false;
		for (final Battery battery : this.batteries) {
			final double at = this.volts[battery.node];
			// One that's neither giving nor taking stays as it is if it has power, or empty batteries would look charged.
			final boolean joined = at > VOLTS + CLOSE_ENOUGH ? battery.canTake : battery.canGive;
			changed |= joined != battery.joined;
			battery.joined = joined;
		}
		for (final Generator generator : this.generators) {
			final double at = this.volts[generator.node];
			final boolean flatOut = (GENERATOR_VOLTS - at) / GENERATOR_OHMS * at > generator.most * WATTS;
			changed |= generator.most > 0.0 && flatOut != generator.flatOut;
			generator.flatOut = flatOut;
		}
		return changed;
	}

	/** Conjugate gradients: finds the voltages at which as much flows into every node as out of it. */
	private double[] solveStraight(final double[] pull, final double[] push, final boolean[] live) {
		final int size = this.nodes;
		final double[] answer = this.volts.clone();
		final double[] scale = new double[size];
		for (int i = 0; i < size; i++) {
			scale[i] = pull[i];
			for (final Wire wire : this.around[i]) {
				scale[i] += wire.siemens;
			}
		}
		final double[] left = new double[size];
		final double[] scaled = new double[size];
		final double[] way = new double[size];
		final double[] flow = new double[size];
		this.flows(answer, pull, flow);
		double error = 0.0;
		double goal = 0.0;
		for (int i = 0; i < size; i++) {
			if (live[this.island[i]]) {
				left[i] = push[i] - flow[i];
				scaled[i] = left[i] / scale[i];
				way[i] = scaled[i];
				error += left[i] * scaled[i];
				goal += push[i] * push[i] / scale[i];
			}
		}
		goal *= EXACT * EXACT;
		for (int turn = 0; turn < size * 4 + 50 && error > goal; turn++) {
			this.flows(way, pull, flow);
			double along = 0.0;
			for (int i = 0; i < size; i++) {
				along += way[i] * flow[i];
			}
			if (along <= 0.0) {
				break;
			}
			final double distance = error / along;
			double next = 0.0;
			for (int i = 0; i < size; i++) {
				if (live[this.island[i]]) {
					answer[i] += distance * way[i];
					left[i] -= distance * flow[i];
					scaled[i] = left[i] / scale[i];
					next += left[i] * scaled[i];
				}
			}
			for (int i = 0; i < size; i++) {
				way[i] = scaled[i] + way[i] * next / error;
			}
			error = next;
		}
		return answer;
	}

	/** What leaves each node at these voltages. */
	private void flows(final double[] at, final double[] pull, final double[] flow) {
		for (int i = 0; i < flow.length; i++) {
			flow[i] = pull[i] * at[i];
		}
		for (final Wire wire : this.wires) {
			final double amps = (at[wire.from] - at[wire.to]) * wire.siemens;
			flow[wire.from] += amps;
			flow[wire.to] -= amps;
		}
	}
}
