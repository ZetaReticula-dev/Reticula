package usa.reticula.entities.custom;

import com.mojang.logging.LogUtils;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import usa.reticula.entities.ReticulaEntities;
import usa.reticula.items.ReticulaItems;

/**
 * A thrown snare ball. Flies like a snowball (particles copied from {@code ThrowableBallProjectile}), but deals no damage:
 * an empty ball that hits a non-hostile mob stores the whole mob in vanilla's {@code ENTITY_DATA} component (the
 * spawn egg's format, so {@link TypedEntityData#loadInto} can rebuild it) and drops as a filled ball; a filled ball
 * lets its mob out where it lands and drops empty. A miss just drops the ball, so it's never lost.
 *
 * <p>Catching and releasing play out over a few seconds, one {@link Phase} after another. The real mob leaves the world on
 * the first tick of a catch and comes back at the end of a release's beam; in between it exists only on the ball's stack.
 * What shrinks or grows on screen is a client-side copy built from that stack ({@link #getDisplayMob()}), so a crash or
 * unload mid-animation can neither lose nor duplicate the mob.
 */
public class ThrownSnareBall extends ThrowableItemProjectile {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final EntityDataAccessor<Byte> DATA_PHASE = SynchedEntityData.defineId(ThrownSnareBall.class, EntityDataSerializers.BYTE);
	private static final EntityDataAccessor<Vector3fc> DATA_MOB_POS = SynchedEntityData.defineId(ThrownSnareBall.class, EntityDataSerializers.VECTOR3);

	/** Ticks into {@link Phase#ABSORB} and {@link Phase#RELEASE}, which share one timeline: hop back, open, beam, close. */
	public static final int OPEN_TICK = 4;
	public static final int BEAM_START_TICK = 9;
	public static final int BEAM_END_TICK = 19;
	public static final int CLOSED_TICK = 24;
	/** Ticks into {@link Phase#SHAKE}. */
	public static final int FIRST_SHAKE_TICK = 6;
	public static final int SHAKE_INTERVAL = 16;
	private static final int SHAKES = 3;
	private static final int CLICK_TICKS = 12;
	private static final int MAX_FALL_TICKS = 100;

	private static final double HOP_DRAG = 0.75;
	private static final double HOP_BACK = 0.9;
	private static final double HOP_UP = 0.9;
	private static final double FALL_GRAVITY = 0.05;
	private static final double BOUNCINESS = 0.45;
	private static final double BOUNCE_SOUND_SPEED = 0.12;
	private static final double SETTLED_SPEED = 0.06;
	private static final DustParticleOptions PEARL_DUST = new DustParticleOptions(0x2CCDB1, 0.8F);

	private int phaseTicks;
	/** Exact feet position of the mob being caught or let out; the synched copy is only float precision, for drawing. */
	private Vec3 mobPos = Vec3.ZERO;
	private @Nullable Entity displayMob;

	/** Stored and synched by ordinal, so only append. */
	public enum Phase {
		FLYING, ABSORB, FALL, SHAKE, CLICK, RELEASE;

		private static final Phase[] VALUES = values();

		private static Phase byId(final int id) {
			return id >= 0 && id < VALUES.length ? VALUES[id] : FLYING;
		}
	}

	public ThrownSnareBall(final EntityType<? extends ThrownSnareBall> type, final Level level) {
		super(type, level);
	}

	public ThrownSnareBall(final Level level, final LivingEntity owner, final ItemStack itemStack) {
		super(ReticulaEntities.SNARE_BALL, owner, level, itemStack);
	}

	public ThrownSnareBall(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
		super(ReticulaEntities.SNARE_BALL, x, y, z, level, itemStack);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
		super.defineSynchedData(entityData);
		entityData.define(DATA_PHASE, (byte) Phase.FLYING.ordinal());
		entityData.define(DATA_MOB_POS, new Vector3f());
	}

	@Override
	public void onSyncedDataUpdated(final EntityDataAccessor<?> accessor) {
		super.onSyncedDataUpdated(accessor);
		if (DATA_PHASE.equals(accessor)) {
			this.phaseTicks = 0;
		}
	}

	@Override
	protected Item getDefaultItem() {
		return ReticulaItems.RED_SNARE_BALL;
	}

	public Phase getPhase() {
		return Phase.byId(this.getEntityData().get(DATA_PHASE));
	}

	public float getPhaseTime(final float partialTicks) {
		return this.phaseTicks + partialTicks;
	}

	private void setPhase(final Phase phase) {
		this.getEntityData().set(DATA_PHASE, (byte) phase.ordinal());
		this.phaseTicks = 0;
		this.needsSync = true;
	}

	/** Where the mob stands, for drawing. */
	public Vec3 getMobPos() {
		return new Vec3(this.getEntityData().get(DATA_MOB_POS));
	}

	private void setMobPos(final Vec3 pos) {
		this.mobPos = pos;
		this.getEntityData().set(DATA_MOB_POS, pos.toVector3f());
	}

	public static boolean canCapture(final Entity entity) {
		// Vanilla marks every hostile mob with Enemy, so this is "any passive or neutral mob"; canSerialize rules out
		// types that can't be written to disk, since the ball has to save the mob.
		return entity instanceof Mob mob && !(mob instanceof Enemy) && mob.isAlive() && mob.getType().canSerialize();
	}

	@Override
	public void handleEntityEvent(final @EntityEvent.Value byte id) {
		if (id == 3) {
			final ParticleOptions particle = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(this.getItem()));
			for (int i = 0; i < 8; i++) {
				this.level().addParticle(particle, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
			}
		}
	}

	@Override
	public void tick() {
		final Phase phase = this.getPhase();
		if (phase == Phase.FLYING) {
			super.tick();
			return;
		}

		// Not super.tick(): ThrowableProjectile's would keep flying and hitting things.
		this.baseTick();
		if (this.isRemoved()) {
			return;
		}

		this.phaseTicks++;
		switch (phase) {
			case ABSORB, RELEASE -> this.drift();
			case FALL -> this.fall();
			default -> {
			}
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			this.tickPhase(serverLevel, phase);
		} else {
			this.addPhaseParticles(phase);
		}
	}

	private void drift() {
		this.move(MoverType.SELF, this.getDeltaMovement());
		this.applyEffectsFromBlocks();
		this.setDeltaMovement(this.getDeltaMovement().scale(HOP_DRAG));
	}

	private void fall() {
		this.applyGravity();
		final double impactSpeed = -this.getDeltaMovement().y;
		this.move(MoverType.SELF, this.getDeltaMovement());
		this.applyEffectsFromBlocks();
		if (!this.level().isClientSide() && this.verticalCollisionBelow && impactSpeed > BOUNCE_SOUND_SPEED) {
			this.playBallSound(SoundEvents.DECORATED_POT_INSERT_FAIL, (float) Math.min(impactSpeed, 0.6), 1.3F);
		}

		final double drag = this.isInWater() ? 0.8 : 0.98;
		final double friction = this.onGround() ? drag * 0.6 : drag;
		this.setDeltaMovement(this.getDeltaMovement().multiply(friction, drag, friction));
	}

	private void tickPhase(final ServerLevel level, final Phase phase) {
		switch (phase) {
			case ABSORB -> {
				this.playOpenAndCloseSounds(0.8F);
				if (this.phaseTicks >= CLOSED_TICK) {
					this.setDeltaMovement(Vec3.ZERO);
					this.setPhase(Phase.FALL);
				}
			}
			case FALL -> {
				if (this.onGround() && Math.abs(this.getDeltaMovement().y) < SETTLED_SPEED || this.phaseTicks >= MAX_FALL_TICKS) {
					this.setDeltaMovement(Vec3.ZERO);
					this.setPhase(Phase.SHAKE);
				}
			}
			case SHAKE -> {
				final int sinceFirst = this.phaseTicks - FIRST_SHAKE_TICK;
				if (sinceFirst >= SHAKES * SHAKE_INTERVAL) {
					this.setPhase(Phase.CLICK);
					this.playBallSound(SoundEvents.LEVER_CLICK, 0.6F, 1.5F);
					this.playBallSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.4F);
				} else if (sinceFirst >= 0 && sinceFirst % SHAKE_INTERVAL == 0) {
					this.playBallSound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 0.6F, 0.7F);
				}
			}
			case CLICK -> {
				if (this.phaseTicks >= CLICK_TICKS) {
					this.dropBall(level);
				}
			}
			case RELEASE -> {
				this.playOpenAndCloseSounds(1.3F);
				if (this.phaseTicks == BEAM_END_TICK) {
					this.letMobOut(level);
				} else if (this.phaseTicks >= CLOSED_TICK) {
					this.dropBall(level);
				}
			}
			default -> {
			}
		}
	}

	private void playOpenAndCloseSounds(final float beamPitch) {
		if (this.phaseTicks == OPEN_TICK) {
			this.playBallSound(SoundEvents.BARREL_OPEN, 0.4F, 1.7F);
		} else if (this.phaseTicks == BEAM_START_TICK) {
			this.playBallSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, beamPitch);
		} else if (this.phaseTicks == BEAM_END_TICK + 2) {
			this.playBallSound(SoundEvents.BARREL_CLOSE, 0.4F, 1.7F);
		}
	}

	private void playBallSound(final SoundEvent sound, final float volume, final float pitch) {
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, volume, pitch);
	}

	private void dropBall(final ServerLevel level) {
		this.spawnAtLocation(level, this.getItem());
		this.discard();
	}

	private void addPhaseParticles(final Phase phase) {
		final double centerY = this.getY(0.5);
		if (phase == Phase.CLICK && this.phaseTicks == 1) {
			for (int i = 0; i < 10; i++) {
				final float angle = Mth.TWO_PI * i / 10.0F;
				this.level().addParticle(ParticleTypes.WAX_ON, this.getX() + Mth.cos(angle) * 0.35, centerY + 0.2, this.getZ() + Mth.sin(angle) * 0.35,
						Mth.cos(angle) * 6.0, 6.0, Mth.sin(angle) * 6.0);
			}
			return;
		}

		if ((phase == Phase.ABSORB || phase == Phase.RELEASE) && this.phaseTicks >= BEAM_START_TICK && this.phaseTicks <= BEAM_END_TICK) {
			final EntityType<?> type = TypedEntityData.getType(this.getItem());
			final double reach = type == null ? 0.5 : type.getHeight() * 0.5;
			final Vec3 ball = new Vec3(this.getX(), centerY, this.getZ());
			final Vec3 mob = this.getMobPos().add(0.0, reach, 0.0);
			for (int i = 0; i < 3; i++) {
				final Vec3 at = ball.lerp(mob, this.random.nextDouble());
				this.level().addParticle(PEARL_DUST, at.x + this.random.nextGaussian() * 0.12, at.y + this.random.nextGaussian() * 0.12,
						at.z + this.random.nextGaussian() * 0.12, 0.0, 0.0, 0.0);
			}
		}
	}

	@Override
	protected double getDefaultGravity() {
		return this.getPhase() == Phase.FLYING ? super.getDefaultGravity() : FALL_GRAVITY;
	}

	@Override
	protected double getEntityBounciness() {
		return BOUNCINESS;
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.NONE;
	}

	/** A ball knocked off a ledge mid-catch gives the mob back where it stood instead of taking it into the void. */
	@Override
	protected void onBelowWorld() {
		if (this.level() instanceof ServerLevel serverLevel && this.getPhase() == Phase.FALL) {
			this.setPos(this.mobPos);
			this.spawnAtLocation(serverLevel, this.getItem());
		}
		super.onBelowWorld();
	}

	@Override
	protected void onHit(final HitResult hitResult) {
		super.onHit(hitResult);
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return;
		}

		final ItemStack ball = this.getItem();
		if (ball.has(DataComponents.ENTITY_DATA)) {
			this.startRelease(hitResult);
		} else if (hitResult instanceof EntityHitResult entityHit && canCapture(entityHit.getEntity())) {
			this.startCapture(ball, (Mob) entityHit.getEntity());
		} else {
			this.spawnAtLocation(serverLevel, ball);
			serverLevel.broadcastEntityEvent(this, (byte) 3);
			this.discard();
		}
	}

	private void startCapture(final ItemStack ball, final Mob mob) {
		mob.ejectPassengers();
		mob.stopRiding();
		if (mob.isLeashed()) {
			mob.dropLeash();
		}
		// Only yRot is saved, and a mob glancing sideways has a different body rotation; the shrinking copy has to match.
		mob.setYRot(mob.yBodyRot);

		final CompoundTag tag;
		try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(mob.problemPath(), LOGGER)) {
			final TagValueOutput output = TagValueOutput.createWithContext(reporter, mob.registryAccess());
			mob.saveWithoutId(output);
			tag = output.buildResult();
		}
		// Position, motion and UUID belong to where it was caught, not to the mob; the release picks fresh ones.
		tag.remove("Pos");
		tag.remove("Motion");
		tag.remove("UUID");

		final ItemStack filled = ball.copyWithCount(1);
		filled.set(DataComponents.ENTITY_DATA, TypedEntityData.of(mob.getType(), tag));
		filled.set(DataComponents.MAX_STACK_SIZE, 1);
		this.setItem(filled);
		this.setMobPos(mob.position());
		mob.discard();

		this.hopTowards(this.position().subtract(this.travelDirection().scale(HOP_BACK)).add(0.0, HOP_UP, 0.0));
		this.setPhase(Phase.ABSORB);
		this.playBallSound(SoundEvents.DECORATED_POT_INSERT_FAIL, 0.8F, 1.5F);
	}

	private void startRelease(final HitResult hitResult) {
		final Vec3 at;
		if (hitResult instanceof BlockHitResult blockHit) {
			final Direction face = blockHit.getDirection();
			final BlockPos pos = blockHit.getBlockPos().relative(face);
			at = Vec3.atBottomCenterOf(pos);
			// The ball stops with its feet on the hit point, so on a wall or ceiling part of it is inside the block.
			final double out = face.getAxis().isHorizontal() ? this.getBbWidth() * 0.5 : face == Direction.DOWN ? this.getBbHeight() : 0.0;
			this.setPos(this.position().add(face.getStepX() * out, face.getStepY() * out, face.getStepZ() * out));
		} else {
			at = hitResult instanceof EntityHitResult entityHit ? entityHit.getEntity().position() : this.position();
		}

		this.setMobPos(at);
		this.hopTowards(at.subtract(this.travelDirection().scale(HOP_BACK)).add(0.0, HOP_UP, 0.0));
		this.setPhase(Phase.RELEASE);
		this.playBallSound(SoundEvents.DECORATED_POT_INSERT_FAIL, 0.8F, 1.5F);
	}

	/** Projectiles turn yRot to face where they're going, and it stays put once the ball stops flying. */
	private Vec3 travelDirection() {
		final float yaw = this.getYRot() * Mth.DEG_TO_RAD;
		return new Vec3(Mth.sin(yaw), 0.0, Mth.cos(yaw));
	}

	/** Starts at the speed that {@link #drift()}'s drag brings to rest at the target, so both sides agree without more packets. */
	private void hopTowards(final Vec3 target) {
		this.setDeltaMovement(target.subtract(this.position()).scale(1.0 - HOP_DRAG));
	}

	private void letMobOut(final ServerLevel level) {
		final ItemStack ball = this.getItem();
		final TypedEntityData<EntityType<?>> stored = ball.get(DataComponents.ENTITY_DATA);
		if (stored == null) {
			return;
		}
		final Entity entity = stored.type().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
		if (entity == null) {
			return;
		}
		stored.loadInto(entity);
		entity.snapTo(this.mobPos.x, this.mobPos.y, this.mobPos.z, entity.getYRot(), entity.getXRot());
		entity.setDeltaMovement(Vec3.ZERO);
		level.addFreshEntity(entity);

		final ItemStack empty = ball.copyWithCount(1);
		empty.remove(DataComponents.ENTITY_DATA);
		// Not remove(): that strips the item's own default too, and a stack with no max size only holds one.
		empty.set(DataComponents.MAX_STACK_SIZE, empty.getItem().getDefaultMaxStackSize());
		this.setItem(empty);
	}

	/**
	 * Client only: a copy of the mob on the stack, never added to the world, for the renderer to shrink or grow. Made the way
	 * a spawner makes its display entity. Null when the ball is empty or the type can't be created.
	 */
	public @Nullable Entity getDisplayMob() {
		final TypedEntityData<EntityType<?>> stored = this.getItem().get(DataComponents.ENTITY_DATA);
		if (stored == null) {
			this.displayMob = null;
		} else if (this.displayMob == null) {
			final Entity mob = stored.type().create(this.level(), EntitySpawnReason.LOAD);
			if (mob != null) {
				// Clients only get entity IDs from the server, and drawing a living mob without one crashes; -1 is what BaseSpawner uses.
				mob.setId(-1);
				try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(this.problemPath(), LOGGER)) {
					mob.load(TagValueInput.create(reporter, this.registryAccess(), stored.copyTagWithoutId()));
				}
				mob.snapTo(this.getMobPos());
				if (mob instanceof LivingEntity living) {
					living.yBodyRotO = living.yBodyRot;
					living.yHeadRotO = living.yHeadRot;
				}
				this.displayMob = mob;
			}
		}
		return this.displayMob;
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.getPhase().ordinal());
		output.putInt("PhaseTicks", this.phaseTicks);
		output.store("MobPos", Vec3.CODEC, this.mobPos);
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setPhase(Phase.byId(input.getIntOr("Phase", 0)));
		this.phaseTicks = input.getIntOr("PhaseTicks", 0);
		this.setMobPos(input.read("MobPos", Vec3.CODEC).orElse(this.position()));
	}
}
