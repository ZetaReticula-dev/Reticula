package usa.reticula.items.custom.enchanting;

/**
 * The rules of the spell book's trials, shared by the server (which judges) and the screen (which draws). Each attempt
 * gets one of the five trials at random; how well it goes is a score from 0 to 1, and the book's level is that share of the
 * enchantment's max level, rounded down: a perfect run gives the max level, 80% of Efficiency gives IV, and a one-level
 * enchantment like Mending needs a perfect run.
 * <ul>
 * <li>{@link Trial#NEEDLE}: a needle sweeps a ring; stop it inside the lit arc, {@link #ROUNDS} times, faster and narrower
 * each round. Score = hits / rounds.</li>
 * <li>{@link Trial#RUNES}: guess a hidden row of {@link #CODE_LENGTH} runes in {@link #MAX_GUESSES} tries, each rune
 * marked in its own slot.
 * Solved = 1, otherwise the best guess's right-place count / length.</li>
 * <li>{@link Trial#ECHO}: the book plays a run of runes; play it back. Each round adds a rune ({@link #ECHO_START} to
 * {@link #ECHO_START} + {@link #ROUNDS} - 1). Score = rounds repeated / rounds; one slip ends it.</li>
 * <li>{@link Trial#PAIRS}: {@link #PAIR_CARDS} face-down runes, two of each; turn two at a time to find the pairs, with
 * {@link #PAIR_MISTAKES} misses allowed. Score = pairs found / pairs.</li>
 * <li>{@link Trial#SPARKS}: a rune flares on a 3x3 grid; click it before it fades, {@link #SPARKS} times, faster each
 * time. Score = caught / sparks.</li>
 * </ul>
 * The timed trials (needle, sparks) are timed on the server, with {@link #LAG_TICKS} of slack so ordinary ping doesn't
 * turn a hit into a miss; they're slow on purpose, since a fast game would make lag matter.
 */
public final class SpellTrial {
	public enum Trial {
		NEEDLE("needle"),
		RUNES("runes"),
		ECHO("echo"),
		PAIRS("pairs"),
		SPARKS("sparks");

		private final String key;

		Trial(final String key) {
			this.key = key;
		}

		public String key() {
			return this.key;
		}

		public static Trial byId(final int id) {
			final Trial[] all = values();
			return all[Math.floorMod(id, all.length)];
		}
	}

	public static final int ROUNDS = 5;
	public static final int LAG_TICKS = 2;
	public static final int CODE_LENGTH = 5;
	public static final int GLYPHS = 6;
	public static final int MAX_GUESSES = 8;
	public static final int MARK_NONE = 0;
	public static final int MARK_PRESENT = 1;
	public static final int MARK_EXACT = 2;
	private static final int MARKS = 3;
	public static final int ECHO_START = 3;
	public static final int ECHO_MAX = ECHO_START + ROUNDS - 1;
	/** Ticks of stillness before the book plays the run, at the start and every round, so the player can settle. */
	public static final int ECHO_LEAD_TICKS = 40;
	/** Ticks each rune of the echo is shown, and the dark gap after it. */
	public static final int ECHO_SHOW_TICKS = 12;
	public static final int ECHO_GAP_TICKS = 5;
	public static final int PAIR_CARDS = 12;
	public static final int PAIRS = PAIR_CARDS / 2;
	public static final int PAIR_MISTAKES = 5;
	public static final int SPARKS = 10;
	public static final int SPARK_CELLS = 9;
	/** Ticks between one spark going out and the next flaring. */
	public static final int SPARK_GAP_TICKS = 8;

	/** Experience levels to attempt a trial, paid up front whatever the result. */
	public static int cost(final int maxLevel) {
		return Math.min(15, 3 + 2 * maxLevel);
	}

	public static int levelFor(final double score, final int maxLevel) {
		return (int) Math.floor(score * maxLevel + 1.0E-6);
	}

	// ---------------------------------------------------------------- needle

	/** Ticks for one full sweep of the ring in this round (0-based): 2 s, then a little faster each round. */
	public static int period(final int round) {
		return 40 - 4 * round;
	}

	/** Degrees of the lit arc in this round. */
	public static int zoneWidth(final int round) {
		return 60 - 7 * round;
	}

	public static double angle(final double ticks, final int round) {
		return ((ticks * 360.0 / period(round)) % 360.0 + 360.0) % 360.0;
	}

	public static boolean inZone(final double angle, final int zoneStart, final int width) {
		final double from = ((angle - zoneStart) % 360.0 + 360.0) % 360.0;
		return from <= width;
	}

	/** Whether the needle passed through the arc anywhere from {@link #LAG_TICKS} ticks before {@code elapsed} up to it. */
	public static boolean judge(final long elapsed, final int round, final int zoneStart) {
		for (double t = elapsed - LAG_TICKS - 0.5; t <= elapsed + 0.5; t += 0.25) {
			if (inZone(angle(t, round), zoneStart, zoneWidth(round))) {
				return true;
			}
		}
		return false;
	}

	// ---------------------------------------------------------------- runes

	public static int encode(final int[] guess) {
		int code = 0;
		for (int i = CODE_LENGTH - 1; i >= 0; i--) {
			code = code * GLYPHS + guess[i];
		}
		return code;
	}

	public static int[] decode(int code) {
		final int[] guess = new int[CODE_LENGTH];
		for (int i = 0; i < CODE_LENGTH; i++) {
			guess[i] = code % GLYPHS;
			code /= GLYPHS;
		}
		return guess;
	}

	public static int maxEncoded() {
		int max = 1;
		for (int i = 0; i < CODE_LENGTH; i++) {
			max *= GLYPHS;
		}
		return max - 1;
	}

	/**
	 * The guess's marks, one per slot, packed in base 3 with slot 0 lowest: {@link #MARK_EXACT} for a rune in its place,
	 * {@link #MARK_PRESENT} for a true rune misplaced, {@link #MARK_NONE} otherwise. Each hidden rune is spent on one mark
	 * only, exact ones first and then left to right, so a rune guessed twice but hidden once is marked once.
	 */
	public static int feedback(final int[] code, final int[] guess) {
		final int[] codeLeft = new int[GLYPHS];
		for (int i = 0; i < CODE_LENGTH; i++) {
			if (code[i] != guess[i]) {
				codeLeft[code[i]]++;
			}
		}
		int feedback = 0;
		int place = 1;
		for (int i = 0; i < CODE_LENGTH; i++) {
			int mark = MARK_NONE;
			if (code[i] == guess[i]) {
				mark = MARK_EXACT;
			} else if (codeLeft[guess[i]] > 0) {
				codeLeft[guess[i]]--;
				mark = MARK_PRESENT;
			}
			feedback += mark * place;
			place *= MARKS;
		}
		return feedback;
	}

	/** The mark of the rune in this slot of the guess. */
	public static int mark(final int feedback, final int slot) {
		int left = feedback;
		for (int i = 0; i < slot; i++) {
			left /= MARKS;
		}
		return left % MARKS;
	}

	public static int exact(final int feedback) {
		int exact = 0;
		for (int i = 0; i < CODE_LENGTH; i++) {
			if (mark(feedback, i) == MARK_EXACT) {
				exact++;
			}
		}
		return exact;
	}

	// ---------------------------------------------------------------- echo

	public static int echoLength(final int round) {
		return ECHO_START + round;
	}

	/** Ticks from a round's start until the book has played a run of this length, lead-in included. */
	public static int echoPlayTicks(final int length) {
		return ECHO_LEAD_TICKS + length * (ECHO_SHOW_TICKS + ECHO_GAP_TICKS);
	}

	// ---------------------------------------------------------------- sparks

	/** Ticks the {@code index}th spark (0-based) stays lit: 1.3 s down to about 0.85 s. */
	public static int sparkWindow(final int index) {
		return 26 - index;
	}

	private SpellTrial() {
	}
}
