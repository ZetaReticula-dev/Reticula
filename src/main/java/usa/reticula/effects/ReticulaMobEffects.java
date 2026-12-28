package usa.reticula.effects;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import usa.reticula.Reticula;

public final class ReticulaMobEffects {
	public static final Holder<MobEffect> WELL_FED = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Reticula.id("well_fed"), new WellFedEffect());
	public static final Holder<MobEffect> COZY = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Reticula.id("cozy"), new CozyEffect());

	public static void bootstrap() {
	}

	private ReticulaMobEffects() {
	}

	/** Tops saturation back up every two seconds, so a hearty meal keeps the hunger bar from draining for a good while. */
	private static final class WellFedEffect extends MobEffect {
		private WellFedEffect() {
			super(MobEffectCategory.BENEFICIAL, 0xC98A4B);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplifier) {
			return tickCount % 40 == 0;
		}

		@Override
		public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
			if (entity instanceof final Player player) {
				final int food = player.getFoodData().getFoodLevel();
				final float saturation = player.getFoodData().getSaturationLevel();
				if (saturation < food) {
					player.getFoodData().setSaturation(Math.min(food, saturation + 1.0F + amplifier));
				}
			}
			return true;
		}
	}

	/** Heals half a heart every three seconds regardless of hunger, unlike natural regeneration, which stops when you're starving. */
	private static final class CozyEffect extends MobEffect {
		private CozyEffect() {
			super(MobEffectCategory.BENEFICIAL, 0xE9B27A);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(final int tickCount, final int amplifier) {
			return tickCount % 60 == 0;
		}

		@Override
		public boolean applyEffectTick(final ServerLevel level, final LivingEntity entity, final int amplifier) {
			if (entity.getHealth() < entity.getMaxHealth()) {
				entity.heal(1.0F + amplifier);
			}
			return true;
		}
	}
}
