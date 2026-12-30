package usa.reticula.items.custom.client;

import com.mojang.serialization.MapCodec;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.jspecify.annotations.Nullable;

import usa.reticula.Reticula;
import usa.reticula.blocks.custom.smelting.MoltenMetalFluid;
import usa.reticula.items.custom.CopperCanItem;

/** Colours the fluid layer of a copper can's icon, for fluids without a sprite of their own. */
public final class CanFluidTint implements ItemTintSource {
	public static final CanFluidTint INSTANCE = new CanFluidTint();
	public static final MapCodec<CanFluidTint> MAP_CODEC = MapCodec.unit(INSTANCE);

	static {
		Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Reticula.id("can_fluid"), MAP_CODEC);
	}

	@Override
	public int calculate(final ItemStack stack, final @Nullable ClientLevel level, final @Nullable LivingEntity owner) {
		final FluidVariant fluid = CopperCanItem.fluid(stack);
		if (fluid.getFluid() instanceof final MoltenMetalFluid molten) {
			return 0xFF000000 | molten.metal().color();
		}
		return fluid.isBlank() ? -1 : 0xFF000000 | FluidVariantRendering.getColor(fluid);
	}

	@Override
	public MapCodec<CanFluidTint> type() {
		return MAP_CODEC;
	}

	/** Loads the class, which registers it. */
	public static void bootstrap() {
	}
}
