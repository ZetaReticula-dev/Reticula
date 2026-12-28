package usa.reticula.blocks.custom.end;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * The fruiting pods at the crown of a vesh tree. Each pod opens and shuts on its own random ticks, glowing while open,
 * so a vesh canopy slowly blinks out of step with itself. Random ticks keep it free: no block entity, no scheduled ticks.
 */
public class BlinkpodBlock extends Block {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;

	public BlinkpodBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(OPEN, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(OPEN);
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (random.nextInt(3) == 0) {
			final boolean open = !state.getValue(OPEN);
			level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_ALL);
			level.playSound(null, pos, open ? SoundEvents.CHORUS_FLOWER_GROW : SoundEvents.CHORUS_FLOWER_DEATH, SoundSource.BLOCKS, 0.3F,
					1.4F + random.nextFloat() * 0.4F);
		}
	}
}
