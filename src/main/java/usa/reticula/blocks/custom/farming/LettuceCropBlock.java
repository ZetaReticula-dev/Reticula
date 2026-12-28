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

/** A quick four-stage farmland crop: the head can only be cut at the last age, and it is planted from seeds. */
public class LettuceCropBlock extends CropBlock {
	public static final int MAX_AGE = 3;
	private static final IntegerProperty AGE = BlockStateProperties.AGE_3;

	public LettuceCropBlock(final BlockBehaviour.Properties properties) {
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
		return ReticulaItems.LETTUCE_SEEDS;
	}
}
