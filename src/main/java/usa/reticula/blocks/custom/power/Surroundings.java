package usa.reticula.blocks.custom.power;

import java.util.Collection;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * What power, shafts and machines ask about the place they're in. Here it's always solid ground with air. A mod whose blocks can fly or leave
 * the planet answers differently, by putting its own in {@link #set}.
 */
public interface Surroundings {
	/** A world whose blocks are on something that moves, such as a ship. */
	default boolean isMoving(final Level level) {
		return false;
	}

	/** How thick the air is around a block, where 1 is the ground. */
	default double airAt(final ServerLevel level, final BlockPos pos) {
		return 1.0;
	}

	/** Who else than those standing by should hear about something at {@code pos}, or null for only those. */
	default @Nullable Collection<ServerPlayer> crew(final ServerLevel level, final BlockPos pos) {
		return null;
	}

	/** Runs something for a player as if they stood where their blocks really are. */
	default void around(final Player player, final Runnable action) {
		action.run();
	}

	/** Whether a player is where the blocks around them are, and can be moved to them. */
	default boolean isReallyThere(final Player player) {
		return true;
	}

	static Surroundings get() {
		return Holder.current;
	}

	static void set(final Surroundings surroundings) {
		Holder.current = surroundings;
	}

	final class Holder {
		private static Surroundings current = new Surroundings() { };

		private Holder() {}
	}
}
