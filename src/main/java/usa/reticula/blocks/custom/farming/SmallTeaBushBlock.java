package usa.reticula.blocks.custom.farming;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.items.ReticulaItems;

/**
 * A young tea plant, sown with tea seeds straight into dirt (no farmland), which in time fills out into a
 * {@link TeaBushBlock}. Modeled on Farmer's Respite's tea bush, including its growth chance and no bone meal.
 */
public class SmallTeaBushBlock extends VegetationBlock {
	private static final int GROW_CHANCE = 20;
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 8.0);

	public SmallTeaBushBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (random.nextInt(GROW_CHANCE) == 0 && level.getRawBrightness(pos, 0) >= 9) {
			level.setBlockAndUpdate(pos, ReticulaBlocks.TEA_BUSH.defaultBlockState());
		}
	}

	@Override
	protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
		return new ItemStack(ReticulaItems.TEA_SEEDS);
	}
}
