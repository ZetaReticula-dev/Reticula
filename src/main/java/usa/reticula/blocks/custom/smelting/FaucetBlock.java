package usa.reticula.blocks.custom.smelting;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * Hangs off the outside of a smelter drain, {@link #FACING} pointing away from it, over a casting table or basin.
 * Right-click starts pouring the smelter's bottom metal into the block below; it stops on its own when the casting is
 * full, the metal runs out, or on another right-click. See {@link FaucetBlockEntity}.
 */
public class FaucetBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	/**
	 * The model's own seven boxes (channel floor, two side walls running 1 px past it, and the four-piece collar round
	 * the opening against the drain on the south edge when facing north), turned like the blockstate turns the model,
	 * so the outline and collision match what's drawn. Collision comes from this too (vanilla's getCollisionShape
	 * falls back to getShape).
	 */
	private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(Shapes.or(
			Block.box(5.0, 4.0, 10.0, 11.0, 6.0, 14.0),
			Block.box(5.0, 6.0, 9.0, 6.0, 9.0, 14.0),
			Block.box(10.0, 6.0, 9.0, 11.0, 9.0, 14.0),
			Block.box(4.0, 2.0, 14.0, 12.0, 6.0, 16.0),
			Block.box(4.0, 6.0, 14.0, 6.0, 11.0, 16.0),
			Block.box(10.0, 6.0, 14.0, 12.0, 11.0, 16.0),
			Block.box(6.0, 9.0, 14.0, 10.0, 11.0, 16.0)));

	public FaucetBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPES.get(state.getValue(FACING));
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (level instanceof final ServerLevel serverLevel && level.getBlockEntity(pos) instanceof final FaucetBlockEntity faucet) {
			faucet.toggle(serverLevel, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final Direction clicked = context.getClickedFace();
		final Direction facing = clicked.getAxis().isHorizontal() ? clicked : context.getHorizontalDirection().getOpposite();
		return this.defaultBlockState().setValue(FACING, facing);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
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

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new FaucetBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level instanceof ServerLevel ? createTickerHelper(type, ReticulaBlockEntities.FAUCET, FaucetBlockEntity::serverTick) : null;
	}
}
