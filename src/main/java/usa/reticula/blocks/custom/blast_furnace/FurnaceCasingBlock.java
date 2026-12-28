package usa.reticula.blocks.custom.blast_furnace;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * Casing that knows where it is in a finished furnace, so that walls and roof look like whole plates. {@link FurnaceLook} sets that.
 * The walls look the same from all four sides, so it doesn't matter which way the furnace faces.
 */
public class FurnaceCasingBlock extends Block {
	/** 0 for loose casing, then {@code 1 + layer * 9 + z * 3 + x} from the north-west corner. Layer 0 is the bottom, 1 the top. */
	public static final IntegerProperty SPOT = IntegerProperty.create("spot", 0, 18);
	/** The coils next to it are glowing. */
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final int SIZE = 3;

	public FurnaceCasingBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(SPOT, 0).setValue(LIT, false));
	}

	public static int spot(final boolean top, final int x, final int z) {
		return 1 + (top ? SIZE * SIZE : 0) + z * SIZE + x;
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return switch (rotation) {
			case NONE -> state;
			case CLOCKWISE_90 -> turned(state);
			case CLOCKWISE_180 -> turned(turned(state));
			case COUNTERCLOCKWISE_90 -> turned(turned(turned(state)));
		};
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return switch (mirror) {
			case NONE -> state;
			case LEFT_RIGHT -> moved(state, x(state), SIZE - 1 - z(state));
			case FRONT_BACK -> moved(state, SIZE - 1 - x(state), z(state));
		};
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SPOT, LIT);
	}

	/** A quarter turn clockwise, seen from above. */
	private static BlockState turned(final BlockState state) {
		return moved(state, SIZE - 1 - z(state), x(state));
	}

	private static BlockState moved(final BlockState state, final int x, final int z) {
		final int spot = state.getValue(SPOT);
		return spot == 0 ? state : state.setValue(SPOT, spot(spot > SIZE * SIZE, x, z));
	}

	private static int x(final BlockState state) {
		return Math.max(0, state.getValue(SPOT) - 1) % SIZE;
	}

	private static int z(final BlockState state) {
		return Math.max(0, state.getValue(SPOT) - 1) / SIZE % SIZE;
	}
}
