package usa.reticula.blocks.custom.pipes;

import usa.reticula.blocks.ReticulaBlocks;

import usa.reticula.blocks.custom.motion.LargeBlock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * What one engine or still is piped to. Fluid runs level or down by itself, as long as the pipes never climb above the tank it's in.
 *
 * @param level tanks it's fed from without any help
 * @param below tanks that need a pump
 * @param pumps every pump on the line, with power or without
 */
public record FluidLine(List<BlockPos> level, List<BlockPos> below, List<BlockPos> pumps) {
	private static final int MOST_BLOCKS = 16384;

	/** @param highest how high fluid has to climb to get from here to the start */
	private record Step(BlockPos pos, int highest) {
	}

	/** @param aboard which blocks may be looked at */
	public static FluidLine of(final BlockGetter level, final BlockPos start, final Predicate<BlockPos> aboard) {
		final FluidLine line = new FluidLine(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
		final Map<BlockPos, Integer> seen = new HashMap<>();
		// Always the lowest way first, so the first time it gets to a tank is also the easiest way there.
		final PriorityQueue<Step> queue = new PriorityQueue<>(Comparator.comparingInt(Step::highest));
		// A pipe can join a large jet on any side, but the fuel has to get to its middle.
		for (final BlockPos pos : level.getBlockState(start).getBlock() instanceof LargeBlock engine
				? engine.blocks(start, level.getBlockState(start).getValue(LargeBlock.FACING)) : List.of(start)) {
			seen.put(pos.immutable(), start.getY());
			queue.add(new Step(pos.immutable(), start.getY()));
		}
		while (!queue.isEmpty() && seen.size() < MOST_BLOCKS) {
			final Step step = queue.remove();
			final BlockPos pos = step.pos;
			final BlockState state = level.getBlockState(pos);
			if (state.hasBlockEntity() && level.getBlockEntity(pos) instanceof PipedTank) {
				(step.highest <= pos.getY() ? line.level : line.below).add(pos);
			} else if (state.is(ReticulaBlocks.PUMP)) {
				line.pumps.add(pos);
			}
			for (final Direction side : Direction.values()) {
				final BlockPos next = pos.relative(side);
				if (seen.containsKey(next) || !aboard.test(next)) {
					continue;
				}
				final BlockState there = level.getBlockState(next);
				if (FluidPart.joined(state, side, there) && ((FluidPart) there.getBlock()).passesFluid(there)) {
					final int highest = Math.max(step.highest, next.getY());
					seen.put(next, highest);
					queue.add(new Step(next, highest));
				}
			}
		}
		return line;
	}

	/** The same line, written the same way wherever on it you started. */
	public FluidLine sorted() {
		return new FluidLine(this.level.stream().sorted().toList(), this.below.stream().sorted().toList(), this.pumps.stream().sorted().toList());
	}

	public boolean hasTanks() {
		return !this.level.isEmpty() || !this.below.isEmpty();
	}

	private List<BlockPos> tanks(final boolean pumped) {
		if (!pumped || this.below.isEmpty()) {
			return this.level;
		}
		final List<BlockPos> all = new ArrayList<>(this.level);
		all.addAll(this.below);
		return all;
	}

	/** Every tank it can get at, each only once, however many of its blocks the pipes touch. */
	public List<PipedTank> piped(final BlockGetter level, final boolean pumped) {
		final Set<PipedTank> tanks = new LinkedHashSet<>();
		for (final BlockPos pos : this.tanks(pumped)) {
			if (level.getBlockEntity(pos) instanceof PipedTank tank) {
				tanks.add(tank.piped());
			}
		}
		return new ArrayList<>(tanks);
	}

	/** Drains the tanks evenly, which also keeps a ship balanced. @return how much there was, up to {@code amount} droplets */
	public long take(final BlockGetter level, final Fluid fluid, final long amount, final boolean pumped) {
		final List<PipedTank> filled = this.piped(level, pumped);
		filled.removeIf(tank -> tank.amount() <= 0L || tank.fluid().getFluid() != fluid);
		// Emptiest first: what it's too empty to give is shared by those after it.
		filled.sort(Comparator.comparingLong(PipedTank::amount));
		long left = amount;
		for (int i = 0; i < filled.size(); i++) {
			left -= filled.get(i).take(left / (filled.size() - i));
		}
		return amount - left;
	}

	/** Pours something into the tanks, fullest first, so that it doesn't end up as a splash in each. @return how much fitted in, in droplets */
	public long fill(final BlockGetter level, final FluidVariant fluid, final long amount) {
		final List<PipedTank> tanks = this.piped(level, true);
		tanks.sort(Comparator.comparingLong(PipedTank::amount).reversed());
		long left = amount;
		for (final PipedTank tank : tanks) {
			left -= tank.add(fluid, left);
		}
		return amount - left;
	}
}
