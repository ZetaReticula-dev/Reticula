package usa.reticula.blocks.custom.end;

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

/**
 * Small undergrowth of the alien End biomes. Vanilla plants check {@code #minecraft:supports_vegetation}, which would let
 * them root on grass and let overworld flowers root on our sods, so these use their own tag: the three sods and end stone.
 */
public class EndPlantBlock extends VegetationBlock {
	public static final TagKey<Block> SUPPORTS_END_VEGETATION = TagKey.create(Registries.BLOCK, Reticula.id("supports_end_vegetation"));
	private final VoxelShape shape;

	public EndPlantBlock(final VoxelShape shape, final BlockBehaviour.Properties properties) {
		super(properties);
		this.shape = shape;
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(SUPPORTS_END_VEGETATION);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shape;
	}
}
