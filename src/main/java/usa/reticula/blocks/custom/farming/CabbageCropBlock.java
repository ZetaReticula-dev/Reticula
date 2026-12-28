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

/** A slow, eight-stage farmland crop like beetroot's cousin: cabbage heads only form at the last age. */
public class CabbageCropBlock extends CropBlock {
	public static final int MAX_AGE = 7;
	private static final IntegerProperty AGE = BlockStateProperties.AGE_7;

	public CabbageCropBlock(final BlockBehaviour.Properties properties) {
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
		return ReticulaItems.CABBAGE_SEEDS;
	}
}
