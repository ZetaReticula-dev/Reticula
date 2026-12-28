package usa.reticula.blocks.custom;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.gamerules.ReticulaGameRules;

/**
 * Signal propagation for copper wire, modeled on More Red's red alloy wire rather than vanilla dust: every wire in a
 * connected network carries the same strength (the strongest input anywhere on it, no loss per block), and a network
 * bigger than the {@code reticula:copper_wire_network_cap} game rule carries nothing at all.
 *
 * <p>There is no persistent network cache - each update walks the network from the changed wire. That keeps the logic
 * stateless across chunk loads and world reloads, and the walk is bounded by the cap. What keeps big networks cheap is
 * what an update writes: strength lives in {@link CopperWireBlockEntity}, so a strength change touches no block
 * states, and wires only change state (POWERED) on an off/on flip, with flags that skip neighbor and shape updates.
 * Blocks outside the wire are only notified through faces the wire is connected on.
 *
 * <p>Inputs are read the way vanilla dust reads them ({@code RedstoneWireBlock.getBlockSignal} with
 * {@code shouldSignal = false}): a wire can't be powered through a block that is only powered by copper wire or by dust,
 * otherwise a wire and a block it powers would hold each other on forever. Adjacent dust is read directly at its
 * strength minus one, like More Red, so a dust loop back into the wire decays instead of latching.
 */
public final class CopperWireNetwork {
	private static final Direction[] DIRECTIONS = Direction.values();
	private static final int MAX_SIGNAL = 15;

	private CopperWireNetwork() {
	}

	/**
	 * Recomputes the network containing {@code start} and notifies whatever its changed wires output into.
	 *
	 * @return every wire position the walk visited, so callers updating several neighbors can skip ones already covered
	 */
	public static LongSet update(final ServerLevel level, final BlockPos start) {
		final LongSet visited = new LongOpenHashSet();
		if (!(level.getBlockState(start).getBlock() instanceof CopperWireBlock)) {
			return visited;
		}

		final int cap = level.getGameRules().get(ReticulaGameRules.COPPER_WIRE_NETWORK_CAP);
		final ArrayDeque<BlockPos> queue = new ArrayDeque<>();
		final List<BlockPos> nodes = new ArrayList<>();
		queue.add(start.immutable());
		visited.add(start.asLong());
		boolean overflow = false;
		int strength = 0;

		while (!queue.isEmpty()) {
			final BlockPos pos = queue.poll();
			final BlockState state = level.getBlockState(pos);
			if (!(state.getBlock() instanceof CopperWireBlock)) {
				continue;
			}
			nodes.add(pos);
			if (nodes.size() > cap) {
				overflow = true;
			}

			for (final Direction direction : DIRECTIONS) {
				if (!state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction))) {
					continue;
				}
				final BlockPos neighborPos = pos.relative(direction);
				if (!level.isLoaded(neighborPos)) {
					continue;
				}
				final BlockState neighbor = level.getBlockState(neighborPos);
				if (neighbor.getBlock() instanceof CopperWireBlock) {
					// Once over the cap only keep walking into wires that still hold power: an over-cap network is
					// always fully unpowered, so any powered wire reached here belongs to a formerly valid one that
					// was just merged in and has to be switched off too.
					if (overflow && power(level, neighborPos) == 0) {
						continue;
					}
					if (visited.add(neighborPos.asLong())) {
						queue.add(neighborPos);
					}
				} else if (!overflow && strength < MAX_SIGNAL) {
					strength = Math.max(strength, inputFrom(level, neighborPos, neighbor, direction));
				}
			}
		}

		if (overflow) {
			strength = 0;
		}
		final List<BlockPos> changed = new ArrayList<>();
		for (final BlockPos node : nodes) {
			if (setPower(level, node, strength)) {
				changed.add(node);
			}
		}
		for (final BlockPos node : changed) {
			notifyOutputs(level, node);
		}
		return visited;
	}

	/** Pings the non-wire block on {@code face} of the wire at {@code pos}, plus that block's neighbors if it conducts. */
	public static void notifyFace(final ServerLevel level, final BlockPos pos, final Direction face, final Block wire) {
		final BlockPos target = pos.relative(face);
		if (!level.isLoaded(target)) {
			return;
		}
		level.neighborChanged(target, wire, null);
		if (level.getBlockState(target).isRedstoneConductor(level, target)) {
			level.updateNeighborsAtExceptFromFacing(target, wire, face.getOpposite(), null);
		}
	}

	private static void notifyOutputs(final ServerLevel level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		for (final Direction face : DIRECTIONS) {
			if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(face))
					&& !(level.getBlockState(pos.relative(face)).getBlock() instanceof CopperWireBlock)) {
				notifyFace(level, pos, face, state.getBlock());
			}
		}
	}

	private static int inputFrom(final ServerLevel level, final BlockPos pos, final BlockState state, final Direction direction) {
		if (state.is(Blocks.REDSTONE_WIRE)) {
			return Math.max(0, state.getSignal(level, pos, direction) - 1);
		}
		int signal = state.getSignal(level, pos, direction);
		if (signal < MAX_SIGNAL && state.isRedstoneConductor(level, pos)) {
			for (final Direction side : DIRECTIONS) {
				final BlockPos sidePos = pos.relative(side);
				final BlockState sideState = level.getBlockState(sidePos);
				if (sideState.getBlock() instanceof CopperWireBlock || sideState.is(Blocks.REDSTONE_WIRE)) {
					continue;
				}
				signal = Math.max(signal, sideState.getDirectSignal(level, sidePos, side));
			}
		}
		return signal;
	}

	private static int power(final ServerLevel level, final BlockPos pos) {
		return level.getBlockEntity(pos) instanceof CopperWireBlockEntity wire ? wire.getPower() : 0;
	}

	private static boolean setPower(final ServerLevel level, final BlockPos pos, final int strength) {
		if (!(level.getBlockEntity(pos) instanceof CopperWireBlockEntity wire) || wire.getPower() == strength) {
			return false;
		}
		wire.setPower(strength);
		final BlockState state = level.getBlockState(pos);
		final boolean powered = strength > 0;
		if (state.getValue(CopperWireBlock.POWERED) != powered) {
			level.setBlock(pos, state.setValue(CopperWireBlock.POWERED, powered),
					Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
		}
		return true;
	}
}
