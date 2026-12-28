package usa.reticula.blocks.custom.fluid_tank;

import usa.reticula.blocks.custom.pipes.FluidPart;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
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
import net.minecraft.world.phys.BlockHitResult;

import org.jspecify.annotations.Nullable;

import usa.reticula.blocks.ReticulaBlockEntities;
import usa.reticula.items.custom.BuilderWrenchItem;

/**
 * One block of a Create-style fluid tank: neighbouring tanks join into one square tank up to
 * {@link FluidTankBlockEntity#MAX_WIDTH} wide and {@link FluidTankBlockEntity#MAX_HEIGHT} tall. The six direction
 * properties say which sides are joined to the same tank, so the blockstate alone picks the connected-looking model;
 * {@link FluidTankBlockEntity} works them out and sets them. The Builder's Wrench opens and closes the windows.
 *
 * <p>Unlike Create's, buckets work in survival: there are no pipes here to fill a tank with.
 */
public class FluidTankBlock extends BaseEntityBlock implements FluidPart {
	@Override
	public boolean passesFluid(final BlockState state) {
		return true;
	}

	public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
	public static final BooleanProperty EAST = BlockStateProperties.EAST;
	public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
	public static final BooleanProperty WEST = BlockStateProperties.WEST;
	public static final BooleanProperty UP = BlockStateProperties.UP;
	public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
	public static final BooleanProperty WINDOW = BooleanProperty.create("window");
	/** In a 3-wide tank. Its corners join on the same sides as a 2-wide one's but show a piece of a bigger lid. */
	public static final BooleanProperty WIDE = BooleanProperty.create("wide");
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	/** Create dims a fluid's light by 1.2 behind the glass; lava's 15 comes out as this. */
	public static final int LIT_LIGHT = 12;
	private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000;

	public FluidTankBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
				.setValue(WEST, false).setValue(UP, false).setValue(DOWN, false).setValue(WINDOW, true).setValue(WIDE, false).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, WINDOW, WIDE, LIT);
	}

	/** For commands, structures and the like. A player's tank joins right away, in {@link #setPlacedBy}. */
	@Override
	protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
		if (!oldState.is(this)) {
			level.scheduleTick(pos, this, 1);
		}
	}

	/** Runs on the client as well, so the new block looks joined from the first frame. */
	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (level.getBlockEntity(pos) instanceof final FluidTankBlockEntity tank) {
			tank.connect();
		}
	}

	/** The server does this for every way of breaking in {@code preRemoveSideEffects}, which the client doesn't call. */
	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (level.isClientSide() && level.getBlockEntity(pos) instanceof final FluidTankBlockEntity tank) {
			tank.leave();
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (level.getBlockEntity(pos) instanceof final FluidTankBlockEntity tank) {
			tank.connect();
		}
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hitResult) {
		if (stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (!(level.getBlockEntity(pos) instanceof final FluidTankBlockEntity part)) {
			return InteractionResult.PASS;
		}
		final FluidTankBlockEntity tank = part.controller();
		if (stack.getItem() instanceof BuilderWrenchItem) {
			if (!player.mayBuild()) {
				return InteractionResult.PASS;
			}
			if (!level.isClientSide()) {
				tank.toggleWindows();
			}
			return InteractionResult.SUCCESS;
		}
		final Storage<FluidVariant> held = ContainerItemContext.forPlayerInteraction(player, hand).find(FluidStorage.ITEM);
		if (held == null) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			exchange(level, pos, tank.fluidStorage(), held);
		}
		// Even when nothing moved: a full tank shouldn't make the bucket empty itself against the tank's side.
		return InteractionResult.SUCCESS;
	}

	/**
	 * Fills the held item from the tank, or failing that the tank from the item. Fabric's own
	 * {@code FluidStorageUtil.interactWithFluidStorage} does the same but expects to run on the client too, where the
	 * tank's contents may be behind the server's.
	 */
	private static void exchange(final Level level, final BlockPos pos, final SingleFluidStorage tank, final Storage<FluidVariant> held) {
		final FluidVariant before = tank.getResource();
		if (StorageUtil.move(tank, held, variant -> true, Long.MAX_VALUE, null) > 0) {
			playSound(level, pos, FluidVariantAttributes.getFillSound(before));
		} else if (StorageUtil.move(held, tank, variant -> true, Long.MAX_VALUE, null) > 0) {
			playSound(level, pos, FluidVariantAttributes.getEmptySound(tank.getResource()));
		}
	}

	private static void playSound(final Level level, final BlockPos pos, final SoundEvent sound) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof final FluidTankBlockEntity part) {
			final SingleFluidStorage tank = part.controller().fluidStorage();
			player.sendOverlayMessage(contentsText(tank.getResource(), tank.getAmount(), tank.getCapacity()));
		}
		return InteractionResult.SUCCESS;
	}

	/** Amounts in droplets, shown in mB. */
	static MutableComponent contentsText(final FluidVariant fluid, final long amount, final long capacity) {
		return fluid.isBlank()
				? Component.translatable("block.reticula.copper_fluid_tank.empty", capacity / DROPLETS_PER_MB)
				: Component.translatable("block.reticula.copper_fluid_tank.contents", FluidVariantAttributes.getName(fluid),
						amount / DROPLETS_PER_MB, capacity / DROPLETS_PER_MB);
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return level.getBlockEntity(pos) instanceof final FluidTankBlockEntity part ? part.controller().signal() : 0;
	}

	/**
	 * This and {@link #propagatesSkylightDown} are glass's: a full cube counts as solid for corner shading, so without them
	 * the blocks of a tank would shade each other's insides almost black.
	 */
	@Override
	protected float getShadeBrightness(final BlockState state, final BlockGetter level, final BlockPos pos) {
		return 1.0F;
	}

	@Override
	protected boolean propagatesSkylightDown(final BlockState state) {
		return true;
	}

	/** The links between the blocks are mended after loading, see {@link FluidTankBlockEntity#checkAfterLoad}. */
	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		BlockState rotated = state;
		for (final Direction direction : Direction.Plane.HORIZONTAL) {
			rotated = rotated.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(rotation.rotate(direction)), state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction)));
		}
		return rotated;
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		BlockState mirrored = state;
		for (final Direction direction : Direction.Plane.HORIZONTAL) {
			mirrored = mirrored.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(mirror.mirror(direction)), state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction)));
		}
		return mirrored;
	}

	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new FluidTankBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return level.isClientSide() ? createTickerHelper(type, ReticulaBlockEntities.FLUID_TANK, FluidTankBlockEntity::clientTick) : null;
	}
}
