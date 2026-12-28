package usa.reticula.blocks.custom;

import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A two-block-tall farmland crop, copied from vanilla's {@code PitcherCropBlock} with six ages instead of five: ages
 * 0-2 are a single block, and from age 3 the plant grows an upper half. Only the lower half random-ticks and carries
 * the loot table, same as the pitcher crop. Unlike the pitcher crop it stays a crop when mature, harvested by breaking.
 */
public class HempCropBlock extends DoublePlantBlock implements BonemealableBlock {
	public static final int MAX_AGE = 5;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_5;
	public static final EnumProperty<DoubleBlockHalf> HALF = DoublePlantBlock.HALF;
	private static final int DOUBLE_PLANT_AGE = 3;
	private static final VoxelShape SHAPE_SPROUT = Block.column(6.0, -1.0, 3.0);
	private static final VoxelShape SHAPE_CROP = Block.column(10.0, -1.0, 5.0);
	private final Function<BlockState, VoxelShape> shapes = this.makeShapes();

	public HempCropBlock(final BlockBehaviour.Properties properties) {
		super(properties);
	}

	private Function<BlockState, VoxelShape> makeShapes() {
		final int[] plantHeights = new int[]{4, 9, 17, 23, 29, 32};
		return this.getShapeForEachState(state -> {
			final int height = plantHeights[state.getValue(AGE)];
			final int width = state.getValue(AGE) == 0 ? 6 : 10;

			return switch (state.getValue(HALF)) {
				case LOWER -> Block.column(width, -1.0, Math.min(16, -1 + height));
				case UPPER -> Block.column(width, 0.0, Math.max(1, -1 + height - 16));
			};
		});
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState();
	}

	@Override
	public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shapes.apply(state);
	}

	@Override
	public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
			return state.getValue(AGE) == 0 ? SHAPE_SPROUT : SHAPE_CROP;
		}
		return Shapes.empty();
	}

	@Override
	public BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		if (isDouble(state.getValue(AGE))) {
			return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
		}
		return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
	}

	@Override
	public boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
		return this.isLower(state) && !hasSufficientLight(level, pos) ? false : super.canSurvive(state, level, pos);
	}

	@Override
	protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return state.is(BlockTags.SUPPORTS_CROPS);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE);
		super.createBlockStateDefinition(builder);
	}

	@Override
	public void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity,
			final InsideBlockEffectApplier effectApplier, final boolean isPrecise) {
		if (level instanceof final ServerLevel serverLevel && entity instanceof Ravager && serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
			serverLevel.destroyBlock(pos, true, entity);
		}
	}

	@Override
	public boolean canBeReplaced(final BlockState state, final BlockPlaceContext context) {
		return false;
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack itemStack) {
	}

	@Override
	public boolean isRandomlyTicking(final BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER && !isMaxAge(state);
	}

	@Override
	public void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		final float growthSpeed = this.getGrowthSpeed(level, pos);
		if (random.nextInt((int) (25.0F / growthSpeed) + 1) == 0) {
			this.grow(level, state, pos, 1);
		}
	}

	private void grow(final ServerLevel level, final BlockState lowerState, final BlockPos lowerPos, final int increase) {
		final int updatedAge = Math.min(lowerState.getValue(AGE) + increase, MAX_AGE);
		if (this.canGrow(level, lowerPos, lowerState, updatedAge)) {
			final BlockState newLowerState = lowerState.setValue(AGE, updatedAge);
			level.setBlock(lowerPos, newLowerState, 2);
			if (isDouble(updatedAge)) {
				level.setBlockAndUpdate(lowerPos.above(), newLowerState.setValue(HALF, DoubleBlockHalf.UPPER));
			}
		}
	}

	private boolean canGrowInto(final LevelReader level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.isAir() || state.is(this);
	}

	private boolean isLower(final BlockState state) {
		return state.is(this) && state.getValue(HALF) == DoubleBlockHalf.LOWER;
	}

	private static boolean isDouble(final int age) {
		return age >= DOUBLE_PLANT_AGE;
	}

	private static boolean isMaxAge(final BlockState state) {
		return state.getValue(AGE) >= MAX_AGE;
	}

	private boolean canGrow(final LevelReader level, final BlockPos lowerPos, final BlockState lowerState, final int newAge) {
		return !isMaxAge(lowerState)
				&& hasSufficientLight(level, lowerPos)
				&& level.isInsideBuildHeight(lowerPos.above())
				&& (!isDouble(newAge) || this.canGrowInto(level, lowerPos.above()));
	}

	private @Nullable PosAndState getLowerHalf(final LevelReader level, final BlockPos pos, final BlockState state) {
		if (this.isLower(state)) {
			return new PosAndState(pos, state);
		}
		final BlockPos lowerPos = pos.below();
		final BlockState lowerState = level.getBlockState(lowerPos);
		return this.isLower(lowerState) ? new PosAndState(lowerPos, lowerState) : null;
	}

	@Override
	public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource source) {
		final PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
		return lowerHalf != null && this.canGrow(level, lowerHalf.pos, lowerHalf.state, lowerHalf.state.getValue(AGE) + 1);
	}

	@Override
	public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource source) {
		final PosAndState lowerHalf = this.getLowerHalf(level, pos, state);
		if (lowerHalf != null) {
			this.grow(level, lowerHalf.state, lowerHalf.pos, 1);
		}
	}

	// Copied from CropBlock.hasSufficientLight, which is protected static there and so not reachable from a DoublePlantBlock.
	private static boolean hasSufficientLight(final LevelReader level, final BlockPos pos) {
		return level.getRawBrightness(pos, 0) >= 8;
	}

	// Copied from CropBlock.getGrowthSpeed for the same reason: farmland (wetter is faster) speeds growth,
	// and crowding the same crop on both axes or diagonally halves it.
	private float getGrowthSpeed(final BlockGetter level, final BlockPos pos) {
		float speed = 1.0F;
		final BlockPos below = pos.below();

		for (int xx = -1; xx <= 1; xx++) {
			for (int zz = -1; zz <= 1; zz++) {
				float blockSpeed = 0.0F;
				final BlockState blockState = level.getBlockState(below.offset(xx, 0, zz));
				if (blockState.is(BlockTags.GROWS_CROPS)) {
					blockSpeed = 1.0F;
					if (blockState.getValueOrElse(FarmlandBlock.MOISTURE, 0) > 0) {
						blockSpeed = 3.0F;
					}
				}
				if (xx != 0 || zz != 0) {
					blockSpeed /= 4.0F;
				}
				speed += blockSpeed;
			}
		}

		final BlockPos north = pos.north();
		final BlockPos south = pos.south();
		final BlockPos west = pos.west();
		final BlockPos east = pos.east();
		final boolean horizontal = level.getBlockState(west).is(this) || level.getBlockState(east).is(this);
		final boolean vertical = level.getBlockState(north).is(this) || level.getBlockState(south).is(this);
		if (horizontal && vertical) {
			speed /= 2.0F;
		} else {
			final boolean diagonal = level.getBlockState(west.north()).is(this)
					|| level.getBlockState(east.north()).is(this)
					|| level.getBlockState(east.south()).is(this)
					|| level.getBlockState(west.south()).is(this);
			if (diagonal) {
				speed /= 2.0F;
			}
		}

		return speed;
	}

	private record PosAndState(BlockPos pos, BlockState state) {
	}
}
