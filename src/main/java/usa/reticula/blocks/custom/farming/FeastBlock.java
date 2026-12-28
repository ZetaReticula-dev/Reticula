package usa.reticula.blocks.custom.farming;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A big dish set out on a table: right-click it holding the right dish (a bowl) to ladle one serving into your hands.
 * {@code servings} counts down from {@link #MAX_SERVINGS}; at 0 only the empty platter is left, and any click clears it.
 */
public class FeastBlock extends Block {
	public static final int MAX_SERVINGS = 4;
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, MAX_SERVINGS);
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 8.0, 15.0);
	private final Supplier<Item> serving;
	private final Item container;

	public FeastBlock(final Supplier<Item> serving, final Item container, final BlockBehaviour.Properties properties) {
		super(properties);
		this.serving = serving;
		this.container = container;
		this.registerDefaultState(this.stateDefinition.any().setValue(SERVINGS, MAX_SERVINGS).setValue(FACING, Direction.NORTH));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(final net.minecraft.world.item.context.BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (state.getValue(SERVINGS) == 0 || this.container == Items.AIR || !stack.is(this.container)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			stack.consume(1, player);
			this.serve(level, pos, state, player);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (state.getValue(SERVINGS) == 0) {
			if (!level.isClientSide()) {
				level.removeBlock(pos, false);
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.container != Items.AIR) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			this.serve(level, pos, state, player);
		}
		return InteractionResult.SUCCESS;
	}

	private void serve(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		final ItemStack plated = new ItemStack(this.serving.get());
		if (!player.getInventory().add(plated)) {
			net.minecraft.world.level.block.Block.popResource(level, pos.above(), plated);
		}
		level.setBlock(pos, state.setValue(SERVINGS, state.getValue(SERVINGS) - 1), 3);
		level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
		return direction == Direction.DOWN && !state.canSurvive(level, pos)
				? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, level, ticks, pos, direction, neighborPos, neighborState, random);
	}

	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return level.getBlockState(pos.below()).isSolid();
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SERVINGS, FACING);
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return state.getValue(SERVINGS) * 3;
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType pathType) {
		return false;
	}
}
