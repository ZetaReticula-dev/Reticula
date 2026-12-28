package usa.reticula.blocks.custom.motion;

import java.util.EnumMap;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.custom.motion.LargeBlock;

/** A wheel three blocks across, with a shaft through its middle. Placed and broken in one piece, like a large fan. */
public class WheelBlock extends LargeBlock implements MotionPart, EntityBlock {
	private static final double ACROSS = 16.0;

	private final Gear gear;
	private final double inertia;
	private final double drag;
	private final Map<Direction.Axis, VoxelShape> shapes = new EnumMap<>(Direction.Axis.class);

	/** @param thick in pixels */
	protected WheelBlock(final Gear gear, final double thick, final double inertia, final double drag, final Properties properties) {
		super(0, properties);
		this.gear = gear;
		this.inertia = inertia;
		this.drag = drag;
		for (final Direction.Axis axis : Direction.Axis.values()) {
			this.shapes.put(axis, Turning.around(axis, ACROSS, thick));
		}
		this.registerDefaultState(this.defaultBlockState().setValue(TURNING, false));
	}

	public static WheelBlock gear(final Properties properties) {
		return new WheelBlock(Gear.LARGE, 4.0, 10.0, 0.1, properties);
	}

	/** At twice full speed it holds 400 kJ, and gives 300 of them before a dynamo stops. */
	public static WheelBlock flywheel(final Properties properties) {
		return new WheelBlock(Gear.NONE, 8.0, 100.0, 0.05, properties);
	}

	@Override
	public final boolean joinsShaft(final BlockState state, final Direction side) {
		return isMiddle(state) && side.getAxis() == state.getValue(FACING).getAxis();
	}

	@Override
	public final double inertia() {
		return this.inertia;
	}

	@Override
	public final double drag() {
		return this.drag;
	}

	@Override
	public final Gear gear() {
		return this.gear;
	}

	@Override
	public final Direction.Axis axis(final BlockState state) {
		return state.getValue(FACING).getAxis();
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TURNING);
	}

	/** Goes onto the shaft or against the gear that was clicked. Anywhere else it stands up, facing the player. */
	@Override
	protected Direction facing(final BlockPlaceContext context) {
		final Direction face = context.getClickedFace();
		final BlockState there = context.getLevel().getBlockState(context.getClickedPos().relative(face.getOpposite()));
		if (there.getBlock() instanceof MotionPart part) {
			if (part.joinsShaft(there, face)) {
				return face;
			}
			if (this.gear != Gear.NONE && part.gear() != Gear.NONE) {
				return Direction.fromAxisAndDirection(part.axis(there), Direction.AxisDirection.NEGATIVE);
			}
		}
		return context.getHorizontalDirection().getOpposite();
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shapes.get(state.getValue(FACING).getAxis());
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		return Turning.tellSpeed(level, pos, player);
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return isMiddle(state) ? new MotionBlockEntity(pos, state) : null;
	}
}
