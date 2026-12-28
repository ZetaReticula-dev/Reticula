package usa.reticula.blocks.custom.power;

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
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Something to read off while flying. What it shows is part of its block state, so it's drawn on a moving ship like any other block.
 * Using it gives the exact number, and a comparator can read it.
 */
public abstract class InstrumentBlock extends BaseEntityBlock {
	/** Which way its face points. */
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

	protected InstrumentBlock(final Properties properties) {
		super(properties);
	}

	/** What it should look like right now. Called a few times a second. */
	protected abstract BlockState show(BlockState state, ServerLevel level, BlockPos pos);

	/** What it says when someone uses it. */
	protected abstract Component read(BlockState state, ServerLevel level, BlockPos pos);

	/** From 0 to 15. */
	protected abstract int signal(BlockState state, Level level, BlockPos pos);

	/** Every second. For the ones that make a noise. */
	protected void sound(final BlockState state, final ServerLevel level, final BlockPos pos) {
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new InstrumentBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level.isClientSide() ? null : createTickerHelper(type, ReticulaBlockEntities.INSTRUMENT, (in, pos, now, instrument) -> instrument.tick(in, pos, now));
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel) {
			player.sendOverlayMessage(this.read(state, serverLevel, pos));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return this.signal(state, level, pos);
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
