package usa.reticula.blocks.custom.power;

/** How warm a cable gets from carrying too much. */
public final class WireHeat {
	/** It smokes from here on, so there's time to do something about it. */
	public static final double SMOKES = 2.0;
	/** Reached after about 3 seconds at twice what it can carry, and after almost half a minute at a fifth too much. */
	public static final double BURNS = 10.0;
	private static final double COOLING = 1.0;

	private WireHeat() {
	}

	/** @param load what goes through it, where 1 is the most it can carry for good. @return how warm it is after that time */
	public static double after(final double heat, final double load, final double seconds) {
		final double change = load > 1.0 ? load * load - 1.0 : -COOLING;
		return Math.max(0.0, heat + change * seconds);
	}
}
