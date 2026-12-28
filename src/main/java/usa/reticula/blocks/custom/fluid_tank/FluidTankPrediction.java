package usa.reticula.blocks.custom.fluid_tank;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

/**
 * Client only: how tanks looked before the player's own placing or breaking reshaped them ahead of the server. Vanilla puts
 * the blockstates back if the server refuses (spawn protection, claims), but knows nothing of block entities, so the sizes
 * and the fluid are put back from here. The server's data for a block, when it does come, replaces its entry.
 */
final class FluidTankPrediction {
	private static final int TIMEOUT = 100;
	private static @Nullable FluidTankPrediction lastBroken;

	private final WeakReference<Level> level;
	private final Map<BlockPos, FluidTankBlockEntity.Snapshot> before = new HashMap<>();
	private long since;

	private FluidTankPrediction(final Level level) {
		this.level = new WeakReference<>(level);
	}

	static void record(final Level level, final Map<FluidTankBlockEntity, FluidTankBlockEntity.Snapshot> changed) {
		FluidTankPrediction prediction = null;
		for (final FluidTankBlockEntity tank : changed.keySet()) {
			if (tank.prediction != null) {
				prediction = tank.prediction;
				break;
			}
		}
		if (prediction == null) {
			prediction = new FluidTankPrediction(level);
		}
		prediction.since = level.getGameTime();
		for (final Map.Entry<FluidTankBlockEntity, FluidTankBlockEntity.Snapshot> entry : changed.entrySet()) {
			final FluidTankBlockEntity tank = entry.getKey();
			if (tank.isLeaving()) {
				prediction.before.putIfAbsent(tank.getBlockPos(), entry.getValue());
				lastBroken = prediction;
			} else if (tank.differsFrom(entry.getValue()) || tank.getBlockState() != entry.getValue().state()) {
				// Those that only look different count too: their blockstate coming back may be the only sign of a refusal.
				if (tank.prediction == null) {
					prediction.before.putIfAbsent(tank.getBlockPos(), entry.getValue());
					tank.prediction = prediction;
				}
				tank.predictedState = tank.getBlockState();
			}
		}
	}

	/** Whether a block the server has sent no data for is one the player just broke: then it is back because the server refused. */
	static @Nullable FluidTankPrediction refusedBreak(final Level level, final BlockPos pos) {
		return lastBroken != null && lastBroken.level.get() == level && lastBroken.before.containsKey(pos) && !lastBroken.timedOut(level) ? lastBroken : null;
	}

	/** Whether vanilla has put back the blockstate from before, or the server never confirmed the change at all. */
	boolean refused(final Level level, final BlockPos pos, final BlockState state, final @Nullable BlockState predictedState) {
		final FluidTankBlockEntity.Snapshot snapshot = this.before.get(pos);
		return snapshot != null && state == snapshot.state() && state != predictedState || this.timedOut(level);
	}

	private boolean timedOut(final Level level) {
		return level.getGameTime() - this.since > TIMEOUT;
	}

	void confirm(final BlockPos pos) {
		this.before.remove(pos);
	}

	void undo(final Level level) {
		for (final Map.Entry<BlockPos, FluidTankBlockEntity.Snapshot> entry : List.copyOf(this.before.entrySet())) {
			if (level.getBlockEntity(entry.getKey()) instanceof final FluidTankBlockEntity tank) {
				tank.restore(entry.getValue());
			}
		}
		this.before.clear();
		if (lastBroken == this) {
			lastBroken = null;
		}
	}
}
