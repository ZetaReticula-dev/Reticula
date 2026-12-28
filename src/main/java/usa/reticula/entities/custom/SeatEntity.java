package usa.reticula.entities.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import usa.reticula.blocks.custom.ChairBlock;
import usa.reticula.entities.ReticulaEntities;

/**
 * The invisible thing a player rides while sitting on a {@link ChairBlock} - vanilla can only put a player in the
 * sitting pose by having them ride an entity. It has no size, collision, gravity or renderer, sits exactly on the seat
 * surface, and discards itself once it has no passenger or its chair is no longer there, so it never outlives a sit.
 * Dismounting tries the space in front of the chair first, then its sides and back, like {@code AbstractMinecart}'s
 * dismount search, before falling back to standing on the seat.
 */
public class SeatEntity extends Entity {
	public SeatEntity(final EntityType<? extends SeatEntity> type, final Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public SeatEntity(final Level level, final BlockPos chairPos, final Direction facing, final double seatHeight) {
		this(ReticulaEntities.SEAT, level);
		this.setPos(chairPos.getX() + 0.5, chairPos.getY() + seatHeight, chairPos.getZ() + 0.5);
		this.setYRot(facing.toYRot());
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			return;
		}

		if (!this.isVehicle() || !(this.level().getBlockState(this.blockPosition()).getBlock() instanceof ChairBlock)) {
			this.discard();
		}
	}

	@Override
	public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
		final BlockPos chairPos = this.blockPosition();
		final Direction facing = this.level().getBlockState(chairPos).getBlock() instanceof ChairBlock
				? this.level().getBlockState(chairPos).getValue(ChairBlock.FACING)
				: this.getDirection();
		final Direction[] order = {facing, facing.getClockWise(), facing.getCounterClockWise(), facing.getOpposite()};
		for (final Direction direction : order) {
			final Vec3 location = DismountHelper.findSafeDismountLocation(passenger.getType(), this.level(), chairPos.relative(direction), true);
			if (location != null) {
				return location;
			}
		}

		return super.getDismountLocationForPassenger(passenger);
	}

	@Override
	protected void defineSynchedData(final SynchedEntityData.Builder entityData) {
	}

	@Override
	public boolean hurtServer(final ServerLevel level, final DamageSource source, final float damage) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(final ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(final ValueOutput output) {
	}
}
