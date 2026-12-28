package usa.reticula.blocks.custom.machine;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A large machine that stands in the world, complete.
 *
 * @param blocks where all of it is. For a clean room that's its walls and benches
 * @param bottom the height of its lowest layer
 */
public record Structure(MachineKind kind, int size, List<BlockPos> blocks, int bottom) {
	private static final String MESSAGE = "message.reticula.machine.";

	/** Either a machine, or what's keeping it from being one. */
	/** Finds a machine that has no fixed shape, or returns null if these controls aren't meant for one. */
	@FunctionalInterface
	public interface Finder {
		@Nullable Search find(Level level, BlockPos controls, Direction front);
	}

	private static final List<Finder> FINDERS = new java.util.ArrayList<>();

	public static void add(final Finder finder) {
		FINDERS.add(finder);
	}

	public record Search(@Nullable Structure structure, Component problem) {
	}

	/** The sort of machine that's the closest to what stands there. */
	private record Near(MachineKind.Layout layout, int missing, double done, BlockPos first) {
	}

	/** @param controls and the way they {@code front} */
	static Search find(final Level level, final BlockPos controls, final Direction front) {
		for (final Finder finder : FINDERS) {
			final Search found = finder.find(level, controls, front);
			if (found != null) {
				return found;
			}
		}
		Near nearest = null;
		for (final MachineKind kind : MachineKind.values()) {
			// Largest first: a machine that was made bigger must not go on as the small one.
			for (final MachineKind.Layout layout : kind.layouts().reversed()) {
				final Near near = compare(level, controls, front, layout);
				if (near.missing == 0) {
					return finished(level, new Structure(kind, layout.size(), place(layout, controls, front), controls.getY() - layout.controls().getY()));
				}
				// On a draw the smaller one, which comes later.
				if (nearest == null || near.done > nearest.done || near.done == nearest.done && near.layout.kind() == nearest.layout.kind()) {
					nearest = near;
				}
			}
		}
		final Slot wanted = nearest.layout.slots().get(nearest.first);
		final Component where = where(nearest.first.subtract(nearest.layout.controls()));
		return new Search(null, wanted == Slot.EMPTY ? Component.translatable(MESSAGE + "in_the_way", nearest.layout.kind().title(), where)
				: Component.translatable(MESSAGE + "missing", nearest.layout.kind().title(), nearest.missing, wanted.wanted().getName(), where));
	}

	/** Checks for the parts that can go in more than one place. */
	static Search finished(final Level level, final Structure structure) {
		for (final Block need : structure.kind.needs()) {
			if (structure.blocks.stream().noneMatch(pos -> level.getBlockState(pos).is(need))) {
				return new Search(null, Component.translatable(MESSAGE + "needs", structure.kind.title(), need.getName()));
			}
		}
		return new Search(structure, Component.empty());
	}

	private static Near compare(final Level level, final BlockPos controls, final Direction front, final MachineKind.Layout layout) {
		final BlockPos origin = layout.controls();
		int solid = 0;
		int there = 0;
		int missing = 0;
		BlockPos first = origin;
		for (final Map.Entry<BlockPos, Slot> slot : layout.slots().entrySet()) {
			final BlockPos pos = place(slot.getKey().subtract(origin), controls, front);
			final boolean fits = level.isLoaded(pos) && slot.getValue().fits(level.getBlockState(pos));
			if (slot.getValue() != Slot.EMPTY) {
				solid++;
				there += fits ? 1 : 0;
			}
			if (!fits && missing++ == 0) {
				first = slot.getKey();
			}
		}
		return new Near(layout, missing, (double) there / solid, first);
	}

	private static List<BlockPos> place(final MachineKind.Layout layout, final BlockPos controls, final Direction front) {
		final BlockPos origin = layout.controls();
		final List<BlockPos> blocks = new ArrayList<>();
		layout.slots().forEach((pos, slot) -> {
			if (slot != Slot.EMPTY) {
				blocks.add(place(pos.subtract(origin), controls, front));
			}
		});
		return blocks;
	}

	/** From a layout into the world. @param offset from the controls: right, up and to the front */
	public static BlockPos place(final BlockPos offset, final BlockPos controls, final Direction front) {
		return controls.relative(front.getCounterClockWise(), offset.getX()).above(offset.getY()).relative(front, offset.getZ());
	}

	/** Seen by someone who looks at the controls. */
	private static Component where(final BlockPos offset) {
		final List<Component> parts = new ArrayList<>();
		addPart(parts, offset.getX(), "right", "left");
		addPart(parts, offset.getY(), "up", "down");
		addPart(parts, offset.getZ(), "front", "behind");
		Component all = parts.getFirst();
		for (final Component part : parts.subList(1, parts.size())) {
			all = Component.translatable(MESSAGE + "and", all, part);
		}
		return all;
	}

	private static void addPart(final List<Component> parts, final int blocks, final String more, final String less) {
		if (blocks != 0) {
			parts.add(Component.translatable(MESSAGE + (blocks > 0 ? more : less), Math.abs(blocks)));
		}
	}

	public List<BlockPos> all(final Level level, final Block block) {
		return this.blocks.stream().filter(pos -> level.getBlockState(pos).is(block)).toList();
	}

	double kilowatts() {
		return this.kind.kilowatts(this.size);
	}

	public boolean isLoaded(final Level level) {
		return this.blocks.stream().allMatch(level::isLoaded);
	}

	public static boolean isOneOf(final BlockState state, final Block... blocks) {
		for (final Block block : blocks) {
			if (state.is(block)) {
				return true;
			}
		}
		return false;
	}
}
