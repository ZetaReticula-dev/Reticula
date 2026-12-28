package usa.reticula.entities.custom;

import java.util.Comparator;
import java.util.EnumSet;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * Throws a healing ice ball at a hurt ally - any other snowman (see {@link Snowman#canHeal}). With nothing to fight,
 * any missing health counts; while it has an attack target, only allies below 35% health are worth breaking off for.
 * Movement, line-of-sight and throw timing are copied from vanilla's {@code RangedAttackGoal} with a fixed interval,
 * so healing looks exactly like the snow golem's attack, just aimed at a friend.
 * <p>
 * Paced like the witch's {@code NearestHealableRaiderTargetGoal}: a 50% chance to look each time it's checked, one
 * throw per heal (the witch drops its target after throwing), then the witch's 100 tick (5s) cooldown before this
 * snowman heals again - so a pair can't out-heal melting or water, and a group can't keep each other topped up.
 */
public class SnowmanHealGoal extends Goal {
	private static final float IN_DANGER_HEALTH_FRACTION = 0.35F;
	private static final double SEARCH_RADIUS = 16.0;
	private static final int HEAL_COOLDOWN_TICKS = 100;

	private final Snowman mob;
	private final double speedModifier;
	private final int throwInterval;
	private final float throwRadiusSqr;
	private @Nullable Snowman ally;
	private int throwTime = -1;
	private int seeTime;
	private boolean thrown;
	private long nextHealTime;

	public SnowmanHealGoal(final Snowman mob, final double speedModifier, final int throwInterval, final float throwRadius) {
		this.mob = mob;
		this.speedModifier = speedModifier;
		this.throwInterval = throwInterval;
		this.throwRadiusSqr = throwRadius * throwRadius;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	/**
	 * Picks the ally missing the largest share of its health. The cooldown is kept as a game time rather than a
	 * counter, since goals aren't ticked while they're not running.
	 */
	@Override
	public boolean canUse() {
		if (this.mob.level().getGameTime() < this.nextHealTime || !this.mob.getRandom().nextBoolean()) {
			return false;
		}

		this.ally = this.mob.level()
				.getEntitiesOfClass(Snowman.class, this.mob.getBoundingBox().inflate(SEARCH_RADIUS), this::needsHealing)
				.stream()
				.min(Comparator.comparingDouble(candidate -> candidate.getHealth() / candidate.getMaxHealth()))
				.orElse(null);
		return this.ally != null;
	}

	@Override
	public boolean canContinueToUse() {
		return !this.thrown && this.ally != null && this.needsHealing(this.ally)
				&& this.mob.distanceToSqr(this.ally) <= SEARCH_RADIUS * SEARCH_RADIUS;
	}

	private boolean needsHealing(final Snowman candidate) {
		if (!candidate.isAlive() || !this.mob.canHeal(candidate)) {
			return false;
		}

		final LivingEntity target = this.mob.getTarget();
		final boolean inDanger = target != null && target.isAlive();
		final float threshold = inDanger ? IN_DANGER_HEALTH_FRACTION : 1.0F;
		return candidate.getHealth() < candidate.getMaxHealth() * threshold;
	}

	@Override
	public void stop() {
		this.ally = null;
		this.seeTime = 0;
		this.throwTime = -1;
		this.thrown = false;
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (this.ally == null) {
			return;
		}

		final double allyDistSqr = this.mob.distanceToSqr(this.ally);
		final boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.ally);
		if (hasLineOfSight) {
			this.seeTime++;
		} else {
			this.seeTime = 0;
		}

		if (allyDistSqr <= this.throwRadiusSqr && this.seeTime >= 5) {
			this.mob.getNavigation().stop();
		} else {
			this.mob.getNavigation().moveTo(this.ally, this.speedModifier);
		}

		this.mob.getLookControl().setLookAt(this.ally, 30.0F, 30.0F);
		if (--this.throwTime == 0) {
			if (!hasLineOfSight || allyDistSqr > this.throwRadiusSqr) {
				this.throwTime = 1;
				return;
			}

			this.mob.performHealingThrow(this.ally);
			this.thrown = true;
			this.nextHealTime = this.mob.level().getGameTime() + HEAL_COOLDOWN_TICKS;
		} else if (this.throwTime < 0) {
			this.throwTime = this.throwInterval;
		}
	}
}
