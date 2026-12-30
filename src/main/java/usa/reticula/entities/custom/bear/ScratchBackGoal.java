package usa.reticula.entities.custom.bear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import usa.reticula.entities.custom.BrownBear;
import usa.reticula.items.ReticulaItems;

/**
 * Rears up with its back to a tree and rubs, knocking off a bit of bark. Only real trees (with leaves that grew there), so
 * it leaves log builds alone; the tree is not harmed.
 */
public class ScratchBackGoal extends MoveToBlockGoal {
	private static final int SCRATCH_TICKS = 100;
	private static final int TREE_HEIGHT = 12;

	private final BrownBear bear;
	private int scratched;
	private boolean done;

	public ScratchBackGoal(final BrownBear bear) {
		super(bear, 1.0, 10, 2);
		this.bear = bear;
	}

	@Override
	protected int nextStartTick(final PathfinderMob mob) {
		return reducedTickDelay(2400 + mob.getRandom().nextInt(3600));
	}

	@Override
	public boolean canUse() {
		return !this.bear.isBaby() && this.bear.isCalm() && !this.bear.isInWater() && super.canUse();
	}

	@Override
	public boolean canContinueToUse() {
		return !this.done && this.bear.isCalm() && super.canContinueToUse();
	}

	/** A trunk block at the bear's foot height with room beside it and natural leaves higher up. */
	@Override
	protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
		if (!level.getBlockState(pos).is(BlockTags.LOGS) || !level.getBlockState(pos.above()).is(BlockTags.LOGS) || side(level, pos) == null) {
			return false;
		}
		for (int up = 2; up <= TREE_HEIGHT; up++) {
			for (final Direction side : Direction.Plane.HORIZONTAL) {
				final BlockState state = level.getBlockState(pos.above(up).relative(side));
				if (state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT)) {
					return true;
				}
			}
		}
		return false;
	}

	private Direction side(final LevelReader level, final BlockPos trunk) {
		Direction best = null;
		double closest = Double.MAX_VALUE;
		for (final Direction side : Direction.Plane.HORIZONTAL) {
			final BlockPos spot = trunk.relative(side);
			final double distance = this.bear.distanceToSqr(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
			if (distance < closest && level.getBlockState(spot.below()).isSolidRender() && level.getBlockState(spot).getCollisionShape(level, spot).isEmpty()
					&& level.getBlockState(spot.above()).getCollisionShape(level, spot.above()).isEmpty()) {
				closest = distance;
				best = side;
			}
		}
		return best;
	}

	@Override
	protected BlockPos getMoveToTarget() {
		final Direction side = this.side(this.bear.level(), this.blockPos);
		return side == null ? this.blockPos.above() : this.blockPos.relative(side);
	}

	@Override
	public double acceptedDistance() {
		return 1.6;
	}

	@Override
	public void start() {
		this.scratched = 0;
		this.done = false;
		super.start();
	}

	@Override
	public void stop() {
		super.stop();
		this.bear.setScratching(false);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.isReachedTarget() || !(this.bear.level() instanceof final ServerLevel level)) {
			return;
		}
		this.bear.getNavigation().stop();
		// Back to the trunk.
		final float yaw = (float) Math.toDegrees(Math.atan2(this.bear.getZ() - this.blockPos.getZ() - 0.5,
				this.bear.getX() - this.blockPos.getX() - 0.5)) - 90.0F;
		this.bear.setYRot(yaw);
		this.bear.yBodyRot = yaw;
		this.bear.yHeadRot = yaw;
		this.bear.setScratching(true);
		if (++this.scratched % 8 == 0) {
			final BlockState trunk = level.getBlockState(this.blockPos);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, trunk), this.blockPos.getX() + 0.5, this.blockPos.getY() + 1.0,
					this.blockPos.getZ() + 0.5, 6, 0.55, 0.4, 0.55, 0.0);
			this.bear.playSound(SoundEvents.AXE_STRIP.value(), 0.4F, 0.6F);
		}
		if (this.scratched >= this.adjustedTickDelay(SCRATCH_TICKS)) {
			this.bear.spawnAtLocation(level, new ItemStack(ReticulaItems.BARK, 1 + this.bear.getRandom().nextInt(2)));
			this.bear.playSound(SoundEvents.AXE_STRIP.value(), 0.6F, 1.2F);
			this.done = true;
		}
	}
}
