package usa.reticula.worldgen;

import java.util.function.Predicate;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import usa.reticula.Reticula;

/**
 * Resource keys for Reticula Standards worldgen features. Each key's actual {@code minecraft:tree} config is a
 * hand-written datapack file under {@code data/reticula/worldgen/feature}, the same way the mod's
 * block/item models are mostly hand-written JSON rather than generated - see apple_tree.json.
 */
public final class ReticulaConfiguredFeatures {
	public static final ResourceKey<Feature> APPLE_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("apple_tree"));
	public static final ResourceKey<Feature> APPLE_TREE_FANCY = ResourceKey.create(Registries.FEATURE, Reticula.id("apple_tree_fancy"));
	public static final ResourceKey<PlacedFeature> TREES_APPLE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_apple"));
	public static final ResourceKey<PlacedFeature> TREES_APPLE_FANCY = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_apple_fancy"));
	public static final ResourceKey<PlacedFeature> TREES_APPLE_PLAINS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_apple_plains"));
	public static final ResourceKey<PlacedFeature> TREES_APPLE_FANCY_PLAINS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_apple_fancy_plains"));
	public static final ResourceKey<Feature> SNAPNUT_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("snapnut_tree"));
	public static final ResourceKey<PlacedFeature> TREES_SNAPNUT = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_snapnut"));
	public static final ResourceKey<PlacedFeature> TREES_SNAPNUT_JUNGLE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("trees_snapnut_jungle"));
	public static final ResourceKey<Feature> WILD_HEMP = ResourceKey.create(Registries.FEATURE, Reticula.id("wild_hemp"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_HEMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_hemp"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_CABBAGES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_cabbages"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_LETTUCE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_lettuce"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_ONIONS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_onions"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TOMATOES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_tomatoes"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_CARROTS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_carrots"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_POTATOES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_potatoes"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_BEETROOTS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_beetroots"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_RICE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_rice"));
	public static final ResourceKey<Feature> REEDS_SHALLOW = ResourceKey.create(Registries.FEATURE, Reticula.id("reeds_shallow"));
	public static final ResourceKey<Feature> REEDS_DEEP = ResourceKey.create(Registries.FEATURE, Reticula.id("reeds_deep"));
	public static final ResourceKey<PlacedFeature> PATCH_REEDS_SHALLOW = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_reeds_shallow"));
	public static final ResourceKey<PlacedFeature> PATCH_REEDS_DEEP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_reeds_deep"));
	public static final ResourceKey<Feature> LOOSE_ROCK = ResourceKey.create(Registries.FEATURE, Reticula.id("loose_rock"));
	public static final ResourceKey<Feature> LOOSE_FLINT = ResourceKey.create(Registries.FEATURE, Reticula.id("loose_flint"));
	public static final ResourceKey<PlacedFeature> PATCH_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_LOOSE_FLINT = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_loose_flint"));
	public static final ResourceKey<PlacedFeature> PATCH_LOOSE_ROCK_ROCKY = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_loose_rock_rocky"));
	public static final ResourceKey<PlacedFeature> PATCH_LOOSE_FLINT_GRAVEL = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_loose_flint_gravel"));
	public static final ResourceKey<PlacedFeature> CAVE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("cave_loose_rock"));
	public static final ResourceKey<PlacedFeature> CAVE_DEEPSLATE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("cave_deepslate_loose_rock"));
	public static final ResourceKey<PlacedFeature> OAK_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("oak_stump"));
	public static final ResourceKey<PlacedFeature> OAK_STUMP_PLAINS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("oak_stump_plains"));
	public static final ResourceKey<PlacedFeature> BIRCH_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("birch_stump"));
	public static final ResourceKey<PlacedFeature> SPRUCE_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("spruce_stump"));
	public static final ResourceKey<PlacedFeature> JUNGLE_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("jungle_stump"));
	public static final ResourceKey<PlacedFeature> ACACIA_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("acacia_stump"));
	public static final ResourceKey<PlacedFeature> DARK_OAK_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("dark_oak_stump"));
	public static final ResourceKey<PlacedFeature> CHERRY_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("cherry_stump"));
	public static final ResourceKey<PlacedFeature> PALE_OAK_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("pale_oak_stump"));
	public static final ResourceKey<PlacedFeature> MANGROVE_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("mangrove_stump"));
	public static final ResourceKey<PlacedFeature> POPLAR_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("poplar_stump"));
	public static final ResourceKey<PlacedFeature> CRIMSON_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("crimson_stump"));
	public static final ResourceKey<PlacedFeature> WARPED_STUMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("warped_stump"));
	public static final ResourceKey<PlacedFeature> FALLEN_ACACIA_TREE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("fallen_acacia_tree"));
	public static final ResourceKey<PlacedFeature> FALLEN_DARK_OAK_TREE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("fallen_dark_oak_tree"));
	public static final ResourceKey<PlacedFeature> FALLEN_CHERRY_TREE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("fallen_cherry_tree"));
	public static final ResourceKey<PlacedFeature> FALLEN_PALE_OAK_TREE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("fallen_pale_oak_tree"));
	public static final ResourceKey<PlacedFeature> ANDESITE_BOULDER = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("andesite_boulder"));
	public static final ResourceKey<PlacedFeature> MOSSY_BOULDER = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("mossy_boulder"));
	public static final ResourceKey<PlacedFeature> SANDSTONE_BOULDER = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("sandstone_boulder"));
	public static final ResourceKey<PlacedFeature> COBBLESTONE_BOULDER = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("cobblestone_boulder"));
	public static final ResourceKey<PlacedFeature> PATCH_MOSSY_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_mossy_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_SANDSTONE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_sandstone_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_RED_SANDSTONE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_red_sandstone_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_END_STONE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_end_stone_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_BLACKSTONE_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_blackstone_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_TWIGS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_twigs"));
	public static final ResourceKey<PlacedFeature> PATCH_BONE_PILE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_bone_pile"));
	public static final ResourceKey<PlacedFeature> PATCH_BONE_PILE_NETHER = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_bone_pile_nether"));
	public static final ResourceKey<PlacedFeature> PATCH_MOLEHILL = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_molehill"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_WHEAT = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_wheat"));
	public static final ResourceKey<PlacedFeature> OVERGROWN_FARM = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("overgrown_farm"));
	public static final ResourceKey<PlacedFeature> PROSPECTOR_CAMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("prospector_camp"));
	public static final ResourceKey<PlacedFeature> SPRUCE_STUMP_SNOWY = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("spruce_stump_snowy"));
	public static final ResourceKey<PlacedFeature> PATCH_FROSTED_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_frosted_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_TERMITE_MOUND = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_termite_mound"));
	public static final ResourceKey<PlacedFeature> OASIS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("oasis"));
	public static final ResourceKey<PlacedFeature> MINERS_CAMP = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("miners_camp"));
	public static final ResourceKey<PlacedFeature> SHEPHERDS_HUT = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("shepherds_hut"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_COFFEE = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_coffee"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_TEA_BUSH = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_tea_bush"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_PEPPERS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_peppers"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_BLUEBERRIES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_blueberries"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_STRAWBERRIES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_strawberries"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_RASPBERRIES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_raspberries"));
	public static final ResourceKey<PlacedFeature> PATCH_WILD_BLACKBERRIES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_wild_blackberries"));
	public static final ResourceKey<PlacedFeature> PATCH_BEACH_LOOSE_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_beach_loose_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_BEACH_GREY_ROCK = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_beach_grey_rock"));
	public static final ResourceKey<PlacedFeature> PATCH_BEACH_LOOSE_FLINT = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_beach_loose_flint"));
	public static final ResourceKey<PlacedFeature> PATCH_SEASHELLS = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_seashells"));
	public static final ResourceKey<PlacedFeature> PATCH_PINECONES = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("patch_pinecones"));
	public static final ResourceKey<PlacedFeature> COFFEE_PLANTATION = ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("coffee_plantation"));
	public static final ResourceKey<Feature> JELLYPALM_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("jellypalm_tree"));
	public static final ResourceKey<Feature> LAGOON_TURF_BONEMEAL = ResourceKey.create(Registries.FEATURE, Reticula.id("lagoon_turf_bonemeal"));
	public static final ResourceKey<Feature> QUELL_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("quell_tree"));
	public static final ResourceKey<Feature> THREN_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("thren_tree"));
	public static final ResourceKey<Feature> VESH_TREE = ResourceKey.create(Registries.FEATURE, Reticula.id("vesh_tree"));
	public static final ResourceKey<Feature> QUELLSKIN_BONEMEAL = ResourceKey.create(Registries.FEATURE, Reticula.id("quellskin_bonemeal"));
	public static final ResourceKey<Feature> THREN_SOD_BONEMEAL = ResourceKey.create(Registries.FEATURE, Reticula.id("thren_sod_bonemeal"));
	public static final ResourceKey<Feature> VESH_CRUST_BONEMEAL = ResourceKey.create(Registries.FEATURE, Reticula.id("vesh_crust_bonemeal"));

	/**
	 * Wild hemp is the only source of hemp seeds, so it follows vanilla's bush: any biome whose generation settings
	 * include {@code minecraft:patch_bush} also gets a wild hemp patch. Keying on the feature instead of a biome list
	 * keeps it in step if a version bump moves bushes into other biomes. Taigas have no bushes but are added too so
	 * players spawning in cold forests still find seeds.
	 */
	public static void bootstrap() {
		// Tin is thickest at y 48 like copper, zinc a little deeper at y 20, nickel rarer and mostly in the deepslate (y -24).
		for (final String ore : new String[]{"tin", "zinc", "nickel"}) {
			BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
					ResourceKey.create(Registries.PLACED_FEATURE, Reticula.id("ore_" + ore)));
		}
		HangingFruitDecorator.bootstrap();
		SpacedPlacement.bootstrap();
		ClearOfGiantsPlacement.bootstrap();
		OvergrownFarmFeature.bootstrap();
		ProspectorCampFeature.bootstrap();
		OasisFeature.bootstrap();
		TermiteMoundFeature.bootstrap();
		MinersCampFeature.bootstrap();
		ShepherdsHutFeature.bootstrap();
		CoffeePlantationFeature.bootstrap();
		OuterLeavesDecorator.bootstrap();
		JellypalmTreeFeature.bootstrap();
		SkyLagoonStructure.bootstrap();
		QuellTreeFeature.bootstrap();
		ThrenTreeFeature.bootstrap();
		VeshTreeFeature.bootstrap();
		GiantQuellTreeFeature.bootstrap();
		GiantThrenTreeFeature.bootstrap();
		GiantVeshTreeFeature.bootstrap();
		/*
		 * Apple trees grow only in forest, flower forest, plains and sunflower plains, with the fancy variant ten times rarer than the
		 * normal one, matching the 9:1 split the sapling's TreeGrower uses. Forests get one attempt per 5 chunks
		 * (rarity_filter in the placed feature JSON); plains get their own placed features at a fifth of that, because
		 * a lone tree stands out on open grass and vanilla's own plains oaks are only a 1-in-20 per chunk. They place the
		 * apple_tree_wild / apple_tree_fancy_wild features: the sapling's trees, but with the flowering leaves already
		 * grown and an apple hanging under each one (HangingFruitDecorator). Saplings still grow the bare budding ones.
		 */
		final Predicate<BiomeSelectionContext> appleForests = context -> context.getBiomeKey() == Biomes.FOREST
				|| context.getBiomeKey() == Biomes.FLOWER_FOREST;
		BiomeModifications.addFeature(appleForests, GenerationStep.Decoration.VEGETAL_DECORATION, TREES_APPLE);
		BiomeModifications.addFeature(appleForests, GenerationStep.Decoration.VEGETAL_DECORATION, TREES_APPLE_FANCY);
		final Predicate<BiomeSelectionContext> applePlains = context -> context.getBiomeKey() == Biomes.PLAINS
				|| context.getBiomeKey() == Biomes.SUNFLOWER_PLAINS;
		BiomeModifications.addFeature(applePlains, GenerationStep.Decoration.VEGETAL_DECORATION, TREES_APPLE_PLAINS);
		BiomeModifications.addFeature(applePlains, GenerationStep.Decoration.VEGETAL_DECORATION, TREES_APPLE_FANCY_PLAINS);
		/*
		 * Snapnut trees are a find rather than a forest: one try per 25 chunks on savannas, one per 12 in sparse jungle. Every
		 * wild tree bears a single random colour (snapnut_trees_wild picks one of the seven <colour>_snapnut_tree features). A
		 * sapling grows the bare snapnut_tree, and the player hangs nuts of any colour on it.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU), GenerationStep.Decoration.VEGETAL_DECORATION, TREES_SNAPNUT);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SPARSE_JUNGLE), GenerationStep.Decoration.VEGETAL_DECORATION, TREES_SNAPNUT_JUNGLE);
		BiomeModifications.addFeature(context -> context.hasPlacedFeature(VegetationPlacements.PATCH_BUSH) || context.hasTag(BiomeTags.IS_TAIGA),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_HEMP);
		// Farmer's Delight's biome rules for the wild crops it shares with us.
		BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_CABBAGES);
		BiomeModifications.addFeature(BiomeSelectors.tag(BiomeTags.IS_BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_BEETROOTS);
		final Predicate<BiomeSelectionContext> temperate = BiomeSelectors.tag(BiomeTags.IS_OVERWORLD)
				.and(BiomeSelectors.excludeByKey(Biomes.LUSH_CAVES, Biomes.MUSHROOM_FIELDS))
				.and(context -> context.getBiome().getBaseTemperature() >= 0.4F && context.getBiome().getBaseTemperature() <= 0.9F);
		BiomeModifications.addFeature(temperate, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_ONIONS);
		BiomeModifications.addFeature(temperate, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_CARROTS);
		BiomeModifications.addFeature(temperate, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_LETTUCE);
		BiomeModifications.addFeature(context -> context.hasTag(ConventionalBiomeTags.IS_HOT_OVERWORLD) && !context.hasTag(ConventionalBiomeTags.IS_WET),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_TOMATOES);
		BiomeModifications.addFeature(context -> context.hasTag(BiomeTags.IS_OVERWORLD) && !context.hasTag(ConventionalBiomeTags.IS_UNDERGROUND)
				&& context.getBiome().getBaseTemperature() >= 0.1F && context.getBiome().getBaseTemperature() <= 0.3F,
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_POTATOES);
		BiomeModifications.addFeature(context -> context.hasTag(ConventionalBiomeTags.IS_WET_OVERWORLD) && !context.hasTag(ConventionalBiomeTags.IS_UNDERGROUND),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_RICE);
		/*
		 * Each wild crop is the only natural source of its seeds, so it sits in the biomes where that vegetable would plausibly grow wild.
		 */
		/*
		 * Reeds go wherever vanilla's ordinary or swamp sugar cane does, i.e. green biomes with rivers and lakes. Desert
		 * and badlands cane are left out, and so are oceans (vanilla gives those cane too), beaches and stony shores to
		 * keep reeds out of the sea. Shallows just inside a land biome are handled by the placed features, which reject
		 * any spot with an ocean biome within 8 blocks; with the patch's own spread of 5, a wider check would read biomes
		 * two chunks away and crash world generation. Frozen biomes are left out
		 * by base temperature, using the 0.15 cutoff below which vanilla turns rain into snow. They root in 1 or 2 blocks
		 * of water, and block_column cannot pick the waterlogged state per block, so each depth is its own feature
		 * with its stalk count fixed in JSON.
		 */
		final Predicate<BiomeSelectionContext> reedBiomes = context -> (context.hasPlacedFeature(VegetationPlacements.PATCH_SUGAR_CANE)
				|| context.hasPlacedFeature(VegetationPlacements.PATCH_SUGAR_CANE_SWAMP)) && !context.hasTag(BiomeTags.IS_OCEAN)
				&& !context.hasTag(BiomeTags.IS_BEACH) && context.getBiomeKey() != Biomes.STONY_SHORE
				&& context.getBiome().getBaseTemperature() >= 0.15F;
		BiomeModifications.addFeature(reedBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_REEDS_SHALLOW);
		BiomeModifications.addFeature(reedBiomes, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_REEDS_DEEP);
		/*
		 * Loose rocks and flint pebbles are the very first step of the progression (knap flint on a rock into shards for
		 * the first tools). They wash up along rivers and lakes only: each try is a random surface spot that keeps the
		 * pebble only with water within two blocks (the placed feature's block predicate). Ocean biomes are left out so the
		 * sea floor stays bare; river banks, beaches and any pond or lake count.
		 */
		final Predicate<BiomeSelectionContext> nearWater = BiomeSelectors.foundInOverworld()
				.and(context -> !context.hasTag(BiomeTags.IS_OCEAN));
		// Beaches get their own sparse patches: a long coastline is all "near water", so these counts buried it in pebbles.
		final Predicate<BiomeSelectionContext> nearInlandWater = nearWater.and(context -> context.getBiomeKey() != Biomes.BEACH);
		BiomeModifications.addFeature(nearInlandWater, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_LOOSE_ROCK);
		BiomeModifications.addFeature(nearInlandWater, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_LOOSE_FLINT);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BEACH_GREY_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BEACH_LOOSE_FLINT);
		/*
		 * Away from water, rocks only turn up where the ground is already rocky (stone, gravel, coarse dirt, tuff and
		 * so on, checked by the placed feature), so mountains and gravel patches give a dry-spawn player a source
		 * without scattering pebbles over every lawn. Flint follows gravel, where vanilla flint comes from. Cave
		 * floors get rocks too: plain ones above y=0, deepslate ones below.
		 */
		BiomeModifications.addFeature(nearWater, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_LOOSE_ROCK_ROCKY);
		BiomeModifications.addFeature(nearWater, GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_LOOSE_FLINT_GRAVEL);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, CAVE_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, CAVE_DEEPSLATE_LOOSE_ROCK);
		/*
		 * Retextured loose rocks (they all drop the plain rock) so each terrain gets pebbles of its own stone: mossy ones
		 * on forest and grassland floors, sandstone in deserts and on beaches, red sandstone in badlands, blackstone in
		 * the Nether and end stone on the outer End islands.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.FOREST,
				Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.DAPPLED_FOREST, Biomes.DARK_FOREST, Biomes.PALE_GARDEN,
				Biomes.CHERRY_GROVE, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.JUNGLE,
				Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_MOSSY_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DESERT), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_SANDSTONE_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BEACH_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_RED_SANDSTONE_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.NETHER_WASTES, Biomes.BASALT_DELTAS, Biomes.SOUL_SAND_VALLEY,
				Biomes.CRIMSON_FOREST, Biomes.WARPED_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BLACKSTONE_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.END_HIGHLANDS, Biomes.END_MIDLANDS, Biomes.SMALL_END_ISLANDS, Biomes.END_BARRENS),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_END_STONE_LOOSE_ROCK);
		/*
		 * Old stumps from the forest's own trees, as if something had been chopping there. Each wood goes only where its
		 * trees grow; plains get rare oak stumps near their lone trees. Snowy forests are left out because a snow layer
		 * sits where the stump would go.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.SWAMP, Biomes.WINDSWEPT_FOREST),
				GenerationStep.Decoration.VEGETAL_DECORATION, OAK_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS), GenerationStep.Decoration.VEGETAL_DECORATION, OAK_STUMP_PLAINS);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST),
				GenerationStep.Decoration.VEGETAL_DECORATION, BIRCH_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST),
				GenerationStep.Decoration.VEGETAL_DECORATION, SPRUCE_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE), GenerationStep.Decoration.VEGETAL_DECORATION, JUNGLE_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA), GenerationStep.Decoration.VEGETAL_DECORATION, ACACIA_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DARK_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, DARK_OAK_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.CHERRY_GROVE), GenerationStep.Decoration.VEGETAL_DECORATION, CHERRY_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PALE_GARDEN), GenerationStep.Decoration.VEGETAL_DECORATION, PALE_OAK_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.MANGROVE_SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, MANGROVE_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DAPPLED_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, POPLAR_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.CRIMSON_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, CRIMSON_STUMP);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.WARPED_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, WARPED_STUMP);
		/*
		 * Vanilla's fallen trees cover oak, birch, spruce, jungle and poplar (inside the biomes' tree selectors). These
		 * fill in the woods it skips, decorated with what grows in that biome: mushrooms on dark oak, pink petals on
		 * cherry, pale moss on pale oak, bare acacia.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.WINDSWEPT_SAVANNA),
				GenerationStep.Decoration.VEGETAL_DECORATION, FALLEN_ACACIA_TREE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DARK_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, FALLEN_DARK_OAK_TREE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.CHERRY_GROVE), GenerationStep.Decoration.VEGETAL_DECORATION, FALLEN_CHERRY_TREE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PALE_GARDEN), GenerationStep.Decoration.VEGETAL_DECORATION, FALLEN_PALE_OAK_TREE);
		/*
		 * Boulders are vanilla's block_blob (the old-growth taiga's mossy forest rock) in the local stone: andesite on
		 * hills and meadows, rare mossy cobblestone in grassland and forests, sandstone in deserts, cobblestone on
		 * stony shores. Placed in LOCAL_MODIFICATIONS like vanilla's forest rock, before trees and plants.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.WINDSWEPT_HILLS, Biomes.WINDSWEPT_GRAVELLY_HILLS, Biomes.STONY_PEAKS, Biomes.MEADOW),
				GenerationStep.Decoration.LOCAL_MODIFICATIONS, ANDESITE_BOULDER);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.FOREST, Biomes.BIRCH_FOREST, Biomes.DARK_FOREST),
				GenerationStep.Decoration.LOCAL_MODIFICATIONS, MOSSY_BOULDER);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DESERT), GenerationStep.Decoration.LOCAL_MODIFICATIONS, SANDSTONE_BOULDER);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.STONY_SHORE), GenerationStep.Decoration.LOCAL_MODIFICATIONS, COBBLESTONE_BOULDER);
		/*
		 * Wild crops in biomes that had none: carrots in the darker forests, onions in cherry groves, tomatoes in
		 * jungles (warm and wet like their savanna and badlands spots).
		 */
		/*
		 * Ground clutter: fallen twigs on forest floors (the wood-age counterpart to loose rocks), sun-bleached bones in
		 * deserts, badlands and the soul sand valley. Molehills are switched off for now (not added to any biome).
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.FLOWER_FOREST, Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST,
				Biomes.DAPPLED_FOREST, Biomes.DARK_FOREST, Biomes.PALE_GARDEN, Biomes.CHERRY_GROVE, Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA,
				Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE, Biomes.SWAMP,
				Biomes.MANGROVE_SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TWIGS);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BONE_PILE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SOUL_SAND_VALLEY), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_BONE_PILE_NETHER);
		/*
		 * Wild wheat in grassland, so wheat seeds have a findable source besides breaking grass.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_WHEAT);
		/*
		 * Small landmarks where vanilla's abandoned camps (forests, taigas, jungles, savannas, swamps, wooded badlands)
		 * don't go: an overgrown farm on the plains and a prospector's camp in the open badlands. Surface-structures
		 * step like vanilla's desert well, so plants and trees grow in around them afterwards.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS), GenerationStep.Decoration.SURFACE_STRUCTURES, OVERGROWN_FARM);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS), GenerationStep.Decoration.SURFACE_STRUCTURES, PROSPECTOR_CAMP);
		/*
		 * Snowy biomes: a snow layer fills the block a stump or pebble would take, so these run in TOP_LAYER_MODIFICATION,
		 * after vanilla has laid the snow, then step down into the layer (offset -1 after the heightmap) and replace it. Frosted rocks are loose rocks with snow on top.
		 * Savannas get termite colonies.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SNOWY_TAIGA, Biomes.GROVE), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, SPRUCE_STUMP_SNOWY);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SNOWY_PLAINS, Biomes.SNOWY_TAIGA, Biomes.ICE_SPIKES, Biomes.GROVE, Biomes.SNOWY_SLOPES,
				Biomes.SNOWY_BEACH, Biomes.FROZEN_PEAKS, Biomes.JAGGED_PEAKS), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, PATCH_FROSTED_LOOSE_ROCK);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_TERMITE_MOUND);
		/*
		 * More landmarks in biomes vanilla leaves without one: a palm-ringed oasis in the desert, a shepherd's hut in the
		 * meadow, and a lost miner's camp on cave floors anywhere in the overworld.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.DESERT), GenerationStep.Decoration.SURFACE_STRUCTURES, OASIS);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.MEADOW), GenerationStep.Decoration.SURFACE_STRUCTURES, SHEPHERDS_HUT);
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_DECORATION, MINERS_CAMP);
		/*
		 * New wild plants, each the only source of its produce: coffee in jungles, chili peppers in badlands, blueberries
		 * in taigas, strawberries in open fields, raspberries in birch woods and hills, blackberries in forests. Seashells wash up on beaches and pinecones fall under spruces.
		 */
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_COFFEE);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_TEA_BUSH);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BADLANDS, Biomes.ERODED_BADLANDS, Biomes.WOODED_BADLANDS), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_PEPPERS);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST, Biomes.SNOWY_TAIGA),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_BLUEBERRIES);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS, Biomes.MEADOW, Biomes.FLOWER_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_STRAWBERRIES);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BIRCH_FOREST, Biomes.OLD_GROWTH_BIRCH_FOREST, Biomes.WINDSWEPT_HILLS), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_RASPBERRIES);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.FOREST, Biomes.DARK_FOREST), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_WILD_BLACKBERRIES);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.BEACH), GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_SEASHELLS);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.WINDSWEPT_FOREST),
				GenerationStep.Decoration.VEGETAL_DECORATION, PATCH_PINECONES);
		BiomeModifications.addFeature(BiomeSelectors.includeByKey(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE), GenerationStep.Decoration.SURFACE_STRUCTURES, COFFEE_PLANTATION);
	}

	private ReticulaConfiguredFeatures() {
	}
}
