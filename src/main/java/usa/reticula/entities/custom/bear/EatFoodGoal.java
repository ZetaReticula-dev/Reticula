package usa.reticula.entities.custom.bear;

import java.util.EnumSet;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.phys.Vec3;

import usa.reticula.entities.custom.BrownBear;

/**
 * Walks to food lying on the ground, sits down and eats one. The item stays where it is until the last bite, so a player
 * quick enough can still snatch it.
 */
public class EatFoodGoal extends Goal {
	private static final double RANGE = 10.0;
	private static final double REACH = 2.2;
	private static final int EAT_TICKS = 70;
	private static final int GIVE_UP_TICKS = 200;

	private final BrownBear bear;
	private @Nullable ItemEntity food;
	private int eating;
	private int walking;

	public EatFoodGoal(final BrownBear bear) {
		this.bear = bear;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private boolean wants(final ItemEntity item) {
		return item.isAlive() && !item.hasPickUpDelay() && item.getItem().is(BrownBear.FOOD);
	}

	@Override
	public boolean canUse() {
		if (this.bear.isFull() || !this.bear.isCalm() || this.bear.getRandom().nextInt(reducedTickDelay(10)) != 0) {
			return false;
		}
		final List<ItemEntity> items = this.bear.level().getEntitiesOfClass(ItemEntity.class, this.bear.getBoundingBox().inflate(RANGE, 3.0, RANGE), this::wants);
		this.food = null;
		for (final ItemEntity item : items) {
			if (this.food == null || this.bear.distanceToSqr(item) < this.bear.distanceToSqr(this.food)) {
				this.food = item;
			}
		}
		return this.food != null;
	}

	@Override
	public boolean canContinueToUse() {
		return this.food != null && this.food.isAlive() && this.bear.isCalm() && !this.bear.isFull() && this.walking < GIVE_UP_TICKS;
	}

	@Override
	public void start() {
		this.eating = 0;
		this.walking = 0;
		this.bear.playSound(SoundEvents.FOX_SNIFF, 1.0F, 0.6F);
	}

	@Override
	public void stop() {
		this.food = null;
		this.bear.setSitting(false);
		this.bear.getNavigation().stop();
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		// canContinueToUse isn't checked every tick, so another bear or a hopper can empty the stack in between.
		if (this.food == null || !this.food.isAlive() || this.food.getItem().isEmpty()) {
			return;
		}
		this.bear.getLookControl().setLookAt(this.food);
		if (this.bear.distanceToSqr(this.food) > REACH * REACH) {
			this.bear.setSitting(false);
			this.eating = 0;
			if (this.walking++ % 10 == 0) {
				this.bear.getNavigation().moveTo(this.food, 1.1);
			}
			return;
		}
		this.bear.getNavigation().stop();
		this.bear.setSitting(!this.bear.isBaby());
		if (++this.eating % 8 == 0 && this.bear.level() instanceof final ServerLevel level) {
			final Vec3 mouth = this.bear.getEyePosition().add(Vec3.directionFromRotation(0.0F, this.bear.yBodyRot).scale(1.0));
			level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(this.food.getItem())),
					mouth.x, mouth.y - 0.3, mouth.z, 5, 0.1, 0.1, 0.1, 0.05);
			this.bear.playSound(SoundEvents.FOX_EAT, 1.0F, 0.6F);
		}
		if (this.eating >= EAT_TICKS) {
			this.food.getItem().shrink(1);
			if (this.food.getItem().isEmpty()) {
				this.food.discard();
			}
			this.bear.heal(4.0F);
			this.bear.markFull();
		}
	}
}
