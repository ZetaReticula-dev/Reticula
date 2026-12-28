package usa.reticula.blocks.custom.fluid_tank;

import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/** The fluid a mined tank block took with it, in droplets. An empty tank has no such component, so it stacks with new ones. */
public record FluidTankContents(FluidVariant fluid, long amount) implements TooltipProvider {
	public static final Codec<FluidTankContents> CODEC = RecordCodecBuilder.create(i -> i.group(
			FluidVariant.CODEC.fieldOf("fluid").forGetter(FluidTankContents::fluid),
			Codec.LONG.fieldOf("amount").forGetter(FluidTankContents::amount)
	).apply(i, FluidTankContents::new));
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidTankContents> STREAM_CODEC = StreamCodec.composite(
			FluidVariant.PACKET_CODEC, FluidTankContents::fluid,
			ByteBufCodecs.VAR_LONG, FluidTankContents::amount,
			FluidTankContents::new);

	@Override
	public void addToTooltip(final Item.TooltipContext context, final Consumer<Component> consumer, final TooltipFlag flag, final DataComponentGetter components) {
		consumer.accept(FluidTankBlock.contentsText(this.fluid, this.amount, FluidTankBlockEntity.CAPACITY_PER_BLOCK).withStyle(ChatFormatting.GRAY));
	}
}
