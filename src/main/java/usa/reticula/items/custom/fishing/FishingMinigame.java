package usa.reticula.items.custom.fishing;

import java.util.Random;

/**
 * The fishing minigame itself, one {@link #tick} per game tick: a net that rises while the player holds the button and falls
 * otherwise has to stay over the catch until {@link #progress()} is full. Heights are GUI pixels from the bottom of the
 * track. Plain Java on purpose, so it can be simulated outside the game to check the balance.
 */
public final class FishingMinigame {
	public static final int TRACK_HEIGHT = 120;
	public static final int CATCH_SIZE = 16;
	/** Played for longer than this, the catch gets away. */
	public static final int MAX_TICKS = 1200;

	private static final float START_PROGRESS = 0.3F;
	/** Above a resting net, so doing nothing never lands a catch by itself. */
	private static final float START_HEIGHT = 42.0F;
	private static final int GRACE_TICKS = 25;
	private static final float RISE = 0.55F;
	private static final float FALL = 0.55F;
	private static final float DRAG = 0.92F;
	/** While the catch is in the net its own weight is damped, so it is easier to hover over a catch than to reach it. */
	private static final float COVERED_GRIP = 0.7F;
	private static final float BOUNCE = 0.55F;
	private static final float NET_MARGIN = 2.0F;

	public enum Kind {
		FISH, TREASURE, TRASH
	}

	public enum Motion {
		/** Sits still, then bolts somewhere else. */
		DART,
		/** Long sweeps from one end of the track to the other. */
		GLIDE,
		/** Heavy: keeps sinking, with a lurch upward now and then. */
		SINK,
		/** Barely moves. */
		DRIFT
	}

	/** What the server tells the client about a catch: enough to play, not what the item is. */
	public record Setup(Kind kind, Motion motion, float difficulty, float luck, long seed) {
	}

	private final Setup setup;
	private final Random random;
	private final float netSize;
	private final float gain;
	private final float loss;

	private int ticks;
	private float progress = START_PROGRESS;
	private float netPos;
	private float netVelocity;
	private float catchPos;
	private float catchVelocity;
	private float catchTarget;
	private int untilMove;
	private float oldNetPos;
	private float oldCatchPos;
	private float oldProgress = START_PROGRESS;

	public FishingMinigame(final Setup setup) {
		this.setup = setup;
		this.random = new Random(setup.seed());
		final float difficulty = setup.difficulty();
		this.netSize = Math.clamp(36.0F - 10.0F * difficulty + 3.0F * setup.luck(), 22.0F, 56.0F);
		this.gain = gain(setup.kind(), difficulty);
		this.loss = 0.008F + 0.002F * difficulty;
		this.catchPos = START_HEIGHT;
		this.catchTarget = this.catchPos;
		this.oldCatchPos = this.catchPos;
		this.untilMove = GRACE_TICKS / 2;
	}

	private static float gain(final Kind kind, final float difficulty) {
		return switch (kind) {
			case TRASH -> 0.012F;
			case FISH -> 0.011F - 0.004F * difficulty;
			case TREASURE -> 0.007F;
		};
	}

	/** The fewest ticks a catch can possibly be landed in; the server refuses anything faster. */
	public static int minTicks(final Setup setup) {
		return (int) ((1.0F - START_PROGRESS) / gain(setup.kind(), setup.difficulty()));
	}

	public void tick(final boolean reeling) {
		if (this.isOver()) {
			return;
		}
		this.ticks++;
		this.oldNetPos = this.netPos;
		this.oldCatchPos = this.catchPos;
		this.oldProgress = this.progress;
		this.moveNet(reeling);
		this.moveCatch();

		if (this.isCovered()) {
			this.progress = Math.min(1.0F, this.progress + this.gain);
		} else if (this.ticks > GRACE_TICKS) {
			this.progress = Math.max(0.0F, this.progress - this.loss);
		}
		if (this.ticks >= MAX_TICKS && this.progress < 1.0F) {
			this.progress = 0.0F;
		}
	}

	private void moveNet(final boolean reeling) {
		final float grip = this.isCovered() ? COVERED_GRIP : 1.0F;
		this.netVelocity = (this.netVelocity + (reeling ? RISE : -FALL) * grip) * DRAG;
		this.netPos += this.netVelocity;
		final float top = TRACK_HEIGHT - this.netSize;
		if (this.netPos < 0.0F) {
			this.netPos = 0.0F;
			this.netVelocity = this.netVelocity < -1.2F ? -this.netVelocity * BOUNCE : 0.0F;
		} else if (this.netPos > top) {
			this.netPos = top;
			this.netVelocity = 0.0F;
		}
	}

	/**
	 * Picks where the catch is heading, then steers it there with limited acceleration: it speeds up, slows down and turns
	 * instead of snapping between speeds.
	 */
	private void moveCatch() {
		final float difficulty = this.setup.difficulty();
		final float top = TRACK_HEIGHT - CATCH_SIZE;
		final boolean move = --this.untilMove <= 0;
		final float speed;
		final float agility;
		switch (this.setup.motion()) {
			case DART -> {
				speed = 2.0F + 1.4F * difficulty;
				agility = 0.2F + 0.25F * difficulty;
				if (move) {
					final float reach = 30.0F + 38.0F * difficulty;
					final float along = this.random.nextFloat() * reach + 12.0F;
					// Away from the nearer end when it would run into it, so a dart is never wasted against a wall.
					final boolean up = this.catchPos < along ? true : this.catchPos > top - along ? false : this.random.nextBoolean();
					this.catchTarget = this.catchPos + (up ? along : -along);
					this.untilMove = 12 + this.random.nextInt(28 - (int) (8.0F * difficulty));
				}
			}
			case GLIDE -> {
				speed = 1.3F + 1.1F * difficulty;
				agility = 0.1F + 0.1F * difficulty;
				if (move || Math.abs(this.catchTarget - this.catchPos) < 2.0F) {
					final float along = this.random.nextFloat() * top * 0.4F;
					this.catchTarget = this.catchPos > top / 2.0F ? along : top - along;
					this.untilMove = 30 + this.random.nextInt(35);
				}
			}
			case SINK -> {
				if (move) {
					this.catchTarget = this.catchPos + 30.0F + this.random.nextFloat() * (20.0F + 30.0F * difficulty);
					this.untilMove = 30 + this.random.nextInt(30);
				} else if (this.catchTarget <= this.catchPos + 2.0F) {
					this.catchTarget = 0.0F;
				}
				final boolean lurching = this.catchTarget > this.catchPos;
				speed = lurching ? 3.0F + 2.7F * difficulty : 1.2F + 1.6F * difficulty;
				agility = lurching ? 0.25F + 0.2F * difficulty : 0.1F;
			}
			default -> {
				speed = 1.1F;
				agility = 0.08F;
				if (move) {
					this.catchTarget = top * (0.1F + 0.8F * this.random.nextFloat());
					this.untilMove = 25 + this.random.nextInt(30);
				}
			}
		}
		this.catchTarget = Math.clamp(this.catchTarget, 0.0F, top);
		final float wanted = Math.clamp((this.catchTarget - this.catchPos) * 0.2F, -speed, speed);
		this.catchVelocity += (wanted - this.catchVelocity) * agility;
		this.catchPos += this.catchVelocity;
		if (this.catchPos < 0.0F || this.catchPos > top) {
			this.catchPos = Math.clamp(this.catchPos, 0.0F, top);
			this.catchVelocity = 0.0F;
		}
	}

	public boolean isCovered() {
		final float middle = this.catchPos + CATCH_SIZE / 2.0F;
		return middle >= this.netPos - NET_MARGIN && middle <= this.netPos + this.netSize + NET_MARGIN;
	}

	public boolean isWon() {
		return this.progress >= 1.0F;
	}

	public boolean isOver() {
		return this.progress <= 0.0F || this.isWon();
	}

	public int netSize() {
		return Math.round(this.netSize);
	}

	public float netPos(final float partialTick) {
		return this.oldNetPos + (this.netPos - this.oldNetPos) * partialTick;
	}

	public float catchPos(final float partialTick) {
		return this.oldCatchPos + (this.catchPos - this.oldCatchPos) * partialTick;
	}

	public float progress(final float partialTick) {
		return this.oldProgress + (this.progress - this.oldProgress) * partialTick;
	}

	public float progress() {
		return this.progress;
	}
}
