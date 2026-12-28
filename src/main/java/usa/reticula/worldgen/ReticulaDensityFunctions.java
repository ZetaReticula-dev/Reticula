package usa.reticula.worldgen;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;

import usa.reticula.Reticula;

/** The mod's density function types, used by the noise settings files under {@code data}. */
public final class ReticulaDensityFunctions {
	private ReticulaDensityFunctions() {
	}

	/** Must run before datapacks load, or the End's noise settings can't be read. */
	public static void bootstrap() {
		register("end_cell_weight", EndCellWeightFunction.CODEC);
	}

	private static void register(final String name, final MapCodec<? extends DensityFunction> codec) {
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Reticula.id(name), codec);
	}
}
