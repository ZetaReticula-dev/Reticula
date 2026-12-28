package usa.reticula.blocks.custom.power;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** A block that cables plug into. */
public interface PowerPart {
	/** What little resistance there is where two machines touch. */
	double TOUCHING_OHMS = 0.0001;

	/** Whether power can go in one side and out of another. If not, it only uses power. */
	boolean passesPower();

	/** The same, but right now: a switch only passes power while it's on. */
	default boolean passesPower(final BlockState state) {
		return this.passesPower();
	}

	/** Whether it runs on power. A gauge is plugged in too, but only looks. */
	default boolean usesPower() {
		return !this.passesPower();
	}

	default boolean makesPower() {
		return false;
	}

	/** Whether a cable fits on this side. */
	default boolean joinsCable(final BlockState state, final Direction side) {
		return true;
	}

	/** From one side of the block to the other. */
	default double ohms() {
		return TOUCHING_OHMS;
	}

	/** What it can carry for good. Anything with a limit is a cable. */
	default double mostAmps() {
		return Double.POSITIVE_INFINITY;
	}

	/** Whether it has to know what goes through it. */
	default boolean measuresPower() {
		return false;
	}

	/** Whether these two are joined up, seen from {@code from}. */
	static boolean joined(final BlockState from, final Direction side, final BlockState to) {
		return from.getBlock() instanceof PowerPart first && first.joinsCable(from, side) && to.getBlock() instanceof PowerPart second
				&& second.joinsCable(to, side.getOpposite());
	}
}
