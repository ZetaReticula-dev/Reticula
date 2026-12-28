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
 * Port of the {@code LashingPotatoHookEntity} from the 24w14potato April Fools snapshot. It flies straight at 5 blocks a
 * tick until it hits a block, sticks there, and then reels its owner in once they are further away than {@link #getLength()}.
 * The snapshot did the reeling and the reduced air drag inside {@code Player.aiStep}/{@code travelInAir} through a field
 * on the player; here the hook entity does both from its own tick (it exists on the client too), and finds its owner's
 * hook through {@link #get(Player)}, so no mixin is needed.
 */
public class LashingPotatoHook extends Projectile {
	private static final EntityDataAccessor<Boolean> DATA_IN_BLOCK = SynchedEntityData.defineId(LashingPotatoHook.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Float> DATA_LENGTH = SynchedEntityData.defineId(LashingPotatoHook.class, EntityDataSerializers.FLOAT);
	private static final double MAX_DISTANCE_SQR = 10000.0D;
	private static final double SPEED = 5.0D;
	// Keyed by the Player instance, so the integrated server's ServerPlayer and the client's LocalPlayer never collide.
	private static final Map<Player, LashingPotatoHook> HOOKS = new ConcurrentHashMap<>();

	private @Nullable Player attachedTo;

	public LashingPotatoHook(final EntityType<? extends LashingPotatoHook> type, final Level level) {
		super(type, level);
	}

	public LashingPotatoHook(final Level level, final Player player) {
		this(ReticulaEntities.LASHING_POTATO_HOOK, level);
		this.setOwner(player);
		this.setPos(player.getX(), player.getEyeY() - 0.1D, player.getZ());
		this.setDeltaMovement(player.getViewVector(1.0F).scale(SPEED));
	}

	public static @Nullable LashingPotatoHook get(final Player player) {
		return HOOKS.get(player);
	}

	// The server must not trust HOOKS alone: if it ever misses a live hook, the next use would cast a second one and
	// leave the first stuck in its block, still pulling its owner.
	public static List<? extends LashingPotatoHook> getAll(final ServerLevel level, final Player player) {
		return level.getEntities(EntityTypeTest.forClass(LashingPotatoHook.class), hook -> hook.getPlayerOwner() == player);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		entityData.define(DATA_IN_BLOCK, false);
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
		if (player != null && this.level().isClientSide() && get(player) != this) {
			this.discard();
			return;
		}
		if (player != null && (this.level().isClientSide() || !this.discardIfInvalid(player))) {
			final HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
			if (hitResult.getType() != HitResult.Type.MISS) {
				this.onHit(hitResult);
			}
			this.setPos(hitResult.getLocation());
			this.applyEffectsFromBlocks();
			if (this.isInBlock()) {
				this.reelIn(player);
			}
		} else {
			this.discard();
		}
	}

	// Copied from Player.aiStep / travelInAir in the snapshot: no fall damage while hooked, a pull toward the hook once
	// past the rope length, and 0.99/0.995 drag instead of air's 0.91/0.98. The drag is applied by rescaling the
	// velocity the player's own travel already produced this tick.
	private void reelIn(final Player player) {
		player.resetFallDistance();
		if (!player.isLocalInstanceAuthoritative()) {
			return;
		}
		if (!player.onGround() && !player.isInWater() && !player.isInLava() && !player.isFallFlying() && !player.getAbilities().flying) {
			final Vec3 velocity = player.getDeltaMovement();
			final double horizontal = (double) 0.99F / (double) 0.91F;
			final double vertical = (double) 0.995F / (double) 0.98F;
			player.setDeltaMovement(velocity.x * horizontal, velocity.y * vertical, velocity.z * horizontal);
		}
		final Vec3 toHook = this.position().subtract(player.getEyePosition());
		final double distance = toHook.length();
		final float length = this.getLength();
		if (distance > length) {
			final double pull = distance / length * 0.1D;
			player.addDeltaMovement(toHook.scale(1.0D / distance).multiply(pull, pull * 1.1D, pull));
		}
	}

	private boolean discardIfInvalid(final Player player) {
		if (!player.isRemoved() && player.isAlive() && player.isHolding(ReticulaItems.LASHING_POTATO) && !(this.distanceToSqr(player) > MAX_DISTANCE_SQR)) {
			return false;
		}
		this.discard();
		return true;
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
			final double distance = player.getEyePosition().subtract(hitResult.getLocation()).length();
			this.setLength(Math.max((float) distance * 0.5F - 3.0F, 1.5F));
		}
	}

	private void setInBlock(final boolean inBlock) {
		this.getEntityData().set(DATA_IN_BLOCK, inBlock);
	}

	private void setLength(final float length) {
		this.getEntityData().set(DATA_LENGTH, length);
	}

	public boolean isInBlock() {
		return this.getEntityData().get(DATA_IN_BLOCK);
	}

	public float getLength() {
		return this.getEntityData().get(DATA_LENGTH);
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
