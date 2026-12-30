package usa.reticula.entities.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.polarbear.PolarBear;
import net.minecraft.world.level.Level;

import usa.reticula.entities.ReticulaEntities;

/**
 * Behaves like vanilla's {@link PolarBear} (neutral, rears up before it swipes, defends cubs; goals, sounds, attributes and
 * the standing animation all come from there), except that it leaves foxes alone.
 */
public class BrownBear extends PolarBear {
	private static final int FOX_HUNT_PRIORITY = 4;

	public BrownBear(final EntityType<? extends BrownBear> type, final Level level) {
		super(type, level);
	}

	/** Brown bears share the taiga with foxes, and polar bears hunt every fox they see, which would empty it of them. */
	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.targetSelector.getAvailableGoals().removeIf(goal -> goal.getPriority() == FOX_HUNT_PRIORITY);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return ReticulaEntities.BROWN_BEAR.create(level, EntitySpawnReason.BREEDING);
	}
}
