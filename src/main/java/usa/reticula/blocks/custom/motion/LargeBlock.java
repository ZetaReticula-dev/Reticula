package usa.reticula.blocks.custom.motion;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;

/**
 * An engine or wheel three blocks wide. Each of its blocks knows where in the engine it is, and the middle one stands for all of them: it draws
 * the engine, holds its links, pushes the ship, and is the only one that drops anything.
 */
public abstract class LargeBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
	/** Where this block is along each of the world's axes, where 1 is the middle. */
	public static final IntegerProperty X = IntegerProperty.create("x", 0, 2);
	public static final IntegerProperty Y = IntegerProperty.create("y", 0, 2);
	public static final IntegerProperty Z = IntegerProperty.create("z", 0, 2);

	/** How many blocks it sticks out from the middle, to the front and to the back. */
	private final int reach;

	protected LargeBlock(final int reach, final Properties properties) {
		super(properties);
		this.reach = reach;
		this.registerDefaultState(at(this.stateDefinition.any().setValue(FACING, Direction.UP), BlockPos.ZERO));
	}

	/** From the middle of the engine to this block. */
	private static BlockPos offset(final BlockState state) {
		return new BlockPos(state.getValue(X) - 1, state.getValue(Y) - 1, state.getValue(Z) - 1);
	}

	/** The block of an engine that's this far from its middle. */
	public static BlockState at(final BlockState state, final BlockPos offset) {
		return state.setValue(X, offset.getX() + 1).setValue(Y, offset.getY() + 1).setValue(Z, offset.getZ() + 1);
	}

	public static boolean isMiddle(final BlockState state) {
		return offset(state).equals(BlockPos.ZERO);
	}

	/** The block that stands for the whole engine. For anything but a large engine that's the block itself. */
	public static BlockPos middle(final BlockPos pos, final BlockState state) {
		return state.getBlock() instanceof LargeBlock ? pos.subtract(offset(state)) : pos;
	}

	private int reach(final Direction.Axis axis, final Direction facing) {
		return axis == facing.getAxis() ? this.reach : 1;
	}

	/** Every block of the engine with this middle. */
	public Iterable<BlockPos> blocks(final BlockPos middle, final Direction facing) {
		final BlockPos corner = new BlockPos(this.reach(Direction.Axis.X, facing), this.reach(Direction.Axis.Y, facing), this.reach(Direction.Axis.Z, facing));
		return BlockPos.betweenClosed(middle.subtract(corner), middle.offset(corner));
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, X, Y, Z);
	}

	/** Which way it faces when it's placed. */
	protected Direction facing(final BlockPlaceContext context) {
		return context.getNearestLookingDirection().getOpposite();
	}

	/** Moves the middle away from whatever was clicked, so that the engine stands on it. @return null if there's no room */
	public @Nullable BlockPlaceContext makeRoom(final BlockPlaceContext context) {
		final Level level = context.getLevel();
		final Direction facing = facing(context);
		final Direction out = context.getClickedFace();
		final BlockPos middle = context.getClickedPos().relative(out, this.reach(out.getAxis(), facing));
		AABB space = new AABB(middle);
		for (final BlockPos pos : this.blocks(middle, facing)) {
			if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).canBeReplaced()) {
				return null;
			}
			space = space.minmax(new AABB(pos));
		}
		return level.isUnobstructed(null, Shapes.create(space)) ? BlockPlaceContext.at(context, middle, out) : null;
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, facing(context));
	}

	@Override
	public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final @Nullable LivingEntity by, final ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (!level.isClientSide()) {
			this.placeRest(level, pos, state);
		}
	}

	/** Puts the other blocks around a middle that's already there. */
	public void placeRest(final Level level, final BlockPos middle, final BlockState state) {
		for (final BlockPos pos : this.blocks(middle, state.getValue(FACING))) {
			if (!pos.equals(middle)) {
				level.setBlock(pos.immutable(), at(state, pos.subtract(middle)), Block.UPDATE_ALL);
			}
		}
	}

	/** Losing one block breaks its neighbours, which breaks theirs, until the whole engine is gone. */
	@Override
	protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos,
			final Direction direction, final BlockPos neighbourPos, final BlockState neighbour, final RandomSource random) {
		final Direction facing = state.getValue(FACING);
		final BlockPos next = offset(state).relative(direction);
		if (Math.abs(next.get(direction.getAxis())) > this.reach(direction.getAxis(), facing)) {
			return state;
		}
		return neighbour.is(this) && neighbour.getValue(FACING) == facing && offset(neighbour).equals(next) ? state : Blocks.AIR.defaultBlockState();
	}

	@Override
	public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
		if (!level.isClientSide() && player.preventsBlockDrops() && !isMiddle(state)) {
			// Taken away first, or it would drop the engine when it notices that this block is gone.
			level.setBlock(middle(pos, state), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected BlockState rotate(final BlockState state, final Rotation rotation) {
		return at(state.setValue(FACING, rotation.rotate(state.getValue(FACING))), offset(state).rotate(rotation));
	}

	@Override
	protected BlockState mirror(final BlockState state, final Mirror mirror) {
		final BlockPos offset = offset(state);
		return at(state.setValue(FACING, mirror.mirror(state.getValue(FACING))), switch (mirror) {
			case LEFT_RIGHT -> new BlockPos(offset.getX(), offset.getY(), -offset.getZ());
			case FRONT_BACK -> new BlockPos(-offset.getX(), offset.getY(), offset.getZ());
			case NONE -> offset;
		});
	}
}
