package usa.reticula.blocks.custom.cutting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

/**
 * A wood cutting board, shaped and placed like Farmer's Delight's (handle on the side facing away from the player).
 * Right-click with any item puts one on the empty board; right-click with a tool runs the matching
 * {@link CuttingBoardRecipe} on what's lying there; an empty hand takes it back.
 */
public class CuttingBoardBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);

	public CuttingBoardBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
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
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final CuttingBoardBlockEntity board)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (board.item().isEmpty()) {
			if (!level.isClientSide()) {
				board.setItem(stack.consumeAndReturn(1, player));
				level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		if (!(level instanceof final ServerLevel serverLevel)) {
			return InteractionResult.SUCCESS;
		}
		final CuttingBoardRecipe recipe = CuttingBoardRecipe.find(serverLevel, board.item(), stack);
		if (recipe == null) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		board.take();
		for (final ItemStackTemplate result : recipe.results()) {
			final ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, result.create());
			drop.setDeltaMovement(level.getRandom().nextGaussian() * 0.03, 0.15, level.getRandom().nextGaussian() * 0.03);
			level.addFreshEntity(drop);
		}
		stack.hurtAndBreak(1, player, hand);
		level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.0F);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final CuttingBoardBlockEntity board) || board.item().isEmpty()) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			final ItemStack taken = board.take();
			if (!player.getInventory().add(taken)) {
				player.drop(taken, false, Prediction.PREDICTED);
			}
			level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CuttingBoardBlockEntity(pos, state);
	}
}
