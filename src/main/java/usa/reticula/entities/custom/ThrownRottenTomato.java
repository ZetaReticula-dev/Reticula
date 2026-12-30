package usa.reticula.entities.custom;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

import usa.reticula.entities.ReticulaEntities;
import usa.reticula.items.ReticulaItems;

/** A thrown rotten tomato: splats on whatever it hits. Like a snowball it does no damage, only a nudge. */
public class ThrownRottenTomato extends ThrowableItemProjectile {
	public ThrownRottenTomato(final EntityType<? extends ThrownRottenTomato> type, final Level level) {
		super(type, level);
	}

	public ThrownRottenTomato(final Level level, final LivingEntity owner, final ItemStack itemStack) {
		super(ReticulaEntities.ROTTEN_TOMATO, owner, level, itemStack);
	}

	public ThrownRottenTomato(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
		super(ReticulaEntities.ROTTEN_TOMATO, x, y, z, level, itemStack);
	}

	@Override
	protected Item getDefaultItem() {
		return ReticulaItems.ROTTEN_TOMATO;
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
	protected void onHitEntity(final EntityHitResult hitResult) {
		super.onHitEntity(hitResult);
		hitResult.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
	}

	@Override
	protected void onHit(final HitResult hitResult) {
		super.onHit(hitResult);
		if (this.level() instanceof ServerLevel serverLevel) {
			serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.NEUTRAL, 0.6F, 1.3F);
			serverLevel.broadcastEntityEvent(this, (byte) 3);
			this.discard();
		}
	}
}
