package usa.reticula.blocks.custom.ender;

import java.util.EnumSet;
import java.util.Set;

import com.google.common.base.Predicates;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.ReticulaBlocks;
import usa.reticula.items.custom.ender.ThemedEye;

/**
 * A vanilla end portal frame with a themed eye in it. {@code ThemedEyeItem} swaps the vanilla frame for this block, so
 * the frame can show and remember which eye it holds; vanilla's frame only has a yes/no {@code eye} property. Copied from
 * vanilla's {@code EndPortalFrameBlock} with the eye always in, and its own portal pattern, since vanilla's only matches
 * {@code Blocks.END_PORTAL_FRAME}.
 */
public class ThemedEndPortalFrameBlock extends Block {
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	public static final EnumProperty<ThemedEye> EYE = EnumProperty.create("eye", ThemedEye.class);
	/** Vanilla's filled frame shape. */
	private static final VoxelShape SHAPE = Shapes.or(Block.column(16.0, 0.0, 13.0), Block.column(8.0, 13.0, 16.0));
	/** Frames of one portal are at most 4 blocks apart (a 5x5 ring), so this reaches the whole ring from any frame. */
	private static final int RING_REACH = 4;
	private static @Nullable BlockPattern portalShape;

	public ThemedEndPortalFrameBlock(final BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EYE, ThemedEye.DESERT));
	}

	@Override
	protected boolean useShapeForLightOcclusion(final BlockState state) {
		return true;
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean hasAnalogOutputSignal(final BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
		return 15;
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
		builder.add(FACING, EYE);
	}

	@Override
	protected boolean isPathfindable(final BlockState state, final PathComputationType type) {
		return false;
	}

	/** Whether a themed frame within reach of {@code pos} (same height) already holds {@code eye}. */
	public static boolean ringHolds(final BlockGetter level, final BlockPos pos, final ThemedEye eye) {
		for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-RING_REACH, 0, -RING_REACH), pos.offset(RING_REACH, 0, RING_REACH))) {
			final BlockState state = level.getBlockState(near);
			if (state.is(ReticulaBlocks.THEMED_END_PORTAL_FRAME) && state.getValue(EYE) == eye) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Opens the portal if {@code pos} is part of a ring of twelve themed frames holding twelve different eyes. The
	 * opening is vanilla's ({@code EnderEyeItem.useOn}).
	 */
	public static void tryOpenPortal(final Level level, final BlockPos pos) {
		final BlockPattern.BlockPatternMatch match = getOrCreatePortalShape().find(level, pos);
		if (match == null) {
			return;
		}
		final BlockPos inside = match.getFrontTopLeft().offset(-3, 0, -3);
		final Set<ThemedEye> eyes = EnumSet.noneOf(ThemedEye.class);
		for (final BlockPos ring : BlockPos.betweenClosed(inside.offset(-1, 0, -1), inside.offset(3, 0, 3))) {
			final BlockState state = level.getBlockState(ring);
			if (state.is(ReticulaBlocks.THEMED_END_PORTAL_FRAME)) {
				eyes.add(state.getValue(EYE));
			}
		}
		if (eyes.size() != ThemedEye.values().length) {
			return;
		}

		for (int x = 0; x < 3; x++) {
			for (int z = 0; z < 3; z++) {
				final BlockPos portalBlockPos = inside.offset(x, 0, z);
				level.destroyBlock(portalBlockPos, true, null);
				level.setBlock(portalBlockPos, Blocks.END_PORTAL.defaultBlockState(), 2);
			}
		}
		level.globalLevelEvent(1038, inside.offset(1, 0, 1), 0);
	}

	/** Vanilla's {@code EndPortalFrameBlock.getOrCreatePortalShape} with this block in place of the filled vanilla frame. */
	private static BlockPattern getOrCreatePortalShape() {
		if (portalShape == null) {
			portalShape = BlockPatternBuilder.start()
				.aisle("?vvv?", ">???<", ">???<", ">???<", "?^^^?")
				.where('?', BlockInWorld.hasState(BlockStatePredicate.ANY))
				.where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(ReticulaBlocks.THEMED_END_PORTAL_FRAME).where(FACING, Predicates.equalTo(Direction.SOUTH))))
				.where('>', BlockInWorld.hasState(BlockStatePredicate.forBlock(ReticulaBlocks.THEMED_END_PORTAL_FRAME).where(FACING, Predicates.equalTo(Direction.WEST))))
				.where('v', BlockInWorld.hasState(BlockStatePredicate.forBlock(ReticulaBlocks.THEMED_END_PORTAL_FRAME).where(FACING, Predicates.equalTo(Direction.NORTH))))
				.where('<', BlockInWorld.hasState(BlockStatePredicate.forBlock(ReticulaBlocks.THEMED_END_PORTAL_FRAME).where(FACING, Predicates.equalTo(Direction.EAST))))
				.build();
		}
		return portalShape;
	}
}
