package usa.reticula.components;

import java.util.function.UnaryOperator;

import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.fluid_tank.FluidTankContents;
import usa.reticula.blocks.custom.xp_tank.StoredExperience;
import usa.reticula.items.custom.forging.HandleWood;

public final class ReticulaDataComponents {
	public static final DataComponentType<HandleWood> HANDLE_WOOD = register("handle_wood",
			b -> b.persistent(HandleWood.CODEC).networkSynchronized(HandleWood.STREAM_CODEC));
	public static final DataComponentType<Integer> PIPE_PUFFS = register("pipe_puffs",
			b -> b.persistent(ExtraCodecs.POSITIVE_INT).networkSynchronized(ByteBufCodecs.VAR_INT));
	public static final DataComponentType<FluidTankContents> FLUID_TANK_CONTENTS = register("fluid_tank_contents",
			b -> b.persistent(FluidTankContents.CODEC).networkSynchronized(FluidTankContents.STREAM_CODEC));
	public static final DataComponentType<StoredExperience> STORED_EXPERIENCE = register("stored_experience",
			b -> b.persistent(StoredExperience.CODEC).networkSynchronized(StoredExperience.STREAM_CODEC));

	static {
		// Custom components aren't in vanilla's tooltip list; Fabric's registry adds the handle line to finished tools.
		ItemComponentTooltipProviderRegistry.addLast(HANDLE_WOOD);
		ItemComponentTooltipProviderRegistry.addLast(FLUID_TANK_CONTENTS);
		ItemComponentTooltipProviderRegistry.addLast(STORED_EXPERIENCE);
	}

	private static <T> DataComponentType<T> register(final String name, final UnaryOperator<DataComponentType.Builder<T>> builder) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Reticula.id(name), builder.apply(DataComponentType.builder()).build());
	}

	public static void bootstrap() {
	}

	private ReticulaDataComponents() {
	}
}
