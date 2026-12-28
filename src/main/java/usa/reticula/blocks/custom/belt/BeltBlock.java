package usa.reticula.blocks.custom.belt;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.blocks.ReticulaBlockEntities;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.custom.motion.MotionPart;
import usa.reticula.blocks.custom.motion.Turning;

/**
 * A piece of a belt. {@link BeltItem} lays a whole one between two shafts, and it comes apart as a whole too. A shaft on the side of any piece turns
 * all of them. The first piece has everything that lies on the belt, see {@link BeltBlockEntity}.
 */
public final class BeltBlock extends Block implements MotionPart, EntityBlock, WorldlyContainerHolder {
	/** The most pieces a belt can have. */
	public static final int LONGEST = 16;
	/** Where it goes. */
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<Slope> SLOPE = EnumProperty.create("slope", Slope.class);
	public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
	/** Which picture of a moving belt it shows, see {@link BeltSpeed#look}. It's part of the block so that belts move on flying ships too. */
	public static final IntegerProperty SPEED = IntegerProperty.create("speed", 0, BeltSpeed.LOOKS - 1);
	/** How high a flat belt's surface is, in blocks. */
	public static final double SURFACE = 0.75;
	/** The same on a slope, above the line through the middles of its pieces. */
	private static final double SLOPE_SURFACE = 0.25 * Math.sqrt(2.0);

	private static final int QUIETLY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	/** The steps of a slope, in pixels. Low enough to walk up. */
	private static final int STEP = 4;
	/** How much of its speed something keeps each tick on ordinary ground: people and animals, and everything else. */
	private static final double LIVING_KEEPS = 0.6 * 0.91;
	private static final double THINGS_KEEP = 0.6 * 0.98;

	private final Map<Direction, VoxelShape> slopes = new EnumMap<>(Direction.class);

	/** Which way it goes besides forward. */
	public enum Slope implements StringRepresentable {
		DOWN(-1), FLAT(0), UP(1);

		private final int rise;

		Slope(final int rise) {
			this.rise = rise;
		}

		public int rise() {
			return this.rise;
		}

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public enum Part implements StringRepresentable {
		START, MIDDLE, END;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public BeltBlock(final Properties properties) {
		super(properties);
		// By the way they rise, so that down to the south is the same as up to the north.
		for (final Direction up : Direction.Plane.HORIZONTAL) {
			VoxelShape shape = Shapes.empty();
			for (int along = 0; along < 16; along += STEP) {
				// A little lower than it looks. Otherwise people on the last step would count as standing on the block above.
				final double top = along + STEP / 2.0 + 16.0 * SLOPE_SURFACE - 1.0;
				final int from = up.getAxisDirection() == Direction.AxisDirection.POSITIVE ? along : 16 - STEP - along;
				shape = Shapes.or(shape, up.getAxis() == Direction.Axis.X
						? Block.box(from, Math.max(0.0, top - 12.0), 1.0, from + STEP, top, 15.0)
						: Block.box(1.0, Math.max(0.0, top - 12.0), from, 15.0, top, from + STEP));
			}
			this.slopes.put(up, shape);
		}
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SLOPE, Slope.FLAT).setValue(PART, Part.MIDDLE).setValue(SPEED, 0));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SLOPE, PART, SPEED);
	}

	/** How high its surface is above the bottom of its first piece, in the middle of that. */
	static double surface(final BlockState state) {
		return state.getValue(SLOPE) == Slope.FLAT ? SURFACE : 0.5 + SLOPE_SURFACE;
	}

	// Where its other pieces are.

	/** The piece that comes {@code pieces} later, or earlier if it's below zero. */
	static BlockPos along(final BlockPos pos, final BlockState state, final int pieces) {
		return pos.relative(state.getValue(FACING), pieces).above(state.getValue(SLOPE).rise * pieces);
	}

	private static boolean sameBelt(final BlockState state, final BlockState other) {
		return other.getBlock() instanceof BeltBlock && other.getValue(FACING) == state.getValue(FACING) && other.getValue(SLOPE) == state.getValue(SLOPE);
	}

	/** How many pieces come before this one, or -1 if they aren't all there. */
	static int before(final BlockGetter level, final BlockPos pos, final BlockState state) {
		BlockState piece = state;
		for (int count = 0; count < LONGEST; count++) {
			if (piece.getValue(PART) == Part.START) {
				return count;
			}
			final BlockPos next = along(pos, state, -count - 1);
			if (level instanceof Level loaded && !loaded.isLoaded(next)) {
				return -1;
			}
			piece = level.getBlockState(next);
			if (!sameBelt(state, piece) || piece.getValue(PART) == Part.END) {
				return -1;
			}
		}
		return -1;
	}

	/** How many pieces a belt has, or 0 if they aren't all there. @param start its first piece */
	static int count(final Level level, final BlockPos start, final BlockState state) {
		for (int count = 1; count < LONGEST; count++) {
			final BlockPos next = along(start, state, count);
			if (!level.isLoaded(next)) {
				return 0;
			}
			final BlockState piece = level.getBlockState(next);
			if (!sameBelt(state, piece) || piece.getValue(PART) == Part.START) {
				return 0;
			}
			if (piece.getValue(PART) == Part.END) {
				return count + 1;
			}
		}
		return 0;
	}

	/** What has everything that lies on the belt. */
	public static @Nullable BeltBlockEntity belt(final BlockGetter level, final BlockPos pos, final BlockState state) {
		final int before = before(level, pos, state);
		return before >= 0 && level.getBlockEntity(along(pos, state, -before)) instanceof BeltBlockEntity belt ? belt : null;
	}

	/** How far along the belt the middle of this piece is. */
	public static double middle(final BlockGetter level, final BlockPos pos, final BlockState state) {
		return before(level, pos, state) + BeltBlockEntity.BEFORE_MIDDLE;
	}

	// Coming apart.

	/** Takes away all other pieces, and puts the shafts back that it was laid between. @param drops whether anyone gets the belt back */
	private static void takeApart(final ServerLevel level, final BlockPos pos, final BlockState state, final boolean drops) {
		for (final int way : new int[]{-1, 1}) {
			final Part last = way < 0 ? Part.START : Part.END;
			Part part = state.getValue(PART);
			for (int count = 1; part != last && count < LONGEST; count++) {
				final BlockPos next = along(pos, state, way * count);
				final BlockState piece = level.getBlockState(next);
				if (!sameBelt(state, piece) || piece.getValue(PART) != last && piece.getValue(PART) != Part.MIDDLE) {
					break;
				}
				part = piece.getValue(PART);
				final BlockState left = part == Part.MIDDLE ? Blocks.AIR.defaultBlockState()
						: ReticulaBlocks.SHAFT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(FACING).getClockWise().getAxis());
				level.setBlock(next, left, QUIETLY);
				if (drops) {
					Block.popResource(level, next, new ItemStack(ReticulaBlocks.BELT));
				}
			}
		}
	}

	@Override
	protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		takeApart(level, pos, state, true);
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (level instanceof ServerLevel serverLevel && player.hasInfiniteMaterials()) {
			takeApart(serverLevel, pos, state, false);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	// Turning.

	@Override
	public boolean joinsShaft(final BlockState state, final Direction side) {
		return side.getAxis() == state.getValue(FACING).getClockWise().getAxis();
	}

	@Override
	public List<BlockPos> turnsWith(final BlockState state, final BlockPos pos) {
		final List<BlockPos> others = new ArrayList<>(2);
		if (state.getValue(PART) != Part.START) {
			others.add(along(pos, state, -1));
		}
		if (state.getValue(PART) != Part.END) {
			others.add(along(pos, state, 1));
		}
		return others;
	}

	@Override
	public BlockState atRest(final BlockState state) {
		return state.setValue(SPEED, 0);
	}

	@Override
	public double inertia() {
		return 0.5;
	}

	@Override
	public double drag() {
		return 0.1;
	}

	/** Shows how fast it moves. */
	static void show(final Level level, final BlockPos start, final BlockState state, final int pieces, final int look) {
		for (int i = 0; i < pieces; i++) {
			final BlockPos pos = along(start, state, i);
			level.setBlock(pos, level.getBlockState(pos).setValue(SPEED, look), QUIETLY);
		}
	}

	// What people do with it.

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		final Direction facing = state.getValue(FACING);
		return switch (state.getValue(SLOPE)) {
			case FLAT -> flat(state);
			case UP -> this.slopes.get(facing);
			case DOWN -> this.slopes.get(facing.getOpposite());
		};
	}

	/** Its ends are round the shaft and don't reach the edge of their block. */
	private static VoxelShape flat(final BlockState state) {
		final Direction facing = state.getValue(FACING);
		final Direction open = switch (state.getValue(PART)) {
			case START -> facing.getOpposite();
			case MIDDLE -> null;
			case END -> facing;
		};
		final double top = 16.0 * SURFACE;
		if (facing.getAxis() == Direction.Axis.X) {
			return Block.box(open == Direction.WEST ? 4.0 : 0.0, 4.0, 1.0, open == Direction.EAST ? 12.0 : 16.0, top, 15.0);
		}
		return Block.box(1.0, 4.0, open == Direction.NORTH ? 4.0 : 0.0, 15.0, top, open == Direction.SOUTH ? 12.0 : 16.0);
	}

	/** Carries whoever stands on it. They keep their own speed too, so they can walk on it. */
	@Override
	public void stepOn(final Level level, final BlockPos pos, final BlockState onState, final Entity entity) {
		final BeltBlockEntity belt = belt(level, pos, onState);
		if (belt != null && belt.speed() > 0.0) {
			final double keeps = entity instanceof LivingEntity ? LIVING_KEEPS : THINGS_KEEP;
			final double push = belt.speed() * (1.0 - keeps) / keeps;
			final Direction facing = onState.getValue(FACING);
			entity.setDeltaMovement(entity.getDeltaMovement().add(facing.getStepX() * push, 0.0, facing.getStepZ() * push));
		}
		super.stepOn(level, pos, onState, entity);
	}

	/** Lays one down, if the top was clicked. Everywhere else things can be built against it as usual. */
	@Override
	protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player,
			final InteractionHand hand, final BlockHitResult hit) {
		if (stack.isEmpty()) {
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		}
		if (hit.getDirection() != Direction.UP || stack.is(ReticulaBlocks.BELT.asItem())) {
			return InteractionResult.PASS;
		}
		if (!level.isClientSide()) {
			final BeltBlockEntity belt = belt(level, pos, state);
			if (belt != null && belt.put(stack.copyWithCount(1), belt.along(hit.getLocation()))) {
				stack.consume(1, player);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (!level.isClientSide()) {
			final BeltBlockEntity belt = belt(level, pos, state);
			if (belt == null || !belt.giveTo(player, belt.along(hit.getLocation()))) {
				return Turning.tellSpeed(level, pos, player);
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Only for hoppers above it. */
	@Override
	public @Nullable WorldlyContainer getContainer(final BlockState state, final LevelAccessor level, final BlockPos pos) {
		final BeltBlockEntity belt = level.isClientSide() ? null : belt(level, pos, state);
		return belt == null ? null : new BeltOpening(belt, middle(level, pos, state));
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return state.getValue(PART) == Part.START ? new BeltBlockEntity(pos, state) : null;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		if (type != ReticulaBlockEntities.BELT) {
			return null;
		}
		final BlockEntityTicker<BeltBlockEntity> ticker = level.isClientSide() ? (in, pos, now, belt) -> belt.moveOn() : (in, pos, now, belt) -> belt.tick((ServerLevel) in, pos, now);
		return (BlockEntityTicker<T>) ticker;
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}
}
