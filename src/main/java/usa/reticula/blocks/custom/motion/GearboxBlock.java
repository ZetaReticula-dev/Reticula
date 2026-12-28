package usa.reticula.blocks.custom.motion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Turns corners. Every shaft that comes out of it goes at the same speed. */
public final class GearboxBlock extends Block implements MotionPart {
	public GearboxBlock(final Properties properties) {
		super(properties);
	}

	@Override
	public boolean joinsShaft(final BlockState state, final Direction side) {
		return true;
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
	protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hit) {
		return Turning.tellSpeed(level, pos, player);
	}
}
