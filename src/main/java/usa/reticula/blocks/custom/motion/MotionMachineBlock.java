package usa.reticula.blocks.custom.motion;

import usa.reticula.blocks.ReticulaBlockEntities;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;


/** Sits at the end of a shaft. */
public abstract class MotionMachineBlock extends Block implements MotionPart, EntityBlock, MotionBlockEntity.Active {
	/** The side its shaft is on. */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;

	protected MotionMachineBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	/** What it says when someone uses it. */
	protected abstract Component read(BlockState state, ServerLevel level, BlockPos pos);

	@Override
	public final boolean joinsShaft(final BlockState state, final Direction side) {
		return side == state.getValue(FACING);
	}

	@Override
	public void look(final BlockState state, final ServerLevel level, final BlockPos pos) {
		ShaftNets.of(level).wake(pos);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	/** Goes on the end of a shaft that was clicked. Anywhere else its shaft points at the player. */
	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final Direction back = context.getClickedFace().getOpposite();
		final BlockState there = context.getLevel().getBlockState(context.getClickedPos().relative(back));
		final boolean fits = there.getBlock() instanceof MotionPart part && part.joinsShaft(there, context.getClickedFace());
		return this.defaultBlockState().setValue(FACING, fits ? back : context.getNearestLookingDirection().getOpposite());
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel) {
			player.sendOverlayMessage(this.read(state, serverLevel, pos));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new MotionBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return ticker(level, type);
	}

	@SuppressWarnings("unchecked")
	static <T extends BlockEntity> @Nullable BlockEntityTicker<T> ticker(final Level level, final BlockEntityType<T> type) {
		return level.isClientSide() || type != ReticulaBlockEntities.MOTION ? null : (BlockEntityTicker<T>) (BlockEntityTicker<MotionBlockEntity>) MotionBlockEntity::tick;
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}
}
