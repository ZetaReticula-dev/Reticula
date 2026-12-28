package usa.reticula.entities.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.level.Level;

/**
 * A {@link Snowman} with 12 health.
 */
public class FrozenSnowman extends Snowman {
	public FrozenSnowman(final EntityType<? extends FrozenSnowman> type, final Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return SnowGolem.createAttributes().add(Attributes.MAX_HEALTH, 12.0);
	}
}
