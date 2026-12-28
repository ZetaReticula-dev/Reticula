package usa.reticula.blocks.custom.motion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/** What the parts have in common, because they can't all extend the same block. */
public final class Turning {
	private static final String MESSAGE = "message.reticula.motion.";

	private Turning() {
	}

	/** Only its speed. */
	public static InteractionResult tellSpeed(final Level level, final BlockPos pos, final Player player) {
		if (level instanceof ServerLevel serverLevel) {
			final ShaftNets.Reading reading = ShaftNets.of(serverLevel).read(pos);
			player.sendOverlayMessage(reading.jammed() ? text("jammed") : speed(reading));
		}
		return InteractionResult.SUCCESS;
	}

	/** @param name of a text that takes a speed and a power */
	public static Component work(final ShaftNets.Reading reading, final String name) {
		return reading.jammed() ? text("jammed") : text(name, turns(reading), String.format("%.1f", reading.kilowatts()));
	}

	static MutableComponent speed(final ShaftNets.Reading reading) {
		return text("speed", turns(reading));
	}

	static MutableComponent text(final String name, final Object... values) {
		return Component.translatable(MESSAGE + name, values);
	}

	private static String turns(final ShaftNets.Reading reading) {
		return String.format(reading.speed() < 10.0 ? "%.1f" : "%.0f", reading.speed());
	}

	/** A box around the middle of a block. @param width across the axis, and {@code length} along it, in pixels */
	static VoxelShape around(final Direction.Axis axis, final double width, final double length) {
		final double x = (axis == Direction.Axis.X ? length : width) / 2.0;
		final double y = (axis == Direction.Axis.Y ? length : width) / 2.0;
		final double z = (axis == Direction.Axis.Z ? length : width) / 2.0;
		return Block.box(8.0 - x, 8.0 - y, 8.0 - z, 8.0 + x, 8.0 + y, 8.0 + z);
	}
}
