package usa.reticula.blocks.custom.blast_furnace;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** One of the sixteen coils around an electric blast furnace's core. The furnace gets as hot as its coils, which all have to be the same block. */
public class HeatingCoilBlock extends Block {
	/** Glowing, because its furnace is working. */
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private final int temperature;

	public HeatingCoilBlock(final int temperature, final BlockBehaviour.Properties properties) {
		super(properties);
		this.temperature = temperature;
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	/** In °C. */
	public int temperature() {
		return this.temperature;
	}
}
