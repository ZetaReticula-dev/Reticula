package usa.reticula.entities.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * A tiny ambient flier (butterfly). The movement is vanilla {@code Bat}'s wander: pick a random nearby air
 * block every so often and steer toward it with damped velocity, minus the bat's roosting. Subclasses set how far a
 * hop goes, how fast it steers and how high it may wander above the ground, so butterflies drift low over flowers. Like the bat it has no collision push, takes no fall damage and doesn't trigger pressure plates.
 */
public abstract class FlyingCritter extends AmbientCreature {
	private @Nullable BlockPos targetPosition;

	protected FlyingCritter(final EntityType<? extends FlyingCritter> type, final Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2.0);
	}

	/** Horizontal reach of one hop, in blocks. */
	protected abstract int hopRange();

	/** Top speed it steers toward, per tick (bat: 0.5). */
	protected abstract double flySpeed();

	/** Highest it likes to be above the ground; targets above this are pulled down. */
	protected abstract int maxHeightAboveGround();

	/** Average ticks before it changes its mind about a target it hasn't reached. */
	protected int retargetInterval() {
		return 30;
	}

	protected BlockPos pickTarget(final ServerLevel level) {
		final int range = this.hopRange();
		final BlockPos next = BlockPos.containing(
				this.getX() + this.random.nextInt(range) - this.random.nextInt(range),
				this.getY() + this.random.nextInt(4) - 2.0,
				this.getZ() + this.random.nextInt(range) - this.random.nextInt(range));
		final int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, next.getX(), next.getZ());
		if (next.getY() > ground + this.maxHeightAboveGround()) {
			return new BlockPos(next.getX(), ground + 1 + this.random.nextInt(this.maxHeightAboveGround()), next.getZ());
		}
		return next;
	}

	@Override
	public void tick() {
		super.tick();
		this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
	}

	@Override
	protected void customServerAiStep(final ServerLevel level) {
		super.customServerAiStep(level);
		if (this.targetPosition != null && (!level.isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= level.getMinY())) {
			this.targetPosition = null;
		}
		if (this.targetPosition == null || this.random.nextInt(this.retargetInterval()) == 0 || this.targetPosition.closerToCenterThan(this.position(), 1.5)) {
			this.targetPosition = this.pickTarget(level);
		}
		final double speed = this.flySpeed();
		final double dx = this.targetPosition.getX() + 0.5 - this.getX();
		final double dy = this.targetPosition.getY() + 0.1 - this.getY();
		final double dz = this.targetPosition.getZ() + 0.5 - this.getZ();
		final Vec3 movement = this.getDeltaMovement();
		final Vec3 newMovement = movement.add(
				(Math.signum(dx) * speed - movement.x) * 0.1F, (Math.signum(dy) * speed * 1.4 - movement.y) * 0.1F, (Math.signum(dz) * speed - movement.z) * 0.1F);
		this.setDeltaMovement(newMovement);
		final float yRotD = (float) (Mth.atan2(newMovement.z, newMovement.x) * 180.0F / (float) Math.PI) - 90.0F;
		this.zza = 0.5F;
		this.setYRot(this.getYRot() + Mth.wrapDegrees(yRotD - this.getYRot()));
	}

	/**
	 * Vanilla scales render distance by hitbox size, which would hide these beyond about 23 blocks: closer than the
	 * natural spawner ever places a mob. Four times the hitbox shows them as far out as a larger mob.
	 */
	@Override
	public boolean shouldRenderAtSqrDistance(final double distance) {
		return super.shouldRenderAtSqrDistance(distance / 16.0);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(final Entity entity) {
	}

	@Override
	protected void pushEntities() {
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.EVENTS;
	}

	@Override
	protected void checkFallDamage(final boolean onGround, final BlockState onState, final BlockPos pos) {
	}

	@Override
	public boolean isIgnoringBlockTriggers() {
		return true;
	}

	@Override
	protected float getSoundVolume() {
		return 0.0F;
	}
}
