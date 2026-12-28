package usa.reticula.blocks.custom.termites;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * One block of a termite mound. {@link #LIVE} means termites occupy it: only the colony sets it (worldgen or growth) and
 * it clears when the nest is gone. Those blocks show crawling termites and swarm when broken, while player-placed ones
 * are plain building blocks. {@link #LAYER} counts mound blocks underneath, so the burrows thin out going up.
 */
public class TermiteMoundBlock extends Block {
	public static final BooleanProperty LIVE = BooleanProperty.create("live");
	public static final IntegerProperty LAYER = IntegerProperty.create("layer", 0, 2);

	public TermiteMoundBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIVE, false).setValue(LAYER, 0));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIVE, LAYER);
	}

	/** The state a mound block should have when it stands on {@code below}. */
	public static BlockState on(final BlockState mound, final BlockState below) {
		return mound.setValue(LAYER, below.is(mound.getBlock()) ? Math.min(below.getValue(LAYER) + 1, 2) : 0);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return on(this.defaultBlockState(), context.getLevel().getBlockState(context.getClickedPos().below()));
	}

	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
		return directionToNeighbour == Direction.DOWN
				? on(state, neighbourState)
				: super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (state.getValue(LIVE) && level instanceof ServerLevel serverLevel && !player.isCreative()) {
			TermiteNestBlock.disturbNear(serverLevel, pos);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (state.getValue(LIVE)) {
			crawl(state, level, pos, random);
		}
	}

	/** Crumbs falling off one side, with an occasional quiet ticking. */
	static void crawl(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (random.nextInt(4) == 0) {
			final Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			final double along = random.nextDouble() * 0.6 - 0.3;
			level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, state),
					pos.getX() + 0.5 + side.getStepX() * 0.52 + side.getStepZ() * along, pos.getY() + random.nextDouble(),
					pos.getZ() + 0.5 + side.getStepZ() * 0.52 + side.getStepX() * along, 0.0, 0.0, 0.0);
		}
		if (random.nextInt(40) == 0) {
			level.playLocalSound(pos, SoundEvents.SILVERFISH_STEP, SoundSource.BLOCKS, 0.15F, 1.4F + random.nextFloat() * 0.4F, false);
		}
	}
}
