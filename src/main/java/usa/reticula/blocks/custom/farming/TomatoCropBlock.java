package usa.reticula.blocks.custom.farming;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.items.ReticulaItems;

/**
 * A crop planted on farmland with tomato seeds, like wheat - but harvested like a sweet berry bush: right-clicking
 * it once fully grown picks tomatoes without destroying the plant, dropping it back to a still-growing age instead
 * of age 0 so it doesn't need replanting. Breaking it outright still yields seeds (plus tomatoes/bonus seeds at max
 * age) via its loot table, same as wheat. On a {@link TrellisBlock} it also climbs into bare trellises stacked above.
 */
public class TomatoCropBlock extends CropBlock implements TrellisLoggable {
	public static final int MAX_AGE = 3;
	private static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	/** Which level of a climbing plant this is; only picks the texture, so the levels join up. */
	private static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
	/** As far as Farmer's Delight's tomatoes climb. */
	private static final int MAX_HEIGHT = 3;
	private static final int CLIMB_CHANCE = 5;
	/** A potato's chance of also giving a poisonous one; the loot table uses the same for breaking a ripe plant. */
	private static final float ROTTEN_CHANCE = 0.02F;
	private static final VoxelShape SHAPE_X = Shapes.or(Block.column(12.0, 0.0, 16.0), TrellisBlock.shape(Direction.Axis.X));
	private static final VoxelShape SHAPE_Z = Shapes.or(Block.column(12.0, 0.0, 16.0), TrellisBlock.shape(Direction.Axis.Z));

	public TomatoCropBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(TRELLIS, Trellis.NONE).setValue(PART, Part.SINGLE));
	}

	@Override
	protected IntegerProperty getAgeProperty() {
		return AGE;
	}

	@Override
	public int getMaxAge() {
		return MAX_AGE;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, TRELLIS, PART);
	}

	@Override
	protected ItemLike getBaseSeedId() {
		return ReticulaItems.TOMATO_SEEDS;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return TrellisLoggable.withTrellisFrom(defaultBlockState(), context.getLevel().getBlockState(context.getClickedPos()));
	}

	@Override
	protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
		return !TrellisLoggable.isLogged(state) && isTrellis(context.getItemInHand()) || super.canBeReplaced(state, context);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return switch (state.getValue(TRELLIS)) {
			case NONE -> super.getShape(state, level, pos, context);
			case X -> SHAPE_X;
			case Z -> SHAPE_Z;
		};
	}

	@Override
	protected VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return TrellisLoggable.isLogged(state) ? TrellisBlock.shape(state.getValue(TRELLIS).axis()) : super.getCollisionShape(state, level, pos, context);
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return !TrellisLoggable.isLogged(state) && super.isPathfindable(state, type);
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return TrellisLoggable.isLogged(state)
				? TrellisLoggable.withTrellisFrom(state, TrellisLoggable.trellisLeftBy(state).rotate(rotation))
				: state;
	}

	/** On farmland, or on a trellised tomato plant that hasn't reached full height. */
	@Override
	protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		final int below = TrellisLoggable.isLogged(state) ? plantsBelow(level, pos) : 0;
		return below == 0 ? super.canSurvive(state, level, pos) : below < MAX_HEIGHT && hasSufficientLight(level, pos);
	}

	private int plantsBelow(final BlockGetter level, final BlockPos pos) {
		int count = 0;
		while (count < MAX_HEIGHT) {
			final BlockState below = level.getBlockState(pos.below(count + 1));
			if (!below.is(this) || !TrellisLoggable.isLogged(below)) {
				break;
			}
			count++;
		}
		return count;
	}

	/** Losing its support would take the trellis along with the plant, so a trellised one goes in {@link #tick} instead. */
	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		if (TrellisLoggable.isLogged(state) && !state.canSurvive(level, pos)) {
			ticks.scheduleTick(pos, this, 1);
			return state;
		}
		final BlockState updated = super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		return updated.is(this) && directionToNeighbour.getAxis().isVertical() ? withPart(updated, level, pos) : updated;
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (TrellisLoggable.isLogged(state) && !state.canSurvive(level, pos)) {
			dropResources(state.setValue(TRELLIS, Trellis.NONE), level, pos);
			level.setBlockAndUpdate(pos, TrellisLoggable.trellisLeftBy(state));
		}
	}

	/** A player breaks only the plant. Anything else takes the trellis too, which the loot table then drops. */
	@Override
	public void destroy(final LevelAccessor level, final BlockPos pos, final BlockState state) {
		super.destroy(level, pos, state);
		if (TrellisLoggable.isLogged(state)) {
			level.setBlock(pos, TrellisLoggable.trellisLeftBy(state), 3);
		}
	}

	@Override
	public void playerDestroy(final ServerLevel level, final ServerPlayer player, final BlockPos pos, final BlockState state,
			final @Nullable BlockEntity blockEntity, final ItemStack destroyedWith) {
		super.playerDestroy(level, player, pos, state.setValue(TRELLIS, Trellis.NONE), blockEntity, destroyedWith);
	}

	/**
	 * Keeps the trellis when something swaps in a fresh state (bees grow crops through {@link #getStateForAge}, which knows
	 * nothing of it), and works out {@link #PART}. Flag 1 is needed: the outer setBlock skips its neighbour updates when
	 * the state has changed under it.
	 */
	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		super.onPlace(state, level, pos, oldState, movedByPiston);
		final BlockState kept = oldState.is(this) && !TrellisLoggable.isLogged(state) ? state.setValue(TRELLIS, oldState.getValue(TRELLIS)) : state;
		final BlockState fixed = withPart(kept, level, pos);
		if (fixed != state) {
			level.setBlock(pos, fixed, 3);
		}
	}

	private BlockState withPart(final BlockState state, final BlockGetter level, final BlockPos pos) {
		if (!TrellisLoggable.isLogged(state)) {
			return state.setValue(PART, Part.SINGLE);
		}
		final BlockState above = level.getBlockState(pos.above());
		final boolean continues = above.is(this) && TrellisLoggable.isLogged(above);
		final boolean climbed = plantsBelow(level, pos) > 0;
		return state.setValue(PART, continues ? climbed ? Part.MIDDLE : Part.BOTTOM : climbed ? Part.TOP : Part.SINGLE);
	}

	/** Still ticks once ripe on a trellis, so it can climb one stacked on later. */
	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return !isMaxAge(state) || TrellisLoggable.isLogged(state);
	}

	/** Vanilla's crop growth, but keeping the trellis, and with climbed plants growing as fast as their root. */
	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (level.getRawBrightness(pos, 0) < 9) {
			return;
		}
		if (canClimb(level, pos, state) && random.nextInt(CLIMB_CHANCE) == 0) {
			climb(level, pos);
		}
		if (!isMaxAge(state)) {
			final BlockPos root = TrellisLoggable.isLogged(state) ? pos.below(plantsBelow(level, pos)) : pos;
			if (random.nextInt((int) (25.0F / getGrowthSpeed(this, level, root)) + 1) == 0) {
				level.setBlock(pos, state.setValue(AGE, getAge(state) + 1), 2);
			}
		}
	}

	@Override
	public void growCrops(final Level level, final BlockPos pos, final BlockState state) {
		level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, getAge(state) + getBonemealAgeIncrease(level))), 2);
	}

	/** Half grown or more on a trellis, a bare trellis directly above, and not yet at full height. */
	private boolean canClimb(final LevelReader level, final BlockPos pos, final BlockState state) {
		return TrellisLoggable.isLogged(state) && getAge(state) >= 2 && level.getBlockState(pos.above()).is(ReticulaBlocks.TRELLIS)
				&& plantsBelow(level, pos) + 1 < MAX_HEIGHT;
	}

	private void climb(final ServerLevel level, final BlockPos pos) {
		level.setBlockAndUpdate(pos.above(), TrellisLoggable.withTrellisFrom(defaultBlockState(), level.getBlockState(pos.above())));
	}

	@Override
	public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
		return super.isValidBonemealTarget(level, pos, state, source) || canClimb(level, pos, state);
	}

	@Override
	public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
		if (isMaxAge(state)) {
			climb(level, pos);
		} else {
			super.performBonemeal(level, random, pos, state, source);
		}
	}

	private static boolean isTrellis(final ItemStack stack) {
		return stack.is(ReticulaItems.TRELLIS);
	}

	/** Lets a trellis go behind a ripe plant instead of picking it. */
	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		return isTrellis(stack) && !TrellisLoggable.isLogged(state) ? InteractionResult.PASS : super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!isMaxAge(state)) {
			return super.useWithoutItem(state, level, pos, player, hit);
		}

		popResource(level, pos, new ItemStack(ReticulaItems.TOMATO, 2 + level.getRandom().nextInt(2)));
		// Server only: the client's roll means nothing, and popResource spawns nothing there anyway.
		if (!level.isClientSide() && level.getRandom().nextFloat() < ROTTEN_CHANCE) {
			popResource(level, pos, new ItemStack(ReticulaItems.ROTTEN_TOMATO));
		}
		level.playSound(player, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
		final BlockState harvested = state.setValue(AGE, 2);
		level.setBlock(pos, harvested, 2);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	private enum Part implements StringRepresentable {
		SINGLE("single"),
		BOTTOM("bottom"),
		MIDDLE("middle"),
		TOP("top");

		private final String name;

		Part(final String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
