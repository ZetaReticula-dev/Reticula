package usa.reticula.blocks.custom.motion;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import usa.reticula.blocks.custom.power.Drive;

/** Turned by whoever holds the use button on it. For starting a ship with nothing else left. */
public final class HandCrankBlock extends MotionMachineBlock {
	/** In kW. */
	public static final double POWER = 1.5;
	/** One step of gears below what a dynamo wants. */
	public static final double BEST_SPEED = Drive.FULL_SPEED / 3.0;
	/** Holding the button uses it every four ticks. */
	private static final int TICKS_PER_USE = 8;
	private static final float HUNGER = 0.02F;

	private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

	public HandCrankBlock(final Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(TURNING, false));
		for (final Direction side : Direction.values()) {
			this.shapes.put(side, Turning.around(side.getAxis(), 12.0, 12.0).move(side.getStepX() * 0.125, side.getStepY() * 0.125, side.getStepZ() * 0.125));
		}
	}

	@Override
	public Push push(final BlockState state) {
		return new Push(POWER, BEST_SPEED);
	}

	@Override
	public double inertia() {
		return 2.0;
	}

	@Override
	public double drag() {
		return 0.05;
	}

	@Override
	protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(TURNING);
	}

	@Override
	public BlockState getStateForPlacement(final BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
	}

	@Override
	protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
		return this.shapes.get(state.getValue(FACING));
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel) {
			ShaftNets.of(serverLevel).push(pos, 1.0, TICKS_PER_USE);
			player.causeFoodExhaustion(HUNGER);
		}
		return super.useWithoutItem(state, level, pos, player, hit);
	}

	@Override
	protected Component read(final BlockState state, final ServerLevel level, final BlockPos pos) {
		return Turning.work(ShaftNets.of(level).read(pos), "makes");
	}
}
