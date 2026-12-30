package usa.reticula.items.custom;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;

import usa.reticula.items.ReticulaItems;

/** The horned turtle shell breathes like the plain one: {@code Player.turtleHelmetTick} only looks for vanilla's item. */
public final class HornedHelmetEvents {
	private HornedHelmetEvents() {}

	public static void bootstrap() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (final ServerPlayer player : server.getPlayerList().getPlayers()) {
				if (player.getItemBySlot(EquipmentSlot.HEAD).is(ReticulaItems.HORNED_TURTLE_HELMET) && !player.isEyeInFluid(FluidTags.WATER)) {
					player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 200, 0, false, false, true));
				}
			}
		});
	}
}
