package usa.reticula.entities.custom.bear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;

import usa.reticula.entities.custom.BrownBear;

/**
 * Stands on the bank of open water, waits, then slaps: often a salmon lands behind it, where {@link EatFoodGoal} (or a bold
 * player) picks it up.
 */
public class FishGoal extends MoveToBlockGoal {
	/** Water blocks needed in the 5x5 around the target, so troughs and farm channels don't count. */
	private static final int OPEN_WATER = 10;
	private static final int SLAP_TICKS = 12;
	private static final float CATCH_CHANCE = 0.65F;

	private final BrownBear bear;
	private int waited;
	private int wait;
	private boolean done;

	public FishGoal(final BrownBear bear) {
		super(bear, 1.0, 12, 4);
		this.bear = bear;
	}

	@Override
	protected int nextStartTick(final PathfinderMob mob) {
		return reducedTickDelay(600 + mob.getRandom().nextInt(800));
	}

	@Override
	public boolean canUse() {
		return !this.bear.isBaby() && !this.bear.isFull() && this.bear.isCalm() && super.canUse();
	}

	@Override
	public boolean canContinueToUse() {
		return !this.done && this.bear.isCalm() && super.canContinueToUse();
	}

	@Override
	protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
		if (!isWater(level, pos) || !level.getBlockState(pos.above()).isAir() || bank(level, pos) == null) {
			return false;
		}
		int water = 0;
		for (final BlockPos near : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 0, 2))) {
			if (isWater(level, near)) {
				water++;
			}
		}
		return water >= OPEN_WATER;
	}

	private static boolean isWater(final LevelReader level, final BlockPos pos) {
		return level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos).isSource();
	}

	/** The side of the water block that has ground to stand on. */
	private static Direction bank(final LevelReader level, final BlockPos water) {
		for (final Direction side : Direction.Plane.HORIZONTAL) {
			final BlockPos ground = water.relative(side);
			if (level.getBlockState(ground).isSolidRender() && level.getBlockState(ground.above()).isAir()
					&& level.getBlockState(ground.above(2)).isAir()) {
				return side;
			}
		}
		return null;
	}

	@Override
	protected BlockPos getMoveToTarget() {
		final Direction side = bank(this.bear.level(), this.blockPos);
		return side == null ? this.blockPos.above() : this.blockPos.relative(side).above();
	}

	@Override
	public double acceptedDistance() {
		return 1.5;
	}

	@Override
	public void start() {
		this.waited = 0;
		this.wait = this.adjustedTickDelay(100 + this.bear.getRandom().nextInt(100));
		this.done = false;
		super.start();
	}

	@Override
	public void stop() {
		super.stop();
		this.bear.setStanding(false);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.isReachedTarget() || !(this.bear.level() instanceof final ServerLevel level)) {
			return;
		}
		this.bear.getNavigation().stop();
		final double x = this.blockPos.getX() + 0.5;
		final double y = this.blockPos.getY() + 0.9;
		final double z = this.blockPos.getZ() + 0.5;
		this.bear.getLookControl().setLookAt(x, y, z);
		final float yaw = (float) Math.toDegrees(Math.atan2(z - this.bear.getZ(), x - this.bear.getX())) - 90.0F;
		this.bear.setYRot(yaw);
		this.bear.yBodyRot = yaw;
		this.waited++;
		if (this.waited == this.wait) {
			this.bear.setStanding(true);
		} else if (this.waited >= this.wait + SLAP_TICKS) {
			this.slap(level, x, y, z);
			this.done = true;
		}
	}

	private void slap(final ServerLevel level, final double x, final double y, final double z) {
		this.bear.setStanding(false);
		level.sendParticles(ParticleTypes.SPLASH, x, y + 0.2, z, 30, 0.3, 0.1, 0.3, 0.1);
		this.bear.playSound(SoundEvents.FISHING_BOBBER_SPLASH, 1.0F, 0.8F);
		if (this.bear.getRandom().nextFloat() < CATCH_CHANCE) {
			final ItemEntity salmon = new ItemEntity(level, x, y + 0.3, z, new ItemStack(Items.SALMON));
			salmon.setDeltaMovement((this.bear.getX() - x) * 0.12, 0.35, (this.bear.getZ() - z) * 0.12);
			salmon.setPickUpDelay(30);
			level.addFreshEntity(salmon);
		}
	}
}
