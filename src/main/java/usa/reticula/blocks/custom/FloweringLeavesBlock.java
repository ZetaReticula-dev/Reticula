package usa.reticula.blocks.custom;

import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A leaf block that grows fruit through four stages - budding, flowering, fruiting, then grown - and is harvested
 * like a sweet berry bush: right-clicking it once grown pops a few of its fruit and drops it back to budding instead
 * of destroying the plant. Once grown it also has a chance each random tick to spawn a separate hanging fruit block
 * directly below it (see {@link HangingFruitBlock}), as an extra source of fruit independent of the right-click
 * harvest - breaking that hanging block doesn't affect this leaf's own age. Otherwise this behaves like any other
 * leaf block (decays away from logs, persists once player-placed, waterloggable) via the vanilla {@link LeavesBlock}
 * it extends.
 * <p>
 * The fruit item and the hanging fruit block are both supplied lazily rather than taken as plain values, so they can
 * point at anything - {@code Items.APPLE}, {@code ReticulaBlocks.HANGING_APPLE}, or a not-yet-registered field in a
 * mod's own class - without this class caring when that field is actually initialized.
 */
public class FloweringLeavesBlock extends LeavesBlock implements BonemealableBlock {
	public static final int BUDDING = 0;
	public static final int FLOWERING = 1;
	public static final int FRUITING = 2;
	public static final int GROWN = 3;
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	/** Default 1-in-N chance per random tick to age a stage, and to grow a hanging fruit once grown. */
	public static final int DEFAULT_GROWTH_ODDS = 5;
	private static final int MIN_BONEMEAL_AGE_INCREASE = 2;
	private static final int MAX_BONEMEAL_AGE_INCREASE = 5;

	private final Supplier<ItemLike> fruit;
	private final int minFruitDrops;
	private final int maxFruitDrops;
	private final Supplier<Block> hangingFruit;
	private final int growthOdds;
	private final int fruitOdds;

	public FloweringLeavesBlock(final Supplier<ItemLike> fruit, final int minFruitDrops, final int maxFruitDrops,
			final Supplier<Block> hangingFruit, final BlockBehaviour.Properties properties) {
		this(fruit, minFruitDrops, maxFruitDrops, hangingFruit, DEFAULT_GROWTH_ODDS, DEFAULT_GROWTH_ODDS, properties);
	}

	/**
	 * @param growthOdds 1-in-N chance per random tick to age one stage (budding to grown takes three)
	 * @param fruitOdds 1-in-N chance per random tick, once grown, to grow a hanging fruit below
	 */
	public FloweringLeavesBlock(final Supplier<ItemLike> fruit, final int minFruitDrops, final int maxFruitDrops,
			final Supplier<Block> hangingFruit, final int growthOdds, final int fruitOdds, final BlockBehaviour.Properties properties) {
		super(Optional.empty(), properties);
		this.fruit = fruit;
		this.minFruitDrops = minFruitDrops;
		this.maxFruitDrops = maxFruitDrops;
		this.hangingFruit = hangingFruit;
		this.growthOdds = growthOdds;
		this.fruitOdds = fruitOdds;
		this.registerDefaultState(this.defaultBlockState().setValue(AGE, BUDDING));
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		// LeavesBlock only random-ticks states on the verge of decaying, which a persistent (player-placed) leaf
		// never is - override so growth still ticks regardless of decay state.
		return true;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		super.randomTick(state, level, pos, random);

		BlockState current = level.getBlockState(pos);
		if (!current.is(this)) {
			return;
		}

		int age = current.getValue(AGE);
		if (age < GROWN) {
			if (random.nextInt(this.growthOdds) == 0) {
				level.setBlock(pos, current.setValue(AGE, age + 1), 2);
			}
			return;
		}

		// Its own odds (fruitOdds) - only rolls once the space below is actually free, so a leaf that already has an
		// unharvested apple hanging under it (or has another block down there) just skips the roll instead of
		// wasting it. Independent of the right-click harvest below - this can keep happening even right after a
		// right-click harvest resets AGE, since that reset doesn't touch whatever's already hanging below.
		BlockPos belowPos = pos.below();
		if (level.getBlockState(belowPos).isAir() && random.nextInt(this.fruitOdds) == 0) {
			level.setBlock(belowPos, this.hangingFruit.get().defaultBlockState(), 2);
		}
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (state.getValue(AGE) != GROWN) {
			return super.useWithoutItem(state, level, pos, player, hit);
		}

		int count = this.minFruitDrops + level.getRandom().nextInt(this.maxFruitDrops - this.minFruitDrops + 1);
		popResource(level, pos, new ItemStack(this.fruit.get(), count));
		level.playSound(player, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
		level.setBlock(pos, state.setValue(AGE, BUDDING), 2);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	@Override
	public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		return state.getValue(AGE) < GROWN;
	}

	@Override
	public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		return true;
	}

	@Override
	public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		// Same random jump-ahead vanilla crops use, capped at GROWN instead of a crop's getMaxAge().
		int age = Math.min(GROWN, state.getValue(AGE) + Mth.nextInt(random, MIN_BONEMEAL_AGE_INCREASE, MAX_BONEMEAL_AGE_INCREASE));
		level.setBlock(pos, state.setValue(AGE, age), 2);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(AGE);
	}
}
