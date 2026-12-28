package usa.reticula.worldgen;

import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

import usa.reticula.Reticula;

/**
 * Keys for the mod's biomes. Each biome itself is a hand-written datapack file under
 * {@code data/reticula/worldgen/biome}, like vanilla's. The alien End biomes are laid out in the outer End by
 * {@link EndBiomeCells} through {@code TheEndBiomeSourceCellsMixin}, each owning whole cells from peak to rim.
 *
 * <p>They are still registered with Fabric's {@link TheEndBiomes}, only as the midlands and barrens of themselves. Fabric
 * never picks those (it never picks the biomes as highlands), but registering adds them to the End biome source's
 * possible-biome set, which the feature sorter needs, or their trees and plants would never generate.
 */
public final class ReticulaBiomes {
	public static final ResourceKey<Biome> QUELLMIRE = ResourceKey.create(Registries.BIOME, Reticula.id("quellmire"));
	public static final ResourceKey<Biome> HALO_EXPANSE = ResourceKey.create(Registries.BIOME, Reticula.id("halo_expanse"));
	public static final ResourceKey<Biome> VESH_COILS = ResourceKey.create(Registries.BIOME, Reticula.id("vesh_coils"));

	public static void bootstrap() {
		EndBiomeCells.bootstrap();
		addOuterEndBiome(QUELLMIRE);
		addOuterEndBiome(HALO_EXPANSE);
		addOuterEndBiome(VESH_COILS);
	}

	private static void addOuterEndBiome(final ResourceKey<Biome> biome) {
		TheEndBiomes.addMidlandsBiome(biome, biome, 1.0);
		TheEndBiomes.addBarrensBiome(biome, biome, 1.0);
	}

	private ReticulaBiomes() {
	}
}
