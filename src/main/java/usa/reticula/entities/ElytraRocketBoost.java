package usa.reticula.entities;

/**
 * Implemented on {@code LivingEntity} by {@code LivingEntityElytraRocketMixin}. The rocket knows it is boosting someone
 * but the glider's damage tick lives on the entity, so the rocket stamps the entity each tick it pushes it.
 */
public interface ElytraRocketBoost {
	void reticula$markRocketBoosted();
}
