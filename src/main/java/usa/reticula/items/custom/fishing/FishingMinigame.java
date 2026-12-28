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

	private static final float START_PROGRESS = 0.35F;
	/** Above a resting net, so doing nothing never lands a catch by itself. */
	private static final float START_HEIGHT = 42.0F;
	private static final int GRACE_TICKS = 25;
	private static final float RISE = 0.6F;
	private static final float FALL = 0.5F;
	private static final float DRAG = 0.94F;
	private static final float BOUNCE = 0.35F;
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
	private float catchTarget;
	private int untilMove;
	private float oldNetPos;
	private float oldCatchPos;
	private float oldProgress = START_PROGRESS;

	public FishingMinigame(final Setup setup) {
		this.setup = setup;
		this.random = new Random(setup.seed());
		final float difficulty = setup.difficulty();
		this.netSize = Math.clamp(44.0F - 16.0F * difficulty + 3.0F * setup.luck(), 24.0F, 64.0F);
		this.gain = gain(setup.kind(), difficulty);
		this.loss = 0.007F + 0.005F * difficulty;
		this.catchPos = START_HEIGHT;
		this.catchTarget = this.catchPos;
		this.oldCatchPos = this.catchPos;
		this.untilMove = GRACE_TICKS / 2;
	}

	private static float gain(final Kind kind, final float difficulty) {
		return switch (kind) {
			case TRASH -> 0.014F;
			case FISH -> 0.015F - 0.006F * difficulty;
			case TREASURE -> 0.009F;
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
		this.netVelocity = (this.netVelocity + (reeling ? RISE : -FALL)) * DRAG;
		this.netPos += this.netVelocity;
		final float top = TRACK_HEIGHT - this.netSize;
		if (this.netPos < 0.0F) {
			this.netPos = 0.0F;
			this.netVelocity = this.netVelocity < -1.5F ? -this.netVelocity * BOUNCE : 0.0F;
		} else if (this.netPos > top) {
			this.netPos = top;
			this.netVelocity = 0.0F;
		}
	}

	private void moveCatch() {
		final float difficulty = this.setup.difficulty();
		final float top = TRACK_HEIGHT - CATCH_SIZE;
		final boolean move = --this.untilMove <= 0;
		final float speed;
		switch (this.setup.motion()) {
			case DART -> {
				speed = 1.5F + 3.0F * difficulty;
				if (move) {
					final float reach = 25.0F + 45.0F * difficulty;
					this.catchTarget = this.catchPos + (this.random.nextFloat() * 2.0F - 1.0F) * reach;
					this.untilMove = 14 + this.random.nextInt(26);
				}
			}
			case GLIDE -> {
				speed = 0.9F + 1.0F * difficulty;
				if (move || Math.abs(this.catchTarget - this.catchPos) < 1.0F) {
					final float along = this.random.nextFloat() * top * 0.4F;
					this.catchTarget = this.catchPos > top / 2.0F ? along : top - along;
					this.untilMove = 40 + this.random.nextInt(40);
				}
			}
			case SINK -> {
				if (move) {
					this.catchTarget = this.catchPos + 22.0F + this.random.nextFloat() * (18.0F + 22.0F * difficulty);
					this.untilMove = 35 + this.random.nextInt(35);
				} else if (this.catchTarget <= this.catchPos + 1.0F) {
					this.catchTarget = 0.0F;
				}
				speed = this.catchTarget > this.catchPos ? 1.8F + 1.4F * difficulty : 0.6F + 0.7F * difficulty;
			}
			default -> {
				speed = 1.0F;
				if (move) {
					this.catchTarget = top * (0.1F + 0.8F * this.random.nextFloat());
					this.untilMove = 25 + this.random.nextInt(30);
				}
			}
		}
		this.catchTarget = Math.clamp(this.catchTarget, 0.0F, top);
		this.catchPos += Math.clamp((this.catchTarget - this.catchPos) * 0.3F, -speed, speed);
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
