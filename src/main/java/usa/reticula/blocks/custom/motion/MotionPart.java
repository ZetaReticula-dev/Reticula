package usa.reticula.blocks.custom.motion;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A block that turns, or is turned. */
public interface MotionPart {
	/** Whether it's drawn turning, by {@code MotionRenderer}. Its usual model is left out then. Never set on a flying ship, which only draws block models. */
	BooleanProperty TURNING = BooleanProperty.create("turning");

	/** Teeth that mesh with other gears, by size. A large gear has three times as many as a small one. */
	enum Gear {
		NONE, SMALL, LARGE
	}

	/** Whether a shaft fits on this side. */
	boolean joinsShaft(BlockState state, Direction side);

	/** What it stores at full speed, in kJ. What always turns slowly has a lot, or it would weigh nothing at the speed it has. */
	double inertia();

	/** What it loses at full speed, in kW. */
	double drag();

	default Gear gear() {
		return Gear.NONE;
	}

	/** Whether it takes work out of its shaft, see {@link ShaftNets#load} and {@link ShaftNets#share}. */
	default boolean takesWork() {
		return false;
	}

	/** What it turns around. Only asked of gears. */
	default Direction.Axis axis(final BlockState state) {
		return Direction.Axis.Y;
	}

	/** Whether it joins anything right now. A clutch that's off doesn't. */
	default boolean passesMotion(final BlockState state) {
		return true;
	}

	/** Parts that always turn exactly as fast as this one, wherever they are: the other pieces of a belt. They have to name this one too. */
	default List<BlockPos> turnsWith(final BlockState state, final BlockPos pos) {
		return List.of();
	}

	/** The block without anything that only shows how fast it goes. */
	default BlockState atRest(final BlockState state) {
		return state;
	}

	/** What pushes when it's told to, or null if it never does. */
	default @Nullable Push push(final BlockState state) {
		return null;
	}

	/** @param most in kW, at {@code best} turns a minute */
	record Push(double most, double best) {
	}

	/** What about a block matters to the others, which is everything but how it looks. */
	static BlockState still(final BlockState state) {
		final BlockState still = turning(state, false);
		return still.getBlock() instanceof MotionPart part ? part.atRest(still) : still;
	}

	static BlockState turning(final BlockState state, final boolean turning) {
		return state.getBlock() instanceof MotionPart && state.hasProperty(TURNING) ? state.setValue(TURNING, turning) : state;
	}

	static boolean isPart(final Block block) {
		return block instanceof MotionPart;
	}
}
