package usa.reticula.blocks.custom.xp_tank;

import net.minecraft.server.level.ServerPlayer;

/**
 * Converts between levels and experience points. Everything is stored in points, because levels aren't worth the same: the
 * first costs 7 points and the thirtieth 107, so moving plain level counts around would create experience from nothing.
 */
public final class ExperienceMath {
	// Past this the square below overflows a long.
	private static final int MAX_LEVEL = 1_000_000_000;

	/** Points it takes to go from nothing to {@code level}: the running sum of {@code Player.getXpNeededForNextLevel}. */
	public static long pointsForLevel(final int level) {
		final long l = Math.min(level, MAX_LEVEL);
		if (l <= 15) {
			return l * l + 6 * l;
		}
		return l <= 30 ? (5 * l * l - 81 * l + 720) / 2 : (9 * l * l - 325 * l + 4440) / 2;
	}

	/** The level someone starting from nothing reaches with {@code points}. */
	public static int levelForPoints(final long points) {
		int low = 0;
		int high = MAX_LEVEL;
		while (low < high) {
			final int middle = low + (high - low + 1) / 2;
			if (pointsForLevel(middle) <= points) {
				low = middle;
			} else {
				high = middle - 1;
			}
		}
		return low;
	}

	// Not Player.totalExperience: enchanting and anvils take levels without lowering it.
	public static long pointsOf(final ServerPlayer player) {
		return pointsForLevel(player.experienceLevel) + Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
	}

	/**
	 * Adds or takes points exactly. {@code Player.giveExperiencePoints} rounds its float progress bar at every level it crosses,
	 * which would lose or invent a few points each time experience goes in and out of a tank.
	 */
	public static void addPoints(final ServerPlayer player, final long points) {
		final long total = Math.max(0L, pointsOf(player) + points);
		final int level = levelForPoints(total);
		player.increaseScore((int) points);
		player.totalExperience = (int) Math.clamp(player.totalExperience + points, 0L, Integer.MAX_VALUE);
		player.giveExperienceLevels(level - player.experienceLevel);
		player.setExperiencePoints((int) (total - pointsForLevel(level)));
	}

	private ExperienceMath() {
	}
}
