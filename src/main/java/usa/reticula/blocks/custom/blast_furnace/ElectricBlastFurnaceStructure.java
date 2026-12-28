package usa.reticula.blocks.custom.blast_furnace;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

/**
 * A complete electric blast furnace, 3x3 and four tall: the controller in the middle of the bottom layer's front, two
 * middle layers of eight {@link HeatingCoilBlock}s around an air block, and casing everywhere else. Any casing can be
 * swapped for a hatch; it needs at least one each of the item input, item output and energy hatches. Which casing, coils
 * and hatches those are is up to the controller's {@link FurnaceTier}.
 *
 * <p>Spots are numbered 0-35, {@code layer * 9 + depth * 3 + side}, as seen by someone facing the controller: layers go
 * bottom to top, depth front to back, sides left to right. The screen uses the number to say where a problem is.
 */
public record ElectricBlastFurnaceStructure(int temperature, List<BlockPos> inputs, List<BlockPos> outputs, List<BlockPos> energyHatches) {
	private static final int SIZE = 3;
	static final int HEIGHT = 4;
	private static final int CONTROLLER_SPOT = 1;
	/** The middle of a layer; in the coil layers that is the hollow core. */
	private static final int LAYER_CENTER = 4;

	/** What keeps a furnace from working. The first four are about one spot; the last three about the whole furnace. */
	public enum Problem {
		CASING, COIL, CORE, UNLOADED, NO_INPUT, NO_OUTPUT, NO_ENERGY;

		public boolean hasSpot() {
			return this.ordinal() < NO_INPUT.ordinal();
		}
	}

	/** Exactly one of {@code structure} and {@code problem} is set. */
	public record Scan(@Nullable ElectricBlastFurnaceStructure structure, @Nullable Problem problem, int spot) {
		private static Scan failed(final Problem problem, final int spot) {
			return new Scan(null, problem, spot);
		}
	}

	public static Scan scan(final Level level, final FurnaceTier tier, final BlockPos controller, final Direction facing) {
		final Direction back = facing.getOpposite();
		final Direction right = back.getClockWise();
		final List<BlockPos> inputs = new ArrayList<>();
		final List<BlockPos> outputs = new ArrayList<>();
		final List<BlockPos> energyHatches = new ArrayList<>();

		for (int spot = 0; spot < SIZE * SIZE * HEIGHT; spot++) {
			if (spot == CONTROLLER_SPOT) {
				continue;
			}
			final int layer = spot / (SIZE * SIZE);
			final boolean coilLayer = layer > 0 && layer < HEIGHT - 1;
			final BlockPos pos = controller.above(layer).relative(back, spot / SIZE % SIZE).relative(right, spot % SIZE - 1);
			if (!level.isLoaded(pos)) {
				return Scan.failed(Problem.UNLOADED, spot);
			}
			final BlockState state = level.getBlockState(pos);
			final Block block = state.getBlock();
			if (coilLayer && spot % (SIZE * SIZE) == LAYER_CENTER) {
				if (!state.isAir()) {
					return Scan.failed(Problem.CORE, spot);
				}
			} else if (coilLayer) {
				if (block != tier.coil()) {
					return Scan.failed(Problem.COIL, spot);
				}
			} else if (block == tier.inputHatch()) {
				inputs.add(pos);
			} else if (block == tier.outputHatch()) {
				outputs.add(pos);
			} else if (block == tier.energyHatch()) {
				energyHatches.add(pos);
			} else if (block != tier.casing()) {
				return Scan.failed(Problem.CASING, spot);
			}
		}

		if (inputs.isEmpty()) {
			return Scan.failed(Problem.NO_INPUT, 0);
		}
		if (outputs.isEmpty()) {
			return Scan.failed(Problem.NO_OUTPUT, 0);
		}
		if (energyHatches.isEmpty()) {
			return Scan.failed(Problem.NO_ENERGY, 0);
		}
		return new Scan(new ElectricBlastFurnaceStructure(tier.coil().temperature(), List.copyOf(inputs), List.copyOf(outputs),
				List.copyOf(energyHatches)), null, 0);
	}
}
