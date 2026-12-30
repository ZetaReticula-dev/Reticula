package usa.reticula.entities.custom.bear;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;

import usa.reticula.entities.custom.BrownBear;

/** Walks to a bush with berries on it (vanilla's or ours), sits down and strips it. Obeys {@code mob_griefing}. */
public class RaidBerriesGoal extends MoveToBlockGoal {
	private static final int EAT_TICKS = 60;

	private final BrownBear bear;
	private int eating;
	private boolean done;
	private float damagingMalus;
	private float neighborMalus;

	public RaidBerriesGoal(final BrownBear bear) {
		super(bear, 1.0, 12, 3);
		this.bear = bear;
	}

	@Override
	protected int nextStartTick(final PathfinderMob mob) {
		return reducedTickDelay(300 + mob.getRandom().nextInt(400));
	}

	@Override
	public boolean canUse() {
		return !this.bear.isBaby() && this.bear.isCalm() && this.bear.level() instanceof final ServerLevel level
				&& level.getGameRules().get(GameRules.MOB_GRIEFING) && super.canUse();
	}

	@Override
	public boolean canContinueToUse() {
		return !this.done && this.bear.isCalm() && super.canContinueToUse();
	}

	@Override
	protected boolean isValidTarget(final LevelReader level, final BlockPos pos) {
		final BlockState state = level.getBlockState(pos);
		return state.getBlock() instanceof SweetBerryBushBlock && state.getValue(SweetBerryBushBlock.AGE) >= 2;
	}

	@Override
	protected BlockPos getMoveToTarget() {
		return this.blockPos;
	}

	@Override
	public double acceptedDistance() {
		return 2.0;
	}

	@Override
	public void start() {
		this.eating = 0;
		this.done = false;
		// Bushes count as harmful to path through; the bear doesn't care while it is after one.
		this.damagingMalus = this.bear.getPathfindingMalus(PathType.DAMAGING);
		this.neighborMalus = this.bear.getPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR);
		this.bear.setPathfindingMalus(PathType.DAMAGING, 0.0F);
		this.bear.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, 0.0F);
		super.start();
	}

	@Override
	public void stop() {
		super.stop();
		this.bear.setSitting(false);
		this.bear.setPathfindingMalus(PathType.DAMAGING, this.damagingMalus);
		this.bear.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, this.neighborMalus);
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.isReachedTarget()) {
			this.bear.setSitting(false);
			return;
		}
		this.bear.getNavigation().stop();
		this.bear.getLookControl().setLookAt(this.blockPos.getX() + 0.5, this.blockPos.getY() + 0.5, this.blockPos.getZ() + 0.5);
		this.bear.setSitting(true);
		if (++this.eating % 10 == 0) {
			this.bear.playSound(SoundEvents.FOX_EAT, 1.0F, 0.6F);
		}
		final BlockState state = this.bear.level().getBlockState(this.blockPos);
		if (this.eating >= EAT_TICKS && this.isValidTarget(this.bear.level(), this.blockPos)) {
			final BlockState bare = state.setValue(SweetBerryBushBlock.AGE, 1);
			this.bear.level().setBlock(this.blockPos, bare, 2);
			this.bear.level().gameEvent(GameEvent.BLOCK_CHANGE, this.blockPos, GameEvent.Context.of(this.bear, bare));
			this.bear.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0F, 0.8F);
			this.done = true;
		}
	}
}
