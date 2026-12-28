package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A short, round-ish log stump (12x6x12) that can be sat on. Extends {@link ChairBlock} rather than duplicating its
 * sit logic so {@link usa.reticula.entities.custom.SeatEntity}'s "is my chair still here" check and dismount
 * search keep working unchanged; only the shape and seat height differ. The shape is the same on every side, so
 * {@link #FACING} only decides which way the sitter faces.
 */
public class StumpBlock extends ChairBlock {
	/** Set only by the worldgen feature files, so termites can tell a wild stump from one a player put down. */
	public static final BooleanProperty NATURAL = BooleanProperty.create("natural");

	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 6.0, 14.0);

	public StumpBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(NATURAL, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(NATURAL);
	}

	@Override
	protected double getSeatHeight() {
		return 6.0 / 16.0;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}
}
