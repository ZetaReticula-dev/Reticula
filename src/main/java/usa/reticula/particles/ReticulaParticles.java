package usa.reticula.particles;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

import usa.reticula.Reticula;

/** Registry for every Reticula Standards particle type. Sprites are listed in assets/reticula/particles. */
public final class ReticulaParticles {
	/** Drifts up off a hot, filled cooking pot - see CookingPotBlock. */
	public static final SimpleParticleType STEAM = register("steam");

	private static SimpleParticleType register(final String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Reticula.id(name), FabricParticleTypes.simple());
	}

	public static void bootstrap() {
		// Triggers class init / registration.
	}

	private ReticulaParticles() {
	}
}
