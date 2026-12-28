package usa.reticula.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * A small hand-cranked turntable. Discs go in and pop out like vanilla's {@code JukeboxBlock} ({@link #useItemOn}
 * copies {@code JukeboxPlayable.tryInsertIntoJukebox}), but the song only plays while it's being cranked
 * (right-click, or hold right-click) or while it's powered, and pauses where it left off otherwise - see {@link
 * CrankRecordPlayerBlockEntity}. Sneak + right-click with an empty hand takes the disc out, since plain right-click
 * is the crank.
 */
public class CrankRecordPlayerBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty HAS_RECORD = BlockStateProperties.HAS_RECORD;
	public static final BooleanProperty PLAYING = BooleanProperty.create("playing");
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 9.0);

	public CrankRecordPlayerBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any()
				.setValue(FACING, Direction.NORTH).setValue(HAS_RECORD, false).setValue(PLAYING, false).setValue(POWERED, false));
	}

	@Override
	protected InteractionResult useItemOn(
			final ItemStack itemStack,
			final BlockState state,
			final Level level,
			final BlockPos pos,
			final Player player,
			final InteractionHand hand,
			final BlockHitResult hitResult) {
		if (state.getValue(HAS_RECORD) || !CrankRecordPlayerBlockEntity.isMusicDisc(itemStack)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}

		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CrankRecordPlayerBlockEntity recordPlayer) {
			recordPlayer.insertDisc(itemStack.consumeAndReturn(1, player));
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
			player.awardStat(Stats.PLAY_RECORD);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!state.getValue(HAS_RECORD) || !(level.getBlockEntity(pos) instanceof CrankRecordPlayerBlockEntity recordPlayer)) {
			return InteractionResult.PASS;
		}

		if (player.isSecondaryUseActive()) {
			recordPlayer.popOutTheItem();
			return InteractionResult.SUCCESS;
		}

		if (!level.isClientSide()) {
			recordPlayer.crank();
			// A soft ratchet click per turn; the low volume keeps it from drowning out the song when held.
			level.playSound(null, pos, SoundEvents.TRIPWIRE_CLICK_ON, SoundSource.BLOCKS, 0.15F, 1.6F + level.getRandom().nextFloat() * 0.2F);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	protected void neighborChanged(
			final BlockState state, final Level level, final BlockPos pos, final Block block, final @Nullable Orientation orientation, final boolean movedByPiston) {
		boolean powered = level.hasNeighborSignal(pos);
		if (powered != state.getValue(POWERED)) {
			level.setBlock(pos, state.setValue(POWERED, powered), 2);
		}
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState()
				.setValue(FACING, context.getHorizontalDirection().getOpposite())
				.setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
	}

	@Override
	protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
		Containers.updateNeighboursAfterDestroy(state, level, pos);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return level.getBlockEntity(pos) instanceof CrankRecordPlayerBlockEntity recordPlayer ? recordPlayer.getComparatorOutput() : 0;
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
		builder.add(FACING, HAS_RECORD, PLAYING, POWERED);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CrankRecordPlayerBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		if (!level.isClientSide()) {
			return createTickerHelper(type, ReticulaBlockEntities.CRANK_RECORD_PLAYER, CrankRecordPlayerBlockEntity::serverTick);
		}

		return state.getValue(PLAYING) ? createTickerHelper(type, ReticulaBlockEntities.CRANK_RECORD_PLAYER, CrankRecordPlayerBlockEntity::clientTick) : null;
	}
}
