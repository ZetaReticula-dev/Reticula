package usa.reticula.blocks.custom.belt;

/** From turns of a shaft to blocks of belt. Has no Minecraft in it. */
public final class BeltSpeed {
	/** A water wheel, geared up once. */
	public static final double NORMAL_TURNS = 42.0;
	/** In blocks a second. At four things to a block that's 5 a second. */
	private static final double NORMAL = 1.25;
	/** Twice as fast. A shaft that turns even faster slips. */
	private static final double MOST_TURNS = 2.0 * NORMAL_TURNS;
	/** Anything slower counts as standing still. */
	private static final double LEAST_TURNS = 0.5;
	private static final double TICKS_PER_SECOND = 20.0;

	/** How many ways the belt is drawn, from standing still to its fastest. */
	public static final int LOOKS = 5;
	/** In turns a minute, halfway between what the pictures of a moving belt are right for: 14, 21, 42 and 84. */
	private static final double[] NEXT_LOOK = {LEAST_TURNS, 17.5, 31.5, 63.0};

	private BeltSpeed() {
	}

	/** In blocks a tick. */
	public static double of(final double turnsPerMinute) {
		return turnsPerMinute < LEAST_TURNS ? 0.0 : Math.min(turnsPerMinute, MOST_TURNS) / NORMAL_TURNS * NORMAL / TICKS_PER_SECOND;
	}

	/** From 0 to {@link #LOOKS} - 1. */
	public static int look(final double turnsPerMinute) {
		int look = 0;
		while (look < NEXT_LOOK.length && turnsPerMinute >= NEXT_LOOK[look]) {
			look++;
		}
		return look;
	}
}
