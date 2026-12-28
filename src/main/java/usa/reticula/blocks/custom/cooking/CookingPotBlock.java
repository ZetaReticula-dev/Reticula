package usa.reticula.blocks.custom.cooking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.particles.ReticulaParticles;
import usa.reticula.sounds.ReticulaSounds;

/**
 * A squat iron pot that simmers whatever is inside over a heat source under it (a lit stove, a campfire, lava...; see
 * {@link HeatSources}). Right-click opens {@link CookingPotMenu}, or pours in a held water bucket or bottle. Breaking it spills its contents. {@link #CONTENTS} and
 * {@link #LIT} only choose what shows in the opening; {@link CookingPotBlockEntity} keeps them up to date.
 */
public class CookingPotBlock extends BaseEntityBlock {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<Contents> CONTENTS = EnumProperty.create("contents", Contents.class);
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final double SURFACE = 10.0 / 16.0;
	private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 10.0, 14.0);

	public CookingPotBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CONTENTS, Contents.EMPTY).setValue(LIT, false));
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		final int servings = CookingPotBlockEntity.waterServings(stack);
		if (servings == 0 || !(level.getBlockEntity(pos) instanceof final CookingPotBlockEntity pot)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// The client doesn't know the water level, so a full pot opens here instead of letting the bucket pour onto the floor.
		if (!pot.addWater(servings)) {
			player.openMenu(pot);
			return InteractionResult.SUCCESS;
		}
		CookingPotBlockEntity.playPourSound(level, pos, stack);
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, CookingPotBlockEntity.emptied(stack)));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final CookingPotBlockEntity pot) {
			player.openMenu(pot);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
		if (!state.getValue(LIT) || state.getValue(CONTENTS) == Contents.EMPTY) {
			return;
		}
		// Broth already bubbles in its texture; vanilla's pop is water-blue, so it only suits the water.
		if (state.getValue(CONTENTS) == Contents.WATER) {
			level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.4, pos.getY() + SURFACE + 0.03, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.4, 0.0, 0.0, 0.0);
		}
		if (random.nextInt(3) == 0) {
			level.addParticle(ReticulaParticles.STEAM, pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.3, pos.getY() + SURFACE + 0.1, pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.3, 0.0, 0.02, 0.0);
		}
		// The clips are 3 s with soft ends, so at this rate they mostly overlap into one steady sound.
		if (random.nextInt(6) == 0) {
			final SoundEvent sound = state.getValue(CONTENTS) == Contents.WATER ? ReticulaSounds.COOKING_POT_BOIL : ReticulaSounds.COOKING_POT_SIMMER;
			level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, SoundSource.BLOCKS, 0.3F, 0.95F + random.nextFloat() * 0.1F, false);
		}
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
		builder.add(FACING, CONTENTS, LIT);
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new CookingPotBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		if (level instanceof final ServerLevel serverLevel) {
			return createTickerHelper(type, ReticulaBlockEntities.COOKING_POT, (innerLevel, pos, innerState, entity) -> CookingPotBlockEntity.serverTick(serverLevel, pos, innerState, entity));
		}
		return null;
	}

	public enum Contents implements StringRepresentable {
		EMPTY("empty"),
		WATER("water"),
		BROTH("broth");

		private final String name;

		Contents(final String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}
}
