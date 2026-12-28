package usa.reticula.blocks.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import usa.reticula.entities.ReticulaEntities;

/**
 * Copied from {@link CarvedPumpkinBlock}'s facing and snow golem building, building the three snowmen instead: the
 * head on two snow blocks makes a snowman, on a snow block over packed ice a frozen snowman, and on a snow block over
 * blue ice a blue ice snowman - matching each snowman's skin. Not a {@code CarvedPumpkinBlock} subclass, so vanilla's
 * golem patterns and pumpkin dispenser behavior never treat it as a pumpkin.
 */
public class SnowmanHeadBlock extends HorizontalDirectionalBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

	private @Nullable BlockPattern snowmanFull;
	private @Nullable BlockPattern frozenSnowmanFull;
	private @Nullable BlockPattern blueIceSnowmanFull;

	public SnowmanHeadBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		if (!oldState.is(state.getBlock())) {
			this.trySpawnSnowman(level, pos);
		}
	}

	private void trySpawnSnowman(final Level level, final BlockPos topPos) {
		if (this.trySpawn(level, topPos, this.getOrCreateSnowmanFull(), ReticulaEntities.SNOWMAN)) {
			return;
		}
		if (this.trySpawn(level, topPos, this.getOrCreateFrozenSnowmanFull(), ReticulaEntities.FROZEN_SNOWMAN)) {
			return;
		}
		this.trySpawn(level, topPos, this.getOrCreateBlueIceSnowmanFull(), ReticulaEntities.BLUE_ICE_SNOWMAN);
	}

	private boolean trySpawn(final Level level, final BlockPos topPos, final BlockPattern pattern, final EntityType<? extends Entity> type) {
		final BlockPattern.BlockPatternMatch match = pattern.find(level, topPos);
		if (match == null) {
			return false;
		}

		final Entity snowman = type.create(level, EntitySpawnReason.TRIGGERED);
		if (snowman == null) {
			return false;
		}

		spawnSnowmanInWorld(level, match, snowman, match.getBlock(0, 2, 0).getPos());
		return true;
	}

	/**
	 * Copy of {@code CarvedPumpkinBlock.spawnGolemInWorld}, which is private.
	 */
	private static void spawnSnowmanInWorld(final Level level, final BlockPattern.BlockPatternMatch match, final Entity snowman, final BlockPos spawnPos) {
		CarvedPumpkinBlock.clearPatternBlocks(level, match);
		snowman.snapTo(spawnPos.getX() + 0.5, spawnPos.getY() + 0.05, spawnPos.getZ() + 0.5, 0.0F, 0.0F);
		level.addFreshEntity(snowman);

		for (final ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, snowman.getBoundingBox().inflate(5.0))) {
			CriteriaTriggers.SUMMONED_ENTITY.trigger(player, snowman);
		}

		CarvedPumpkinBlock.updatePatternBlocks(level, match);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	private BlockPattern getOrCreateSnowmanFull() {
		if (this.snowmanFull == null) {
			this.snowmanFull = createPattern(Blocks.SNOW_BLOCK);
		}
		return this.snowmanFull;
	}

	private BlockPattern getOrCreateFrozenSnowmanFull() {
		if (this.frozenSnowmanFull == null) {
			this.frozenSnowmanFull = createPattern(Blocks.PACKED_ICE);
		}
		return this.frozenSnowmanFull;
	}

	private BlockPattern getOrCreateBlueIceSnowmanFull() {
		if (this.blueIceSnowmanFull == null) {
			this.blueIceSnowmanFull = createPattern(Blocks.BLUE_ICE);
		}
		return this.blueIceSnowmanFull;
	}

	/**
	 * Vanilla's snow golem pattern - head over two blocks in a column - with the bottom block swappable.
	 */
	private BlockPattern createPattern(final Block bottom) {
		return BlockPatternBuilder.start()
				.aisle("^", "#", "_")
				.where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(this)))
				.where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK)))
				.where('_', BlockInWorld.hasState(BlockStatePredicate.forBlock(bottom)))
				.build();
	}
}
