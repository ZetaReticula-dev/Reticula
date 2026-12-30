package usa.reticula.blocks.custom.smelting;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;

/**
 * A molten metal placed in the world. Extends vanilla lava so it flows, burns, lights fires, fizzes into water,
 * slows down outside the nether and follows the lavaSourceConversion game rule exactly like lava does; only the block
 * it places differs, and it spreads only two blocks from a source on the ground in every dimension (lava's drop-off
 * is 1 in the nether and 2 elsewhere; 3 turns the source's 8 into 5 then 2, and the next step would be gone).
 */
public class MoltenMetalFluid extends LavaFluid {
	private final MoltenMetal metal;

	public MoltenMetalFluid(final MoltenMetal metal, final Fluid.Properties properties) {
		super(properties);
		this.metal = metal;
	}

	public MoltenMetal metal() {
		return this.metal;
	}

	@Override
	public int getDropOff(final LevelReader level) {
		return 3;
	}

	@Override
	public int getSlopeFindDistance(final LevelReader level) {
		return 2;
	}

	@Override
	public BlockState createLegacyBlock(final FluidState fluidState) {
		return this.metal.liquidBlock().defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(fluidState));
	}
}
