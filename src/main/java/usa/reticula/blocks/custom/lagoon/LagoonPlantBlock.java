package usa.reticula.blocks.custom.lagoon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.Reticula;

/** Undergrowth that only roots on sky lagoon ground, so it stays an island find instead of spreading over grass. */
public class LagoonPlantBlock extends VegetationBlock {
	public static final TagKey<Block> SUPPORTS_LAGOON_VEGETATION = TagKey.create(Registries.BLOCK, Reticula.id("supports_lagoon_vegetation"));
	private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 10.0);

	public LagoonPlantBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(SUPPORTS_LAGOON_VEGETATION);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}
}
