package usa.reticula.blocks.custom.farming;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.Reticula;

/**
 * A placed pie in four slices, shaped like {@link usa.reticula.blocks.custom.PumpkinPieBlock}. Right-clicking
 * with a knife carves off a slice item to carry; an empty hand eats a slice on the spot with that slice's own food values.
 */
public class PieBlock extends Block {
	public static final int MAX_BITES = 3;
	public static final IntegerProperty BITES = IntegerProperty.create("bites", 0, MAX_BITES);
	private static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Reticula.id("knives"));
	private static final VoxelShape[] SHAPE_BY_BITE = {
			Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0),
			Shapes.or(Block.box(2.0, 0.0, 8.0, 8.0, 4.0, 14.0), Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 8.0)),
			Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 8.0),
			Block.box(8.0, 0.0, 2.0, 14.0, 4.0, 8.0)
	};
	private final Supplier<Item> slice;

	public PieBlock(final Supplier<Item> slice, final BlockBehaviour.Properties properties) {
		super(properties);
		this.slice = slice;
		this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE_BY_BITE[state.getValue(BITES)];
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final net.minecraft.world.phys.BlockHitResult hit) {
		if (!stack.is(KNIVES)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!level.isClientSide()) {
			popResource(level, pos, new ItemStack(this.slice.get()));
			level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.0F);
			stack.hurtAndBreak(1, player, hand);
			this.removeSlice(level, pos, state);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		final FoodProperties food = this.slice.get().components().get(DataComponents.FOOD);
		if (food == null || !player.canEat(false)) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			player.getFoodData().eat(food);
			level.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.8F, 1.0F);
			level.gameEvent(player, GameEvent.EAT, pos);
			this.removeSlice(level, pos, state);
		}
		return InteractionResult.SUCCESS;
	}

	private void removeSlice(final Level level, final BlockPos pos, final BlockState state) {
		final int bites = state.getValue(BITES);
		if (bites < MAX_BITES) {
			level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
		} else {
			level.removeBlock(pos, false);
			level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
		}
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
		builder.add(BITES);
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return (MAX_BITES + 1 - state.getValue(BITES)) * 3;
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
