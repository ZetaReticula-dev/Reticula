package usa.reticula.blocks.custom;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.entities.custom.SeatEntity;

/**
 * A solid, full-collision chair (legs, seat and backrest are all real collision boxes, so it can't be walked through),
 * kept inside a single block space so it doesn't poke into the block above.
 * Vanilla has no way to "sit" other than riding an entity, so right-clicking spawns an invisible {@link SeatEntity} on
 * the seat and mounts the player on it - the seat is only the thing being ridden, not the chair's collision, and it
 * removes itself as soon as it's empty or the chair is gone. {@link #FACING} is the way the sitter faces (toward
 * whoever placed it, same as {@code AbstractFurnaceBlock}'s front); the backrest is on the opposite side.
 */
public class ChairBlock extends Block {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
			Block.box(2.0, 0.0, 2.0, 4.0, 6.0, 4.0),
			Block.box(12.0, 0.0, 2.0, 14.0, 6.0, 4.0),
			Block.box(12.0, 0.0, 12.0, 14.0, 6.0, 14.0),
			Block.box(2.0, 0.0, 12.0, 4.0, 6.0, 14.0),
			Block.box(1.0, 6.0, 1.0, 15.0, 8.0, 15.0),
			Block.box(1.0, 8.0, 13.0, 15.0, 16.0, 15.0)));

	public ChairBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (player.isSecondaryUseActive() || player.isPassenger()) {
			return InteractionResult.PASS;
		}

		final BlockPos seatPos = this.getSeatPos(state, pos);
		if (!level.getEntitiesOfClass(SeatEntity.class, new AABB(seatPos)).isEmpty()) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			final SeatEntity seat = new SeatEntity(level, seatPos, state.getValue(FACING), this.getSeatHeight());
			level.addFreshEntity(seat);
			player.startRiding(seat);
		}

		return InteractionResult.SUCCESS;
	}

	protected double getSeatHeight() {
		return 8.0 / 16.0;
	}

	/** The block whose seat gets sat on when this one is clicked - see {@link TallChairBlock}'s upper half. */
	protected BlockPos getSeatPos(final BlockState state, final BlockPos pos) {
		return pos;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPES.get(state.getValue(FACING));
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
}
