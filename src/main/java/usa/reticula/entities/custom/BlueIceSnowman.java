package usa.reticula.entities.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

/**
 * A {@link FrozenSnowman} with 20 health whose attack ice balls hit twice as hard.
 */
public class BlueIceSnowman extends FrozenSnowman {
	public BlueIceSnowman(final EntityType<? extends BlueIceSnowman> type, final Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return SnowGolem.createAttributes().add(Attributes.MAX_HEALTH, 20.0);
	}

	@Override
	protected Projectile createAttackBall(final ServerLevel level, final ItemStack itemStack) {
		return new HeavyIceBall(level, this, itemStack);
	}

	@Override
	protected SoundEvent getIceRepairSound() {
		return SoundEvents.BLUE_ICE.placeSound().orElseThrow().value();
	}

	/**
	 * The snowman's attack ice ball (passes through vanilla snow golems, vanilla {@code ICE_BALL} entity type), hitting
	 * twice as hard.
	 */
	private static final class HeavyIceBall extends SnowmanIceBall {
		private static final int DAMAGE_MULTIPLIER = 2;

		private HeavyIceBall(final Level level, final LivingEntity mob, final ItemStack itemStack) {
			super(level, mob, itemStack, false);
		}

		@Override
		protected int getDamage(final EntityHitResult hitResult) {
			return super.getDamage(hitResult) * DAMAGE_MULTIPLIER;
		}
	}
}
