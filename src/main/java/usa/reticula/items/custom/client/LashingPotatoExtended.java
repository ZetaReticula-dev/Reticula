package usa.reticula.items.custom.client;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.MapCodec;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import usa.reticula.entities.custom.LashingPotatoHook;

/**
 * Item model condition for the extended lashing potato texture while its hook is out - the data-driven stand-in for
 * the snapshot's {@code lashing_potato_extended} model predicate, shaped like vanilla's {@code FishingRodCast}.
 */
public record LashingPotatoExtended() implements ConditionalItemModelProperty {
	public static final MapCodec<LashingPotatoExtended> MAP_CODEC = MapCodec.unit(new LashingPotatoExtended());

	@Override
	public boolean get(final ItemStack itemStack, final @Nullable ClientLevel level, final @Nullable LivingEntity owner, final int seed,
			final ItemDisplayContext displayContext) {
		return owner instanceof final Player player && LashingPotatoHook.get(player) != null;
	}

	@Override
	public MapCodec<LashingPotatoExtended> type() {
		return MAP_CODEC;
	}
}
