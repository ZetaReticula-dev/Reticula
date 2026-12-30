package usa.reticula.blocks.custom.machine;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * What can go in one place of a large machine. The first block is the one that's asked for when there's something else there. A mod with
 * machines of its own makes its own slots.
 */
public final class Slot {
	public static final Slot CONTROLS = of(() -> List.of(ReticulaBlocks.MACHINE_CONTROLS));
	/** Hatches can go anywhere in the casing, so that pipes and cables go where they fit. */
	public static final Slot CASING = of(() -> List.of(ReticulaBlocks.STEEL_CASING, ReticulaBlocks.ITEM_HATCH, ReticulaBlocks.POWER_HATCH,
			ReticulaBlocks.PIPE_HATCH, ReticulaBlocks.SHAFT_BEARING));
	public static final Slot RIBBED = of(() -> List.of(ReticulaBlocks.RIBBED_CASING));
	/** Where a beam or a drum ends, and its shaft can come in. */
	public static final Slot BEAM_END = of(() -> List.of(ReticulaBlocks.RIBBED_CASING, ReticulaBlocks.SHAFT_BEARING));
	public static final Slot LID = of(() -> List.of(ReticulaBlocks.LID_CASING));
	public static final Slot BRICKS = of(() -> List.of(ReticulaBlocks.FIRECLAY_BRICKS));
	public static final Slot GUIDE_RAIL = of(() -> List.of(ReticulaBlocks.GUIDE_RAIL));
	public static final Slot WEIGHT = of(() -> List.of(ReticulaBlocks.HAMMER_WEIGHT));
	public static final Slot ANVIL = of(() -> List.of(ReticulaBlocks.HAMMER_ANVIL));
	public static final Slot CHAIN = of(() -> List.of(Blocks.IRON_CHAIN));
	public static final Slot DRUM = of(() -> List.of(ReticulaBlocks.WINDING_DRUM));
	public static final Slot SPOOL = of(() -> List.of(ReticulaBlocks.WIRE_SPOOL));
	public static final Slot FEEDER = of(() -> List.of(ReticulaBlocks.WIRE_FEEDER));
	public static final Slot TAP = of(() -> List.of(ReticulaBlocks.FURNACE_TAP));
	public static final Slot DOOR = of(() -> List.of(ReticulaBlocks.FURNACE_DOOR));
	public static final Slot SCRAP_HATCH = of(() -> List.of(ReticulaBlocks.SCRAP_HATCH));
	public static final Slot ROD_PORT = of(() -> List.of(ReticulaBlocks.ROD_PORT));
	public static final Slot ROD = of(() -> List.of(ReticulaBlocks.GRAPHITE_ROD));
	public static final Slot CLAMP = of(() -> List.of(ReticulaBlocks.ROD_CLAMP));
	public static final Slot COPPER_BAR = of(() -> List.of(ReticulaBlocks.COPPER_BAR));
	/** Has to stay clear, for something that moves or melts there. */
	public static final Slot EMPTY = new Slot(() -> List.of(Blocks.AIR), BlockState::isAir);

	/** Asked for late, because the blocks may not be there yet when this class loads. */
	private final Supplier<List<Block>> blocks;
	private final Predicate<BlockState> fits;

	private Slot(final Supplier<List<Block>> blocks, final Predicate<BlockState> fits) {
		this.blocks = blocks;
		this.fits = fits;
	}

	public static Slot of(final Supplier<List<Block>> blocks) {
		return new Slot(blocks, state -> blocks.get().contains(state.getBlock()));
	}

	boolean fits(final BlockState state) {
		return this.fits.test(state);
	}

	Block wanted() {
		return this.blocks.get().getFirst();
	}
}
