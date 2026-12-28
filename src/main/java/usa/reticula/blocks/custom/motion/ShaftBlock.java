package usa.reticula.blocks.custom.motion;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A shaft, with a small gear on it or without. */
public final class ShaftBlock extends RotatedPillarBlock implements MotionPart, EntityBlock {
	private static final double THICK = 4.0;
	private static final double LONG = 16.0;

	private final Gear gear;
	private final Map<Direction.Axis, VoxelShape> shapes = new EnumMap<>(Direction.Axis.class);

	private ShaftBlock(final Gear gear, final Properties properties) {
		super(properties);
		this.gear = gear;
		for (final Direction.Axis axis : Direction.Axis.values()) {
			final VoxelShape shaft = Turning.around(axis, THICK, LONG);
			this.shapes.put(axis, gear == Gear.NONE ? shaft : Shapes.or(shaft, Turning.around(axis, LONG, THICK)));
		}
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(TURNING, false));
	}

	public static ShaftBlock plain(final Properties properties) {
		return new ShaftBlock(Gear.NONE, properties);
	}

	public static ShaftBlock geared(final Properties properties) {
		return new ShaftBlock(Gear.SMALL, properties);
	}

	@Override
	public boolean joinsShaft(final BlockState state, final Direction side) {
		return side.getAxis() == state.getValue(AXIS);
	}

	@Override
	public double inertia() {
		return this.gear == Gear.NONE ? 0.2 : 1.0;
	}

	@Override
	public double drag() {
		return this.gear == Gear.NONE ? 0.005 : 0.02;
	}

	@Override
	public Gear gear() {
		return this.gear;
	}

	@Override
	public Direction.Axis axis(final BlockState state) {
		return state.getValue(AXIS);
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TURNING);
	}

	/** Beside another gear it lines up with that one, because they could never mesh otherwise. */
	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		final BlockPos clicked = context.getClickedPos().relative(context.getClickedFace().getOpposite());
		final BlockState there = context.getLevel().getBlockState(clicked);
		final Direction.Axis face = context.getClickedFace().getAxis();
		final boolean meshes = this.gear != Gear.NONE && there.getBlock() instanceof MotionPart part && part.gear() != Gear.NONE && part.axis(there) != face;
		return this.defaultBlockState().setValue(AXIS, meshes ? ((MotionPart) there.getBlock()).axis(there) : face);
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shapes.get(state.getValue(AXIS));
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		return Turning.tellSpeed(level, pos, player);
	}

	@Override
	public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
		return new MotionBlockEntity(pos, state);
	}
}
