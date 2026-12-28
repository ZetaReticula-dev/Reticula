package usa.reticula.blocks.custom.xp_tank;

import java.util.function.Consumer;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ConsumableListener;
import net.minecraft.world.item.component.TooltipProvider;
import net.minecraft.world.level.Level;

/**
 * Experience points held by an XP bottle or a mined XP tank. An empty tank has no such component, so it stacks with new ones.
 * Drinking works like vanilla's {@code OminousBottleAmplifier}: the component itself listens for the item being consumed.
 */
public record StoredExperience(int points) implements ConsumableListener, TooltipProvider {
	public static final Codec<StoredExperience> CODEC = ExtraCodecs.POSITIVE_INT.xmap(StoredExperience::new, StoredExperience::points);
	public static final StreamCodec<ByteBuf, StoredExperience> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(StoredExperience::new, StoredExperience::points);

	public static StoredExperience ofLevels(final int levels) {
		return new StoredExperience((int) ExperienceMath.pointsForLevel(levels));
	}

	public static MutableComponent text(final int points) {
		final int levels = ExperienceMath.levelForPoints(points);
		return levels == 1
				? Component.translatable("tooltip.reticula.stored_experience.one", points)
				: Component.translatable("tooltip.reticula.stored_experience", levels, points);
	}

	@Override
	public void onConsume(final Level level, final LivingEntity user, final ItemStack stack, final Consumable consumable) {
		if (user instanceof final ServerPlayer player) {
			ExperienceMath.addPoints(player, this.points);
			level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F);
		}
	}

	@Override
	public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> consumer, final TooltipFlag flag, final DataComponentGetter components) {
		consumer.accept(text(this.points).withStyle(ChatFormatting.GREEN));
	}
}
