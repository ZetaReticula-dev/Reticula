package usa.reticula.mixin;

import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import usa.reticula.items.ReticulaItems;

/**
 * Makes glow squids bucketable the same way vanilla fish/axolotls are: caught with a water bucket, and released
 * later with their name, health, and active potion effects intact. Vanilla's {@code saveDefaultDataToBucketTag}
 * only covers the no-AI/silent/glowing/invulnerable/persistence/health flags, so active effects are stored
 * separately here using the same codec {@link LivingEntity} itself uses to save them.
 */
@Mixin(GlowSquid.class)
public abstract class GlowSquidBucketableMixin implements Bucketable {
	@Unique
	private static final EntityDataAccessor<Boolean> reticula$FROM_BUCKET =
			SynchedEntityData.defineId(GlowSquid.class, EntityDataSerializers.BOOLEAN);

	@Inject(method = "defineSynchedData", at = @At("TAIL"))
	private void reticula$defineFromBucket(final SynchedEntityData.Builder entityData, final CallbackInfo ci) {
		entityData.define(reticula$FROM_BUCKET, false);
	}

	@Override
	public boolean fromBucket() {
		return ((GlowSquid) (Object) this).getEntityData().get(reticula$FROM_BUCKET);
	}

	@Override
	public void setFromBucket(final boolean fromBucket) {
		((GlowSquid) (Object) this).getEntityData().set(reticula$FROM_BUCKET, fromBucket);
	}

	@Override
	public void saveToBucketTag(final ItemStack bucket) {
		Mob self = (Mob) (Object) this;
		Bucketable.saveDefaultDataToBucketTag(self, bucket);

		List<MobEffectInstance> effects = List.copyOf(((LivingEntity) self).getActiveEffects());
		if (!effects.isEmpty()) {
			CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket,
					tag -> tag.store("ActiveEffects", MobEffectInstance.CODEC.listOf(), effects));
		}
	}

	@Override
	public void loadFromBucketTag(final CompoundTag tag) {
		Mob self = (Mob) (Object) this;
		Bucketable.loadDefaultDataFromBucketTag(self, tag);
		tag.read("ActiveEffects", MobEffectInstance.CODEC.listOf())
				.ifPresent(effects -> effects.forEach(effect -> ((LivingEntity) self).forceAddEffect(effect, null)));
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(ReticulaItems.GLOW_SQUID_BUCKET);
	}

	@Override
	public SoundEvent getPickupSound() {
		return SoundEvents.BUCKET_FILL_FISH;
	}
}
