package usa.reticula.blocks.custom.motion;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.custom.power.Surroundings;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

import usa.reticula.blocks.custom.power.Drive;

/**
 * The hub of a windmill. Sails are put on it four at a time, one for each arm, and each four make the arms a block longer. They aren't blocks
 * then, but they need the room.
 */
public final class WindmillBlock extends MotionMachineBlock {
	public static final int MOST_SAILS = 5;
	/** How long each arm is. */
	public static final IntegerProperty SAILS = IntegerProperty.create("sails", 0, MOST_SAILS);
	public static final double BEST_SPEED = Drive.FULL_SPEED / 9.0;
	private static final int ARMS = 4;
	/** In kW, by the length of its arms, in a good wind. */
	private static final double[] POWER = {0.0, 2.0, 5.0, 9.0, 14.0, 20.0};

	private static final double WIND_AT_SEA = 0.6;
	private static final double WIND_HIGH_UP = 1.0;
	private static final double SEA = 64.0;
	private static final double HIGH_UP = 192.0;
	private static final double IN_RAIN = 1.2;
	private static final double IN_STORMS = 1.5;

	public WindmillBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(SAILS, 0).setValue(TURNING, false));
	}

	@Override
	public Push push(final BlockState state) {
		return new Push(POWER[state.getValue(SAILS)], BEST_SPEED);
	}

	@Override
	public double inertia() {
		return 500.0;
	}

	@Override
	public double drag() {
		return 1.0;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SAILS, TURNING);
	}

	/** What's in the way of its sails, or null if nothing is. */
	public static @Nullable BlockPos inTheWay(final BlockState state, final Level level, final BlockPos pos) {
		final int length = state.getValue(SAILS);
		final Direction.Axis axis = state.getValue(FACING).getAxis();
		// They turn, so it's a circle.
		final double reach = (length + 0.5) * (length + 0.5);
		for (int a = -length; a <= length; a++) {
			for (int b = -length; b <= length; b++) {
				final BlockPos at = switch (axis) {
					case X -> pos.offset(0, a, b);
					case Y -> pos.offset(a, 0, b);
					case Z -> pos.offset(a, b, 0);
				};
				if ((a != 0 || b != 0) && a * a + b * b <= reach && level.isLoaded(at) && !level.getBlockState(at).canBeReplaced()) {
					return at;
				}
			}
		}
		return null;
	}

	/** How hard the wind blows here, where 1 is a good wind. There's none to catch on a ship that's flying, or it would push itself along. */
	public static double wind(final ServerLevel level, final BlockPos pos) {
		if (Surroundings.get().isMoving(level) || !level.dimensionType().hasSkyLight()) {
			return 0.0;
		}
		final double height = Math.clamp((pos.getY() - SEA) / (HIGH_UP - SEA), 0.0, 1.0);
		final double weather = level.isThundering() ? IN_STORMS : level.isRaining() ? IN_RAIN : 1.0;
		return (WIND_AT_SEA + (WIND_HIGH_UP - WIND_AT_SEA) * height) * weather * Math.min(1.0, Surroundings.get().airAt(level, pos));
	}

	@Override
	public void look(final BlockState state, final ServerLevel level, final BlockPos pos) {
		final boolean works = state.getValue(SAILS) > 0 && inTheWay(state, level, pos) == null;
		ShaftNets.of(level).push(pos, works ? wind(level, pos) : 0.0, MotionBlockEntity.TICKS_BETWEEN_LOOKS + 5);
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		if (state.getValue(SAILS) == 0) {
			return Turning.text("no_sails");
		}
		if (wind(level, pos) <= 0.0) {
			return Turning.text("no_wind");
		}
		final BlockPos inTheWay = inTheWay(state, level, pos);
		return inTheWay == null ? Turning.work(ShaftNets.of(level).read(pos), "makes") : Turning.text("in_the_way", inTheWay.toShortString());
	}

	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (!stack.is(ReticulaBlocks.SAIL.asItem())) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}
		if (state.getValue(SAILS) == MOST_SAILS) {
			player.sendOverlayMessage(Turning.text("enough_sails"));
		} else if (stack.getCount() < ARMS && !player.hasInfiniteMaterials()) {
			player.sendOverlayMessage(Turning.text("four_sails", ARMS));
		} else {
			stack.consume(ARMS, player);
			level.setBlock(pos, state.setValue(SAILS, state.getValue(SAILS) + 1), Block.UPDATE_ALL);
			level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 0.9F);
		}
		return InteractionResult.SUCCESS;
	}
}
