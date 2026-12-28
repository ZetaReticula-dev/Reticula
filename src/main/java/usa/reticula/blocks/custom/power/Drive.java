package usa.reticula.blocks.custom.power;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Shafts and gears that all turn together. What drives them and what holds them back decide how fast. Speeds are in turns a minute, power is in kW
 * and energy in kJ. Which way round something turns makes no difference here.
 */
public final class Drive {
	/** What dynamos want and motors give. Gears change speeds three times over, so everything else is slower than this by 3, 9 or 27. */
	public static final double FULL_SPEED = 128.0;
	/** Dynamos and motors each lose the rest, so that a pair of them can't make power out of nothing. */
	public static final double EFFICIENCY = 0.85;
	/** Below this a dynamo has too little voltage to push anything into a battery. */
	public static final double DYNAMO_STARTS = 120.0;
	/** And from here on it makes all it can. */
	public static final double DYNAMO_FULL = 160.0;
	/** A motor that stands still still has to pull. */
	private static final double LEAST_PULL = 0.1;
	private static final int ROUNDS = 50;

	/** Something that pushes, like a water wheel. It's best at its own speed, pushes twice as hard when it's held still, and not at all at twice its speed. */
	public static final class Source {
		private final double most;
		private final double speeds;
		private double level;
		private double made;

		private Source(final double most, final double speeds) {
			this.most = most;
			this.speeds = speeds;
		}

		/** @param level how much of its power there is right now, from 0 to 1 or a little more */
		public void set(final double level) {
			this.level = level;
		}

		/** A motor as something that pushes, because that's how it behaves: strongest in the middle, and nothing at twice full speed. Only for {@link #best}. */
		public static Source motor(final double ratio, final double most) {
			return new Source(most, ratio);
		}

		/** In kW, in the last step. */
		public double made() {
			return this.made;
		}

		/** Power divided by speed. */
		private double push(final double speed) {
			return this.level * this.most * this.speeds * Math.max(0.0, 2.0 - speed * this.speeds);
		}
	}

	/** @param kilowatts the most that everything can do together. @param speed at which it does, where 1 is {@link #FULL_SPEED} */
	public record Best(double kilowatts, double speed) {
	}

	private final List<Source> sources = new ArrayList<>();
	/** Energy at {@link #FULL_SPEED}. */
	private double inertia;
	private double airDrag;
	private double rubbing;
	/** Of the part that everything else is measured against, where 1 is {@link #FULL_SPEED}. */
	private double speed;

	/**
	 * @param ratio how many times faster this part turns than the first one
	 * @param inertia what's stored in it at full speed, in kJ
	 * @param drag what it loses at full speed, in kW
	 */
	public void part(final double ratio, final double inertia, final double drag) {
		this.inertia += inertia * ratio * ratio;
		// Half of it grows with speed. The other half is always there, or nothing would ever come to a stop.
		this.airDrag += drag / 2.0 * ratio * ratio;
		this.rubbing += drag / 2.0 * ratio;
	}

	/** @param most in kW, at {@code best} turns a minute */
	public Source source(final double ratio, final double most, final double best) {
		final Source source = new Source(most, ratio * FULL_SPEED / best);
		this.sources.add(source);
		return source;
	}

	public double energy() {
		return this.inertia * this.speed * this.speed;
	}

	public void setEnergy(final double energy) {
		this.speed = this.inertia <= 0.0 ? 0.0 : Math.sqrt(Math.max(0.0, energy) / this.inertia);
	}

	/** Of the first part. */
	public double turnsPerMinute() {
		return this.speed * FULL_SPEED;
	}

	/** What everything that pushes right now can do at most. @param motors that push as well */
	public Best best(final Collection<Source> motors) {
		final List<Source> pushing = new ArrayList<>(this.sources);
		pushing.addAll(motors);
		pushing.removeIf(source -> source.level * source.most <= 0.0);
		Best best = new Best(0.0, 0.0);
		for (final Source last : pushing) {
			// Up to the speed where this one gives out, together with all that go on for longer. Their power is a parabola, and this is its top.
			double up = 0.0;
			double down = 0.0;
			for (final Source source : pushing) {
				if (source.speeds <= last.speeds) {
					up += source.level * source.most * source.speeds;
					down += source.level * source.most * source.speeds * source.speeds;
				}
			}
			final double speed = Math.min(up / down, 2.0 / last.speeds);
			final double power = speed * pushing.stream().mapToDouble(source -> source.push(speed)).sum();
			if (power > best.kilowatts) {
				best = new Best(power, speed);
			}
		}
		return best;
	}

	/** @param given and {@code taken} by motors and dynamos since the last step, in kJ */
	public void step(final double seconds, final double given, final double taken) {
		this.setEnergy(this.energy() + given - taken);
		final double before = this.speed;
		// Looks for the speed at which the push at that speed explains getting there. Faster always means less push, so there's only one,
		// and long steps can't make it swing.
		double low = 0.0;
		double high = before + 1.0;
		while (this.gap(before, high, seconds) < 0.0) {
			high *= 2.0;
		}
		for (int i = 0; i < ROUNDS; i++) {
			final double middle = (low + high) / 2.0;
			if (this.gap(before, middle, seconds) < 0.0) {
				low = middle;
			} else {
				high = middle;
			}
		}
		this.speed = low == 0.0 ? 0.0 : high;
		for (final Source source : this.sources) {
			source.made = source.push(this.speed) * (before + this.speed) / 2.0;
		}
	}

	private double gap(final double before, final double after, final double seconds) {
		double push = -this.airDrag * after - this.rubbing;
		for (final Source source : this.sources) {
			push += source.push(after);
		}
		return 2.0 * this.inertia * (after - before) - seconds * push;
	}

	/** How much of its power a dynamo can make at this speed, from 0 to 1. */
	public static double dynamo(final double turnsPerMinute) {
		return Math.clamp((turnsPerMinute - DYNAMO_STARTS) / (DYNAMO_FULL - DYNAMO_STARTS), 0.0, 1.0);
	}

	/** How much of its power a motor asks for at this speed, from 0 to 1. */
	public static double motor(final double turnsPerMinute) {
		final double speed = Math.max(LEAST_PULL, turnsPerMinute / FULL_SPEED);
		return Math.max(0.0, speed * (2.0 - speed));
	}
}
