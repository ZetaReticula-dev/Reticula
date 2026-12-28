package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * The casting table (a cast, blank cast or empty bucket sits in its top, metal is poured over or into it) and casting
 * basin (a cauldron-shaped mold that takes a whole block's worth). Right-click with one of those places it on a table,
 * right-click with a part, ingot or nugget presses it into a blank cast; right-click with anything else takes the
 * finished result, then the pressed part, then what's on the table.
 */
public class CastingBlock extends BaseEntityBlock {
	private static final VoxelShape TABLE_SHAPE = Shapes.or(
			Shapes.join(Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0), Block.box(1.0, 14.0, 1.0, 15.0, 16.0, 15.0), BooleanOp.ONLY_FIRST),
			Block.box(0.0, 0.0, 0.0, 4.0, 12.0, 4.0),
			Block.box(12.0, 0.0, 0.0, 16.0, 12.0, 4.0),
			Block.box(0.0, 0.0, 12.0, 4.0, 12.0, 16.0),
			Block.box(12.0, 0.0, 12.0, 16.0, 12.0, 16.0));
	// Like vanilla's AbstractCauldronBlock: the gaps between the feet have to be cut out, or MoreCulling takes the bottom
	// for a full face and hides the top of the block underneath.
	private static final VoxelShape BASIN_SHAPE = Shapes.join(Shapes.block(), Shapes.or(
			Block.box(2.0, 4.0, 2.0, 14.0, 16.0, 14.0),
			Block.box(0.0, 0.0, 5.0, 16.0, 2.0, 11.0),
			Block.box(5.0, 0.0, 0.0, 11.0, 2.0, 16.0)), BooleanOp.ONLY_FIRST);

	private final boolean basin;

	public CastingBlock(final boolean basin, final BlockBehaviour.Properties properties) {
		super(properties);
		this.basin = basin;
	}

	public boolean isBasin() {
		return this.basin;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.basin ? BASIN_SHAPE : TABLE_SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final CastingBlockEntity casting)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (Casts.isBlankCast(casting.onTable()) && casting.pressed().isEmpty() && Casts.pressShape(stack) != null) {
			if (!level.isClientSide()) {
				casting.pressHead(stack);
			}
			return InteractionResult.SUCCESS;
		}
		if (!this.basin && casting.onTable().isEmpty() && casting.output().isEmpty() && Casts.fitsTable(stack)) {
			if (!level.isClientSide()) {
				casting.placeOnTable(stack);
			}
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.TRY_WITH_EMPTY_HAND;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!(level.getBlockEntity(pos) instanceof final CastingBlockEntity casting)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			final ItemStack taken = casting.take();
			if (!taken.isEmpty() && !player.getInventory().add(taken)) {
				player.drop(taken, false, Prediction.PREDICTED);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CastingBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level instanceof ServerLevel ? createTickerHelper(type, ReticulaBlockEntities.CASTING, CastingBlockEntity::serverTick)
				: createTickerHelper(type, ReticulaBlockEntities.CASTING, CastingBlockEntity::clientTick);
	}
}
