package usa.reticula.blocks.custom.motion;

import usa.reticula.blocks.custom.power.Surroundings;
import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;

import usa.reticula.blocks.custom.power.Drive;

/** Turned by water that flows past its rim. Several on one shaft add up. */
public final class WaterWheelBlock extends WheelBlock implements MotionBlockEntity.Active {
	/** In kW. */
	public static final double POWER = 4.0;
	/** Two steps of gears below what a dynamo wants. */
	public static final double BEST_SPEED = Drive.FULL_SPEED / 9.0;
	/** This many blocks of it, which is one side of the wheel, are as good as more. */
	private static final int ENOUGH_WATER = 3;
	private static final int REACH = 2;

	public WaterWheelBlock(final Properties properties) {
		super(Gear.NONE, 16.0, 500.0, 1.5, properties);
	}

	@Override
	public Push push(final BlockState state) {
		return new Push(POWER, BEST_SPEED);
	}

	/** From 0 to 1. Still water doesn't count, and neither does any on a ship that's flying, or it would carry its own river. */
	public static double water(final BlockState state, final Level level, final BlockPos middle) {
		if (Surroundings.get().isMoving(level)) {
			return 0.0;
		}
		final Direction.Axis axis = state.getValue(FACING).getAxis();
		int flowing = 0;
		for (final Direction side : Direction.values()) {
			if (side.getAxis() == axis) {
				continue;
			}
			for (final Direction along : Direction.values()) {
				if (along.getAxis() != axis && along.getAxis() != side.getAxis()) {
					flowing += flows(level, middle.relative(side, REACH).relative(along)) ? 1 : 0;
				}
			}
			flowing += flows(level, middle.relative(side, REACH)) ? 1 : 0;
		}
		return Math.min(1.0, (double) flowing / ENOUGH_WATER);
	}

	private static boolean flows(final Level level, final BlockPos pos) {
		if (!level.isLoaded(pos)) {
			return false;
		}
		final FluidState fluid = level.getFluidState(pos);
		return fluid.is(FluidTags.WATER) && !fluid.isSource();
	}

	@Override
	public void look(final BlockState state, final ServerLevel level, final BlockPos pos) {
		ShaftNets.of(level).push(pos, water(state, level, pos), MotionBlockEntity.TICKS_BETWEEN_LOOKS + 5);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> type) {
		return MotionMachineBlock.ticker(level, type);
	}

	@Override
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		if (level instanceof ServerLevel serverLevel) {
			final BlockPos middle = middle(pos, state);
			player.sendOverlayMessage(water(state, level, middle) == 0.0 ? Turning.text("no_water") : Turning.work(ShaftNets.of(serverLevel).read(middle), "makes"));
		}
		return InteractionResult.SUCCESS;
	}
}
