package usa.reticula.blocks.custom.farming;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import usa.reticula.items.ReticulaItems;

/** Planted straight from an onion, like a potato; four ages, and the bulb is the seed. */
public class OnionCropBlock extends CropBlock {
	public static final int MAX_AGE = 3;
	private static final IntegerProperty AGE = BlockStateProperties.AGE_3;

	public OnionCropBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected IntegerProperty getAgeProperty() {
		return AGE;
	}

	@Override
	public int getMaxAge() {
		return MAX_AGE;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return ReticulaItems.ONION;
	}
}
