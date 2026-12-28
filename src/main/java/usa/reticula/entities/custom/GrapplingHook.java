package usa.reticula.entities.custom;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import usa.reticula.entities.ReticulaEntities;
import usa.reticula.items.ReticulaItems;

/**
 * The grappling hook's projectile. Built on {@link LashingPotatoHook}'s skeleton (straight flight, sticks in blocks, the
 * hook exists on both sides and finds its owner through {@link #get(Player)}), but the owner swings on it as a pendulum
 * instead of being reeled in by a spring:
 * <ul>
 * <li>The rope is an inextensible constraint. Each tick the owner's outward radial velocity is removed, keeping the
 * tangential part, so gravity turns into swing speed instead of being cancelled.</li>
 * <li>While swinging, air drag is nearly lifted so momentum carries through the arc.</li>
 * <li>Movement input pumps the swing along the look direction, strongest at the bottom of the arc.</li>
 * <li>Jump reels in, sneak lets rope out.</li>
 * <li>Letting go of use flings the owner along their swing and keeps drag low for a moment, so a well-timed release
 * carries into the next swing.</li>
 * </ul>
 * Physics only run where the owner's movement is authoritative (the owning client), like the lashing potato's pull,
 * so the swing has no network latency. Everything here works through the hook's own tick, so no mixin is needed.
 */
public class GrapplingHook extends Projectile {
	private static final EntityDataAccessor<Boolean> DATA_IN_BLOCK = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_RELEASED = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> DATA_LENGTH = SynchedEntityData.defineId(GrapplingHook.class, EntityDataSerializers.FLOAT);
	private static final double SPEED = 4.0D;
	private static final int MAX_FLIGHT_TICKS = 16;
	private static final int MAX_RELEASED_TICKS = 60;
	private static final double MAX_DISTANCE_SQR = 96.0D * 96.0D;
	private static final double MIN_LENGTH = 2.0D;
	private static final double MAX_LENGTH = 64.0D;
	// Attaching at a bit less than the current distance gives a small tug when the rope bites, like a web line.
	private static final double ATTACH_LENGTH_FACTOR = 0.85D;
	private static final double MAX_TUG_PER_TICK = 0.6D;
	private static final double REEL_IN_PER_TICK = 0.4D;
	private static final double REEL_OUT_PER_TICK = 0.3D;
	// Effective drag while swinging and just after release, in place of air's 0.91 horizontal / 0.98 vertical.
	private static final double SWING_DRAG = 0.995D;
	private static final double RELEASED_HORIZONTAL_DRAG = 0.98D;
	private static final double PUMP_ACCELERATION = 0.025D;
	private static final double PUMP_BOTTOM_BONUS = 0.035D;
	private static final double MAX_PUMP_SPEED = 1.8D;
	private static final double MAX_SPEED = 2.6D;
	private static final double RELEASE_BOOST = 1.12D;
	private static final double RELEASE_LIFT_PER_SPEED = 0.3D;
	private static final double MAX_RELEASE_LIFT = 0.45D;
	// Keyed by the Player instance, so the integrated server's ServerPlayer and the client's LocalPlayer never collide.
	private static final Map<Player, GrapplingHook> HOOKS = new ConcurrentHashMap<>();

	private @Nullable Player attachedTo;
	private double ropeLength = -1.0D;
	private int flightTicks;
	private int releasedTicks;
	private double lastOwnerY;

	public GrapplingHook(final EntityType<? extends GrapplingHook> type, final Level level) {
		super(type, level);
	}

	public GrapplingHook(final Level level, final Player player) {
		this(ReticulaEntities.GRAPPLING_HOOK, level);
		this.setOwner(player);
		this.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
		this.setDeltaMovement(player.getViewVector(1.0F).scale(SPEED));
	}

	public static @Nullable GrapplingHook get(final Player player) {
		return HOOKS.get(player);
	}

	// As with LashingPotatoHook.getAll: the server must not trust HOOKS alone, or a missed hook would keep pulling.
	public static List<? extends GrapplingHook> getAll(final ServerLevel level, final Player player) {
		return level.getEntities(EntityTypeTest.forClass(GrapplingHook.class), hook -> hook.getPlayerOwner() == player);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		entityData.define(DATA_IN_BLOCK, false);
		entityData.define(DATA_RELEASED, false);
		entityData.define(DATA_LENGTH, 0.0F);
	}

	@Override
	public boolean shouldRenderAtSqrDistance(final double distance) {
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		final Player player = this.getPlayerOwner();
		if (player == null || this.level().isClientSide() && get(player) != this || this.discardIfInvalid(player)) {
			this.discard();
			return;
		}
		if (this.isReleased()) {
			this.carryMomentum(player);
			return;
		}
		if (!this.isInBlock()) {
			this.flightTicks++;
			final HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
			if (hitResult.getType() != HitResult.Type.MISS) {
				this.onHit(hitResult);
			}
			this.setPos(hitResult.getLocation());
			this.applyEffectsFromBlocks();
		}
		if (this.isInBlock()) {
			this.swing(player);
		}
	}

	private boolean discardIfInvalid(final Player player) {
		if (player.isRemoved() || !player.isAlive() || this.distanceToSqr(player) > MAX_DISTANCE_SQR) {
			return true;
		}
		if (this.isReleased()) {
			return this.releasedTicks > MAX_RELEASED_TICKS || player.onGround() || player.isInWater() || player.isInLava();
		}
		if (!player.isUsingItem() || !player.getUseItem().is(ReticulaItems.GRAPPLING_HOOK)) {
			return true;
		}
		return !this.isInBlock() && this.flightTicks > MAX_FLIGHT_TICKS;
	}

	private void swing(final Player player) {
		player.resetFallDistance();
		if (!player.isLocalInstanceAuthoritative()) {
			// Burning (or any damage) marks the player hurt, and the server then sends its own velocity to the client. The
			// server never runs the swing, so that velocity is stale (usually a long fall) and would yank the swinger
			// downward; keep it in step with what the client last reported.
			if (player instanceof final ServerPlayer serverPlayer) {
				serverPlayer.setDeltaMovement(serverPlayer.getKnownMovement());
			}
			return;
		}
		if (this.ropeLength < 0.0D) {
			this.ropeLength = this.getLength();
		}
		if (player.isJumping()) {
			this.ropeLength = Math.max(MIN_LENGTH, this.ropeLength - REEL_IN_PER_TICK);
		} else if (player.isShiftKeyDown()) {
			this.ropeLength = Math.min(MAX_LENGTH, this.ropeLength + REEL_OUT_PER_TICK);
		}

		final boolean airborne = isAirborne(player);
		Vec3 velocity = player.getDeltaMovement();
		if (airborne) {
			velocity = cancelAirDrag(velocity, SWING_DRAG, SWING_DRAG);
		}

		final Vec3 rel = player.getEyePosition().subtract(this.position());
		final double distance = rel.length();
		if (distance < 1.0E-4D) {
			player.setDeltaMovement(velocity);
			return;
		}
		final Vec3 radial = rel.scale(1.0D / distance);
		final boolean taut = distance >= this.ropeLength - 0.05D;

		if (taut && airborne) {
			velocity = velocity.add(this.pump(player, radial, velocity));
		}

		final Vec3 next = rel.add(velocity);
		final double nextDistance = next.length();
		if (nextDistance > this.ropeLength) {
			// The rope only resists stretching: drop the outward part of the velocity, keep the swing.
			final double outward = velocity.dot(radial);
			final Vec3 tangential = outward > 0.0D ? velocity.subtract(radial.scale(outward)) : velocity;
			// If the owner is past the rope's length (just attached, or reeling in), close the gap a little each tick.
			final double targetLength = Math.max(this.ropeLength, distance - MAX_TUG_PER_TICK);
			final Vec3 target = rel.add(tangential);
			velocity = target.scale(targetLength / target.length()).subtract(rel);
		}

		final double speed = velocity.length();
		if (speed > MAX_SPEED) {
			velocity = velocity.scale(MAX_SPEED / speed);
		}
		player.setDeltaMovement(velocity);
	}

	// Pushes along the look direction, flattened onto the swing sphere. Strongest at the bottom of the arc and only up
	// to a speed, so pumping builds a swing quickly but gravity still decides how high it goes.
	private Vec3 pump(final Player player, final Vec3 radial, final Vec3 velocity) {
		final float forward = Math.signum(player.zza);
		final float strafe = Math.signum(player.xxa);
		if (forward == 0.0F && strafe == 0.0F) {
			return Vec3.ZERO;
		}
		final Vec3 look = player.getViewVector(1.0F);
		final float yaw = player.getYRot() * Mth.DEG_TO_RAD;
		final Vec3 left = new Vec3(Mth.cos(yaw), 0.0D, Mth.sin(yaw));
		Vec3 wish = look.scale(forward).add(left.scale(strafe));
		wish = wish.subtract(radial.scale(wish.dot(radial)));
		final double wishLength = wish.length();
		if (wishLength < 1.0E-4D) {
			return Vec3.ZERO;
		}
		wish = wish.scale(1.0D / wishLength);
		if (velocity.dot(wish) > MAX_PUMP_SPEED) {
			return Vec3.ZERO;
		}
		final double bottom = Math.max(0.0D, -radial.y);
		return wish.scale(PUMP_ACCELERATION + PUMP_BOTTOM_BONUS * bottom * bottom);
	}

	private void carryMomentum(final Player player) {
		this.releasedTicks++;
		// Fall distance counts from the top of the release arc, not from wherever the swing started.
		if (player.getY() >= this.lastOwnerY) {
			player.resetFallDistance();
		}
		this.lastOwnerY = player.getY();
		if (player.isLocalInstanceAuthoritative() && isAirborne(player)) {
			player.setDeltaMovement(cancelAirDrag(player.getDeltaMovement(), RELEASED_HORIZONTAL_DRAG, 0.98D));
		}
	}

	/**
	 * Called from {@code GrapplingHookItem.releaseUsing} on both sides. A hook still in flight just retracts; an attached
	 * one flings its owner and stays around, invisible, to carry their momentum until they land.
	 */
	public void release(final Player player) {
		if (!this.isInBlock()) {
			this.discard();
			return;
		}
		this.setReleased(true);
		this.lastOwnerY = player.getY();
		if (player.isLocalInstanceAuthoritative() && isAirborne(player)) {
			final Vec3 velocity = player.getDeltaMovement();
			final double lift = Math.min(MAX_RELEASE_LIFT, velocity.horizontalDistance() * RELEASE_LIFT_PER_SPEED);
			player.setDeltaMovement(velocity.scale(RELEASE_BOOST).add(0.0D, lift, 0.0D));
		}
	}

	private static boolean isAirborne(final Player player) {
		return !player.onGround() && !player.isInWater() && !player.isInLava() && !player.isFallFlying() && !player.getAbilities().flying;
	}

	// The owner's own travel applies 0.91/0.98 air drag every tick; rescaling here swaps that for the given drag, the
	// same trick LashingPotatoHook uses for its reduced drag.
	private static Vec3 cancelAirDrag(final Vec3 velocity, final double horizontalDrag, final double verticalDrag) {
		final double horizontal = horizontalDrag / (double) 0.91F;
		final double vertical = verticalDrag / (double) 0.98F;
		return new Vec3(velocity.x * horizontal, velocity.y * vertical, velocity.z * horizontal);
	}

	@Override
	protected boolean canHitEntity(final Entity entity) {
		return false;
	}

	@Override
	protected void onHitBlock(final BlockHitResult hitResult) {
		super.onHitBlock(hitResult);
		this.setDeltaMovement(Vec3.ZERO);
		this.setInBlock(true);
		final Player player = this.getPlayerOwner();
		if (player != null) {
			final double distance = player.getEyePosition().distanceTo(hitResult.getLocation());
			this.setLength((float) Math.clamp(distance * ATTACH_LENGTH_FACTOR, MIN_LENGTH, MAX_LENGTH));
		}
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.LEAD_TIED, SoundSource.NEUTRAL, 1.0F,
				1.2F + this.random.nextFloat() * 0.2F);
	}

	private void setInBlock(final boolean inBlock) {
		this.getEntityData().set(DATA_IN_BLOCK, inBlock);
	}

	private void setReleased(final boolean released) {
		this.getEntityData().set(DATA_RELEASED, released);
	}

	private void setLength(final float length) {
		this.getEntityData().set(DATA_LENGTH, length);
	}

	public boolean isInBlock() {
		return this.getEntityData().get(DATA_IN_BLOCK);
	}

	public boolean isReleased() {
		return this.getEntityData().get(DATA_RELEASED);
	}

	public float getLength() {
		return this.getEntityData().get(DATA_LENGTH);
	}

	// The owning client's reeled length, which the server never sees; other viewers fall back to the attach length.
	public double getRopeLength() {
		return this.ropeLength < 0.0D ? this.getLength() : this.ropeLength;
	}

	@Override
	protected MovementEmission getMovementEmission() {
		return MovementEmission.NONE;
	}

	@Override
	public void remove(final RemovalReason reason) {
		this.updateOwnerInfo(false);
		super.remove(reason);
	}

	@Override
	public void onClientRemoval() {
		this.updateOwnerInfo(false);
	}

	@Override
	public void setOwner(final @Nullable Entity owner) {
		super.setOwner(owner);
		this.updateOwnerInfo(true);
	}

	private void updateOwnerInfo(final boolean attached) {
		if (attached) {
			final Player player = this.getPlayerOwner();
			if (player != null) {
				this.attachedTo = player;
				HOOKS.put(player, this);
			}
		} else if (this.attachedTo != null) {
			HOOKS.remove(this.attachedTo, this);
			this.attachedTo = null;
		}
	}

	public @Nullable Player getPlayerOwner() {
		return this.getOwner() instanceof final Player player ? player : null;
	}

	@Override
	public boolean canUsePortal(final boolean ignorePassenger) {
		return false;
	}

	@Override
	public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity serverEntity) {
		final Entity owner = this.getOwner();
		return new ClientboundAddEntityPacket(this, serverEntity, owner == null ? this.getId() : owner.getId());
	}

	@Override
	public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
		super.recreateFromPacket(packet);
		if (this.getPlayerOwner() == null) {
			this.discard();
		}
	}
}
