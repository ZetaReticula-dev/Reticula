package usa.reticula;

import java.util.List;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;

import usa.reticula.generator.ReticulaBlockLootTableProvider;
import usa.reticula.generator.ReticulaBlockModelProvider;
import usa.reticula.generator.ReticulaBlockTagProvider;
import usa.reticula.generator.ReticulaItemModelProvider;
import usa.reticula.generator.ReticulaRecipeProvider;
import usa.reticula.items.ReticulaItems;
import usa.reticula.worldgen.ReticulaBiomes;

public class ReticulaDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(ReticulaItemModelProvider::new);
		pack.addProvider(ReticulaBlockModelProvider::new);
		pack.addProvider(ReticulaBlockTagProvider::new);
		pack.addProvider(ReticulaRecipeProvider::new);
		pack.addProvider(ReticulaBlockLootTableProvider::new);
	}

	@Override
	public void buildRegistry(final RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.BIOME, ReticulaDataGenerator::bootstrapBiomePlaceholders);
	}

	// Fabric's TheEndBiomes puts our keys in the End biome source, so datagen's registry lookup needs them to exist.
	// The real biomes are the hand-written JSON; no provider writes these stand-ins out.
	private static void bootstrapBiomePlaceholders(final BootstrapContext<Biome> context) {
		final Biome placeholder = new Biome.BiomeBuilder()
				.temperature(0.5F)
				.downfall(0.5F)
				.specialEffects(new BiomeSpecialEffects.Builder().waterColor(0x3F76E4).build())
				.mobSpawnSettings(MobSpawnSettings.EMPTY)
				.generationSettings(BiomeGenerationSettings.EMPTY)
				.build();
		context.register(ReticulaBiomes.QUELLMIRE, placeholder);
		context.register(ReticulaBiomes.HALO_EXPANSE, placeholder);
		context.register(ReticulaBiomes.VESH_COILS, placeholder);
	}
}
