package usa.reticula.entities.custom;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootTable;

import usa.reticula.Reticula;
import usa.reticula.entities.ReticulaEntities;

/**
 * Behaves exactly like vanilla's {@code Cow} (goals, milking, sounds, attributes all come from {@link AbstractCow}),
 * minus the cow variant/sound-variant system - the moobloom has a single look, so it only needs to breed into itself.
 * Shearing is copied from {@code MushroomCow}: it turns into a plain cow and drops the {@code shearing/moobloom} loot
 * table (5 buttercups), and works from dispensers too since it goes through {@link Shearable}.
 */
public class Moobloom extends AbstractCow implements Shearable {
	public static final ResourceKey<LootTable> SHEAR_LOOT_TABLE = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("shearing/moobloom"));

	public Moobloom(final EntityType<? extends Moobloom> type, final Level level) {
		super(type, level);
	}

	@Override
	public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
		final ItemStack itemStack = player.getItemInHand(hand);
		if (itemStack.is(Items.SHEARS) && this.readyForShearing()) {
			if (this.level() instanceof ServerLevel level) {
				this.shear(level, SoundSource.PLAYERS, itemStack);
				this.gameEvent(GameEvent.SHEAR, player);
				itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}

			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public void shear(final ServerLevel level, final SoundSource soundSource, final ItemStack tool) {
		level.playSound(null, this, SoundEvents.MOOSHROOM_SHEAR, soundSource, 1.0F, 1.0F);
		this.convertTo(EntityTypes.COW, ConversionParams.single(this, false, false), cow -> {
			level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(0.5), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
			this.dropFromShearingLootTable(level, SHEAR_LOOT_TABLE, tool, (l, drop) -> {
				for (int i = 0; i < drop.getCount(); i++) {
					l.addFreshEntity(new ItemEntity(this.level(), this.getX(), this.getY(1.0), this.getZ(), drop.copyWithCount(1)));
				}
			});
		});
	}

	@Override
	public boolean readyForShearing() {
		return !this.isBaby();
	}

	@Override
	public @Nullable Moobloom getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
		return ReticulaEntities.MOOBLOOM.create(level, EntitySpawnReason.BREEDING);
	}
}
