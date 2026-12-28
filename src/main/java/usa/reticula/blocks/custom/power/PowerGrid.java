package usa.reticula.blocks.custom.power;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.custom.power.BatteryBlockEntity;
import usa.reticula.blocks.custom.motion.LargeBlock;
import usa.reticula.blocks.custom.power.PowerPart;

/**
 * Cables and batteries that touch each other, and everything they feed. A ship can have several that don't touch. Only says what's
 * joined to what: {@link PowerNets} has what flows.
 *
 * @param batteries every battery on it
 * @param generators everything on it that makes power
 * @param users what draws power from it. Something touching two grids is on both
 */
public record PowerGrid(List<BlockPos> batteries, List<BlockPos> generators, Set<BlockPos> users) {
	/** Finds every grid on a ship, looking at no blocks outside it. */
	public static List<PowerGrid> of(final BlockGetter level, final Set<BlockPos> ship) {
		return from(level, ship, ship::contains);
	}

	/** The grid that a block is part of, or every grid it's plugged into. Not for every tick: it follows the cables each time. */
	public static List<PowerGrid> touching(final BlockGetter level, final BlockPos pos, final Predicate<BlockPos> aboard) {
		if (level.getBlockState(pos).getBlock() instanceof PowerPart part && part.passesPower(level.getBlockState(pos))) {
			return from(level, List.of(pos), aboard);
		}
		return from(level, Arrays.stream(Direction.values()).map(pos::relative).filter(aboard).toList(), aboard);
	}

	private static List<PowerGrid> from(final BlockGetter level, final Iterable<BlockPos> starts, final Predicate<BlockPos> aboard) {
		final List<PowerGrid> grids = new ArrayList<>();
		final Set<BlockPos> seen = new HashSet<>();
		for (final BlockPos start : starts) {
			if (level.getBlockState(start).getBlock() instanceof PowerPart part && part.passesPower(level.getBlockState(start)) && seen.add(start)) {
				grids.add(follow(level, aboard, start, seen));
			}
		}
		return grids;
	}

	private static PowerGrid follow(final BlockGetter level, final Predicate<BlockPos> aboard, final BlockPos start, final Set<BlockPos> seen) {
		final PowerGrid grid = new PowerGrid(new ArrayList<>(), new ArrayList<>(), new LinkedHashSet<>());
		final Deque<BlockPos> queue = new ArrayDeque<>();
		queue.add(start);
		while (!queue.isEmpty()) {
			final BlockPos pos = queue.remove();
			if (level.getBlockEntity(pos) instanceof BatteryBlockEntity) {
				grid.batteries.add(pos);
			}
			final BlockState state = level.getBlockState(pos);
			if (((PowerPart) state.getBlock()).makesPower()) {
				grid.generators.add(pos);
			}
			for (final Direction direction : Direction.values()) {
				final BlockPos next = pos.relative(direction);
				if (!aboard.test(next) || !PowerPart.joined(state, direction, level.getBlockState(next))) {
					continue;
				}
				final PowerPart part = (PowerPart) level.getBlockState(next).getBlock();
				if (part.usesPower()) {
					grid.users.add(LargeBlock.middle(next, level.getBlockState(next)));
				} else if (part.passesPower(level.getBlockState(next)) && seen.add(next)) {
					queue.add(next);
				}
			}
		}
		return grid;
	}

	public double power(final BlockGetter level) {
		double power = 0.0;
		for (final BlockPos pos : this.batteries) {
			if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
				power += battery.power();
			}
		}
		return power;
	}

	public double capacity() {
		return (double) this.batteries.size() * BatteryBlockEntity.CAPACITY;
	}
}
