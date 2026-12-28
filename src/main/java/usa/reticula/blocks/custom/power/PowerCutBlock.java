package usa.reticula.blocks.custom.power;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Something that can cut a cable in two. Cables only fit on its two ends. */
public abstract class PowerCutBlock extends RotatedPillarBlock implements PowerPart {
	public static final BooleanProperty ON = BooleanProperty.create("on");

	PowerCutBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public final boolean passesPower() {
		return true;
	}

	@Override
	public final boolean passesPower(final BlockState state) {
		return state.getValue(ON);
	}

	@Override
	public final boolean joinsCable(final BlockState state, final Direction side) {
		return side.getAxis() == state.getValue(AXIS);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(ON);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
	}

	static void turn(final BlockState next, final Level level, final BlockPos pos) {
		level.setBlock(pos, next, Block.UPDATE_ALL);
		level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F, next.getValue(ON) ? 0.9F : 0.6F);
	}
}
