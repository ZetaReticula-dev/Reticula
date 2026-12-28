package usa.reticula.blocks.custom.pipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a tank that was picked up still holds.
 *
 * @param amount in droplets, of which 81,000 make a bucket
 */
public record StoredFluid(FluidVariant fluid, long amount) {
	public static final Codec<StoredFluid> CODEC = RecordCodecBuilder.create(fields -> fields.group(
			FluidVariant.CODEC.fieldOf("fluid").forGetter(StoredFluid::fluid),
			Codec.LONG.fieldOf("amount").forGetter(StoredFluid::amount)).apply(fields, StoredFluid::new));
	static final StreamCodec<RegistryFriendlyByteBuf, StoredFluid> STREAM_CODEC = StreamCodec.composite(FluidVariant.PACKET_CODEC, StoredFluid::fluid,
			ByteBufCodecs.VAR_LONG, StoredFluid::amount, StoredFluid::new);
}
