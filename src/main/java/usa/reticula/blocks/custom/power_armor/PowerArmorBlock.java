package usa.reticula.blocks.custom.power_armor;

import usa.reticula.blocks.custom.power.BatteryBlock;
import usa.reticula.blocks.custom.power.PowerPart;
import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;


/**
 * Power armor that nobody is wearing. It's two blocks high, and opens at the back. The lower half holds the power and draws both.
 * Open, it's hollow, so that you can walk in from behind; {@link PowerArmor} notices when you're inside.
 */
public final class PowerArmorBlock extends BaseEntityBlock implements PowerPart {
	/** Which way the visor looks, and so which way you'll look once you're in it. */
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	/** Long enough for everyone to see it closed first, or their games would have nothing to open. */
	private static final int TICKS_BEFORE_OPENING = 2;
	private static final int DUST_PER_BLOCK = 9;

	private static final VoxelShape CLOSED_LOWER = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
	private static final VoxelShape CLOSED_UPPER = Block.box(1.0, 0.0, 1.0, 15.0, 15.5, 15.0);
	/** Facing north. A player is 9.6 wide, which leaves a little room to walk in without lining up perfectly. */
	private static final Map<Direction, VoxelShape> OPEN_LOWER = Shapes.rotateHorizontal(hollow(16.0));
	private static final Map<Direction, VoxelShape> OPEN_UPPER = Shapes.rotateHorizontal(Shapes.or(hollow(15.5), Block.box(1.0, 14.5, 1.0, 15.0, 15.5, 13.0)));

	private final PowerSuit suit;

	public PowerArmorBlock(final Properties properties, final PowerSuit suit) {
		super(properties);
		this.suit = suit;
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(OPEN, false));
	}

	public PowerSuit suit() {
		return this.suit;
	}

	private static VoxelShape hollow(final double height) {
		return Shapes.or(Block.box(1.0, 0.0, 1.0, 15.0, height, 3.0), Block.box(1.0, 0.0, 3.0, 2.0, height, 13.0), Block.box(14.0, 0.0, 3.0, 15.0, height, 13.0));
	}

	public static boolean isOpen(final BlockState state) {
		return state.getBlock() instanceof PowerArmorBlock && state.getValue(OPEN);
	}

	public static BlockPos lower(final BlockPos pos, final BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
	}

	@Override
	public boolean passesPower() {
		return false;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, OPEN);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new PowerArmorBlockEntity(pos, state) : null;
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return createTickerHelper(type, ReticulaBlockEntities.COPPER_POWER_ARMOR,
				level.isClientSide() ? (in, pos, now, armor) -> armor.clientTick(now) : (in, pos, now, armor) -> armor.serverTick((ServerLevel) in, pos));
	}

	/** Its moving parts are drawn by a renderer, not as part of the terrain. */
	@Override
	protected RenderShape getRenderShape(final BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		final boolean lower = state.getValue(HALF) == DoubleBlockHalf.LOWER;
		if (state.getValue(OPEN)) {
			return (lower ? OPEN_LOWER : OPEN_UPPER).get(state.getValue(FACING));
		}
		return lower ? CLOSED_LOWER : CLOSED_UPPER;
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	/** Looks the way the player does, like the pilot seat, so its back is towards whoever puts it down. */
	@Override
	public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockPos above = context.getClickedPos().above();
		if (context.getLevel().isOutsideBuildHeight(above) || !context.getLevel().getBlockState(above).canBeReplaced(context)) {
			return null;
		}
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
	}

	/** Losing one half breaks the other. Both always agree on whether it's open. */
	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction direction, final BlockPos neighbourPos, final BlockState neighbour, final RandomSource random) {
		final DoubleBlockHalf half = state.getValue(HALF);
		if (direction != (half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN)) {
			return state;
		}
		return neighbour.is(this) && neighbour.getValue(HALF) != half ? neighbour.setValue(HALF, half) : Blocks.AIR.defaultBlockState();
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			// Taken away first, or it would drop the armor when it notices that this half is gone.
			level.setBlock(pos.below(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		final int power = stack.is(Items.REDSTONE) ? BatteryBlock.POWER_PER_REDSTONE
				: stack.is(Items.REDSTONE_BLOCK) ? BatteryBlock.POWER_PER_REDSTONE * DUST_PER_BLOCK : 0;
		if (power == 0 || !(level.getBlockEntity(lower(pos, state)) instanceof PowerArmorBlockEntity armor)) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		// Only takes what fits, as a battery does.
		if (armor.power() + power <= this.suit.capacity()) {
			armor.add(power);
			stack.consume(1, player);
			level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 0.5F, 1.5F);
		}
		player.sendOverlayMessage(PowerArmor.reading((int) armor.power(), this.suit));
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel) {
			final BlockPos lower = lower(pos, state);
			if (state.getValue(OPEN) && PowerArmor.isInside(player, lower)) {
				if (serverLevel.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor && !armor.isOpening()) {
					PowerArmor.enter(player, serverLevel, lower);
				}
				return InteractionResult.SUCCESS;
			}
			setOpen(serverLevel, lower, !state.getValue(OPEN));
			if (level.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor) {
				player.sendOverlayMessage(state.getValue(OPEN) ? PowerArmor.reading((int) armor.power(), this.suit)
						: Component.translatable("message.reticula.power_armor.walk_in", (int) armor.power(), this.suit.capacity()));
			}
		}
		return InteractionResult.SUCCESS;
	}

	static void setOpen(final ServerLevel level, final BlockPos lower, final boolean open) {
		final BlockState state = level.getBlockState(lower);
		if (state.getBlock() instanceof PowerArmorBlock && state.getValue(OPEN) != open) {
			// The upper half copies it from this one.
			level.setBlock(lower, state.setValue(OPEN, open), Block.UPDATE_ALL);
			if (level.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor) {
				armor.setOpening(open);
			}
			if (open) {
				PowerArmor.playWheel(level, lower);
			} else {
				PowerArmor.playPanels(level, lower, false);
			}
		}
	}

	/** Puts armor down around someone, closed, and opens it for them. */
	static void placeAround(final ServerLevel level, final BlockPos lower, final BlockState state, final int power) {
		level.setBlock(lower, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		level.setBlock(lower.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
		level.updateNeighborsAt(lower, state.getBlock());
		if (level.getBlockEntity(lower) instanceof PowerArmorBlockEntity armor) {
			armor.add(power);
		}
		level.scheduleTick(lower, state.getBlock(), TICKS_BEFORE_OPENING);
	}

	@Override
	protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
		if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
			setOpen(level, pos, true);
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
}
