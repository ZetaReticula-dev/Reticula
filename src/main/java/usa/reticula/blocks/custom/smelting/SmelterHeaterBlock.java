package usa.reticula.blocks.custom.smelting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;

/**
 * The bloomery's firebox, placed directly under its control block. It keeps the bloomery's fuel in its own
 * {@link SmelterHeaterBlockEntity}, so it opens and takes fuel even on its own; the control block shows that slot as
 * its fuel slot. {@link SmelterStructure} won't accept a bloomery without one. Facing, lit state, placement, rotation,
 * the ticker and the fire particles copy {@code AbstractFurnaceBlock}/{@code FurnaceBlock}.
 */
public class SmelterHeaterBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;

	private final SmelterTier tier;

	public SmelterHeaterBlock(final SmelterTier tier, final BlockBehaviour.Properties properties) {
		super(properties);
		this.tier = tier;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
	}

	public SmelterTier tier() {
		return this.tier;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final SmelterHeaterBlockEntity heater) {
			player.openMenu(heater);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new SmelterHeaterBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level instanceof ServerLevel ? createTickerHelper(type, ReticulaBlockEntities.SMELTER_HEATER, SmelterHeaterBlockEntity::serverTick) : null;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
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
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT);
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}
		if (random.nextDouble() < 0.1) {
			level.playLocalSound(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
		}
		final Direction facing = state.getValue(FACING);
		final double side = random.nextDouble() * 0.6 - 0.3;
		final double dx = facing.getAxis() == Direction.Axis.X ? facing.getStepX() * 0.52 : side;
		final double dz = facing.getAxis() == Direction.Axis.Z ? facing.getStepZ() * 0.52 : side;
		final double dy = random.nextDouble() * 6.0 / 16.0;
		level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + dx, pos.getY() + dy, pos.getZ() + 0.5 + dz, 0.0, 0.0, 0.0);
		level.addParticle(ParticleTypes.FLAME, pos.getX() + 0.5 + dx, pos.getY() + dy, pos.getZ() + 0.5 + dz, 0.0, 0.0, 0.0);
	}
}
