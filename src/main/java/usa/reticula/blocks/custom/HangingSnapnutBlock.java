package usa.reticula.blocks.custom;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A snapnut hanging under snapnut leaves. Its item plants it there as a bud (it's a plain block item, like cocoa beans), it
 * ripens over {@link #AGE}, and right-clicking a ripe one picks the nut and leaves a new bud, so a branch keeps bearing.
 * Every colour is its own block; the unripe stages look the same. A living thing brushing past a ripe nut makes it pop open,
 * and it snaps shut again once left alone. That is only for show: it never hurts and can be picked either way.
 */
public class HangingSnapnutBlock extends HangingFruitBlock implements BonemealableBlock {
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final int RIPE = 3;
	/** 1 in this many random ticks ages it a stage: about 7 minutes each, so 20 from bud to ripe at the default tick speed. */
	private static final int GROWTH_ODDS = 6;
	private static final int OPEN_TICKS = 60;
	private static final VoxelShape[] SHAPES = {
			Block.column(5.0, 9.0, 16.0), Block.column(6.0, 7.0, 16.0), Block.column(7.0, 5.0, 16.0), Block.column(8.0, 4.0, 16.0)
	};
	private static final VoxelShape OPEN_SHAPE = Block.column(8.0, 2.0, 16.0);

	public HangingSnapnutBlock(final Supplier<Block> leaves, final BlockBehaviour.Properties properties) {
		super(leaves, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(AGE, 0).setValue(OPEN, false));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return state.getValue(OPEN) ? OPEN_SHAPE : SHAPES[state.getValue(AGE)];
	}

	@Override
	protected boolean isRandomlyTicking(final BlockState state) {
		return state.getValue(AGE) < RIPE;
	}

	@Override
	protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (random.nextInt(GROWTH_ODDS) == 0) {
			level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (state.getValue(AGE) < RIPE) {
			return super.useWithoutItem(state, level, pos, player, hit);
		}
		popResource(level, pos, new ItemStack(this));
		level.playSound(player, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, 0.8F + level.getRandom().nextFloat() * 0.4F);
		level.setBlock(pos, this.defaultBlockState(), Block.UPDATE_CLIENTS);
		level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
		return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
	}

	@Override
	protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier,
			final boolean isPrecise) {
		if (level instanceof final ServerLevel serverLevel && entity instanceof LivingEntity && state.getValue(AGE) == RIPE && !state.getValue(OPEN)
				&& entity.getBoundingBox().intersects(nutBox(state, level, pos))) {
			serverLevel.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_CLIENTS);
			serverLevel.playSound(null, pos, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, SoundSource.BLOCKS, 0.6F, 1.4F);
			serverLevel.scheduleTick(pos, this, OPEN_TICKS);
		}
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (!state.getValue(OPEN)) {
			return;
		}
		if (!level.getEntitiesOfClass(LivingEntity.class, nutBox(state, level, pos)).isEmpty()) {
			level.scheduleTick(pos, this, OPEN_TICKS);
			return;
		}
		level.setBlock(pos, state.setValue(OPEN, false), Block.UPDATE_CLIENTS);
		level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.4F, 1.8F);
	}

	private static AABB nutBox(final BlockState state, final Level level, final BlockPos pos) {
		return state.getShape(level, pos).bounds().move(pos);
	}

	@Override
	public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		return state.getValue(AGE) < RIPE;
	}

	@Override
	public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		return true;
	}

	@Override
	public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state, final BonemealSource bonemealSource) {
		level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), Block.UPDATE_CLIENTS);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(AGE, OPEN);
	}
}
