package usa.reticula.fluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * The End's glowing liquid. It flows like water but thicker: slower, and half as far. It isn't in the {@code water} tag,
 * so it doesn't drown anything, hurt endermen, wet farmland or turn lava to stone, and it never makes new sources, so
 * brine has to be carried home from the End.
 */
public class VoidBrineFluid extends WaterFluid {
	public VoidBrineFluid(final Fluid.Properties properties) {
		super(properties);
	}

	@Override
	protected boolean canConvertToSource(final ServerLevel level) {
		return false;
	}

	@Override
	public int getDropOff(final LevelReader level) {
		return 2;
	}

	@Override
	public int getTickDelay(final LevelReader level) {
		return 15;
	}

	@Override
	public BlockState createLegacyBlock(final FluidState fluidState) {
		return ReticulaBlocks.VOID_BRINE.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
	}

	// Water's rule, with brine in water's place.
	@Override
	public boolean canBeReplacedWith(final FluidState state, final BlockGetter level, final BlockPos pos, final FluidState other, final Direction direction) {
		return direction == Direction.DOWN && other.getType() != this;
	}
}
