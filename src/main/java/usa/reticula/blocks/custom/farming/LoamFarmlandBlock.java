package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;

/**
 * Tilled {@link LoamBlock}. Never dries out, so it carries vanilla farmland's {@code moisture} property pinned at its
 * wettest (crops read it for their growth speed), and settles back into loam when something solid is built on top.
 */
public class LoamFarmlandBlock extends Block {
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 15.0);

	public LoamFarmlandBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FarmlandBlock.MOISTURE, 7));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FarmlandBlock.MOISTURE);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean useShapeForLightOcclusion(final BlockState state) {
		return true;
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (level.getBlockState(pos.above()).isSolid()) {
			level.setBlockAndUpdate(pos, ReticulaBlocks.LOAM.defaultBlockState());
			return;
		}
		LoamBlock.nurture(level, pos, random);
	}
}
