package usa.reticula.blocks.custom.smelting;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import org.jspecify.annotations.Nullable;

/**
 * One tick of a faucet pouring into a run of {@link CastingChannelBlock}s: every channel the metal passes and how much
 * each casting block under them gets. The faucet's usual rate is split between all castings that can take the metal. A
 * new casting only joins in when the smelter still holds enough to finish it on top of the ones already filling, so
 * running short leaves one part-filled mold at most, as pouring straight from a faucet does.
 */
record ChannelPour(List<CastingChannelBlockEntity> channels, Map<CastingBlockEntity, Integer> shares) {
	/** The longest run a faucet feeds; it is walked every tick of the pour. */
	private static final int MAX_CHANNELS = 64;

	/** Null when there is nowhere for the metal to go, or another metal is still running through these channels. */
	static @Nullable ChannelPour plan(final Level level, final BlockPos start, final MoltenMetal metal, final int available, final int rate) {
		final List<CastingChannelBlockEntity> channels = new ArrayList<>();
		final List<CastingBlockEntity> castings = new ArrayList<>();
		final Queue<BlockPos> queue = new ArrayDeque<>();
		final Set<BlockPos> seen = new HashSet<>();
		queue.add(start);
		seen.add(start);
		while (!queue.isEmpty() && channels.size() < MAX_CHANNELS) {
			final BlockPos pos = queue.remove();
			if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof final CastingChannelBlockEntity channel)) {
				continue;
			}
			if (channel.flowing() != null && channel.flowing() != metal) {
				return null;
			}
			channels.add(channel);
			for (final Direction direction : Direction.values()) {
				if (direction == Direction.UP || !CastingChannelBlock.connects(channel.getBlockState(), direction)) {
					continue;
				}
				final BlockPos next = pos.relative(direction);
				if (!seen.add(next)) {
					continue;
				}
				if (direction == Direction.DOWN && level.getBlockEntity(next) instanceof final CastingBlockEntity casting) {
					castings.add(casting);
				} else {
					queue.add(next);
				}
			}
		}
		final Map<CastingBlockEntity, Integer> shares = share(castings, metal, available, rate);
		return shares.isEmpty() ? null : new ChannelPour(channels, shares);
	}

	private static Map<CastingBlockEntity, Integer> share(final List<CastingBlockEntity> castings, final MoltenMetal metal, final int available, final int rate) {
		// Castings already filling come first; the sort is stable, so the rest stay nearest first.
		castings.sort(Comparator.comparing(casting -> !casting.isBusy()));
		final Map<CastingBlockEntity, Integer> open = new LinkedHashMap<>();
		CastingBlockEntity tooBig = null;
		int budget = available;
		for (final CastingBlockEntity casting : castings) {
			final int space = casting.space(metal);
			if (space <= 0) {
				continue;
			}
			if (casting.isBusy() || space <= budget) {
				open.put(casting, space);
				budget -= space;
			} else if (tooBig == null) {
				tooBig = casting;
			}
		}
		if (open.isEmpty() && tooBig != null) {
			open.put(tooBig, tooBig.space(metal));
		}
		// Shared out in whole nuggets. There may be fewer nuggets a tick than castings, so the ones with the most left to
		// fill are served first, which takes turns between them.
		final List<Map.Entry<CastingBlockEntity, Integer>> neediest = new ArrayList<>(open.entrySet());
		neediest.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
		final Map<CastingBlockEntity, Integer> shares = new LinkedHashMap<>();
		int left = Math.min(rate, available) / MoltenMetal.NUGGET;
		int waiting = neediest.size();
		for (final Map.Entry<CastingBlockEntity, Integer> entry : neediest) {
			final int share = Math.min(entry.getValue() / MoltenMetal.NUGGET, Math.ceilDiv(left, waiting));
			if (share > 0) {
				shares.put(entry.getKey(), share * MoltenMetal.NUGGET);
			}
			left -= share;
			waiting--;
		}
		return shares;
	}

	int total() {
		return this.shares.values().stream().mapToInt(Integer::intValue).sum();
	}

	void pour(final MoltenMetal metal, final long gameTime) {
		this.channels.forEach(channel -> channel.flow(metal, gameTime));
		this.shares.forEach((casting, share) -> casting.fill(metal, share));
	}
}
