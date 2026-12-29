package usa.reticula.items.custom.fishing;

import java.util.List;
import java.util.Map;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.fishing.FishingMinigame.Kind;
import usa.reticula.items.custom.fishing.FishingMinigame.Motion;

/**
 * What our fish add to a fishing rod, and how each catch fights in the {@link FishingMinigame}. Every kind of water has
 * its own hand-written table (loot_table/gameplay/fishing/), added as one more entry to vanilla's fish pool through
 * Fabric's loot event, so vanilla's file isn't replaced and cod and salmon still bite everywhere.
 */
public final class FishingCatches {
	/** Catches that fight like treasure. Anything enchanted counts too, so the tag only needs the plain items. */
	public static final TagKey<Item> TREASURE = TagKey.create(Registries.ITEM, Reticula.id("fishing_treasure"));

	/** Against the 100 of vanilla's own four fish: about 60% of the fish caught are ours. */
	private static final int WATER_WEIGHT = 150;

	private record Water(String table, List<ResourceKey<Biome>> biomes) {
	}

	private static final List<Water> WATERS = List.of(
			new Water("river", List.of(Biomes.RIVER)),
			new Water("frozen_river", List.of(Biomes.FROZEN_RIVER)),
			new Water("swamp", List.of(Biomes.SWAMP)),
			new Water("mangrove_swamp", List.of(Biomes.MANGROVE_SWAMP)),
			new Water("jungle", List.of(Biomes.JUNGLE, Biomes.SPARSE_JUNGLE, Biomes.BAMBOO_JUNGLE)),
			new Water("cherry_grove", List.of(Biomes.CHERRY_GROVE)),
			new Water("ocean", List.of(Biomes.OCEAN)),
			new Water("deep_ocean", List.of(Biomes.DEEP_OCEAN)),
			new Water("cold_ocean", List.of(Biomes.COLD_OCEAN)),
			new Water("deep_cold_ocean", List.of(Biomes.DEEP_COLD_OCEAN)),
			new Water("lukewarm_ocean", List.of(Biomes.LUKEWARM_OCEAN)),
			new Water("deep_lukewarm_ocean", List.of(Biomes.DEEP_LUKEWARM_OCEAN)),
			new Water("warm_ocean", List.of(Biomes.WARM_OCEAN)),
			new Water("frozen_ocean", List.of(Biomes.FROZEN_OCEAN)),
			new Water("deep_frozen_ocean", List.of(Biomes.DEEP_FROZEN_OCEAN)),
			new Water("cave", List.of(Biomes.DRIPSTONE_CAVES, Biomes.LUSH_CAVES)));

	private record Fight(Motion motion, float difficulty) {
	}

	private static final Fight TRASH_FIGHT = new Fight(Motion.DRIFT, 0.1F);
	private static final Fight TREASURE_FIGHT = new Fight(Motion.SINK, 0.6F);
	private static final Fight OTHER_FISH_FIGHT = new Fight(Motion.DART, 0.3F);
	private static final Map<Item, Fight> FISH_FIGHTS = Map.ofEntries(
			Map.entry(Items.COD, new Fight(Motion.DART, 0.25F)),
			Map.entry(Items.SALMON, new Fight(Motion.DART, 0.4F)),
			Map.entry(Items.TROPICAL_FISH, new Fight(Motion.DART, 0.35F)),
			Map.entry(Items.PUFFERFISH, new Fight(Motion.SINK, 0.35F)),
			Map.entry(ReticulaItems.BLUEGILL, new Fight(Motion.DART, 0.15F)),
			Map.entry(ReticulaItems.HERRING, new Fight(Motion.DART, 0.2F)),
			Map.entry(ReticulaItems.YELLOW_PERCH, new Fight(Motion.DART, 0.2F)),
			Map.entry(ReticulaItems.FLOUNDER, new Fight(Motion.SINK, 0.25F)),
			Map.entry(ReticulaItems.CARP, new Fight(Motion.GLIDE, 0.3F)),
			Map.entry(ReticulaItems.MACKEREL, new Fight(Motion.DART, 0.35F)),
			Map.entry(ReticulaItems.CAVEFISH, new Fight(Motion.GLIDE, 0.4F)),
			Map.entry(ReticulaItems.LARGEMOUTH_BASS, new Fight(Motion.DART, 0.45F)),
			Map.entry(ReticulaItems.RAINBOW_TROUT, new Fight(Motion.DART, 0.45F)),
			Map.entry(ReticulaItems.ARCTIC_CHAR, new Fight(Motion.DART, 0.45F)),
			Map.entry(ReticulaItems.RED_SNAPPER, new Fight(Motion.DART, 0.45F)),
			Map.entry(ReticulaItems.CATFISH, new Fight(Motion.SINK, 0.5F)),
			Map.entry(ReticulaItems.KOI, new Fight(Motion.GLIDE, 0.5F)),
			Map.entry(ReticulaItems.LIONFISH, new Fight(Motion.GLIDE, 0.5F)),
			Map.entry(ReticulaItems.NORTHERN_PIKE, new Fight(Motion.DART, 0.6F)),
			Map.entry(ReticulaItems.EEL, new Fight(Motion.GLIDE, 0.6F)),
			Map.entry(ReticulaItems.PIRANHA, new Fight(Motion.DART, 0.65F)),
			Map.entry(ReticulaItems.ALLIGATOR_GAR, new Fight(Motion.DART, 0.7F)),
			Map.entry(ReticulaItems.ANGLERFISH, new Fight(Motion.SINK, 0.7F)),
			Map.entry(ReticulaItems.TUNA, new Fight(Motion.GLIDE, 0.75F)),
			Map.entry(ReticulaItems.STURGEON, new Fight(Motion.GLIDE, 0.8F)),
			Map.entry(ReticulaItems.SWORDFISH, new Fight(Motion.DART, 0.9F)));

	public static void bootstrap() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!key.equals(BuiltInLootTables.FISHING_FISH)) {
				return;
			}
			final HolderGetter<LootTable> tables = registries.lookupOrThrow(Registries.LOOT_TABLE);
			final HolderGetter<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);
			tableBuilder.modifyPools(pool -> {
				for (final Water water : WATERS) {
					final ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, Reticula.id("gameplay/fishing/" + water.table()));
					pool.add(NestedLootTable.lootTableReference(tables.getOrThrow(table))
							.setWeight(WATER_WEIGHT)
							.when(LocationCheck.checkLocation(LocationPredicate.Builder.location()
									.setBiomes(HolderSet.direct(biomes::getOrThrow, water.biomes())))));
				}
			});
		});
	}

	/** How hard a fish fights, from 0 to 1. */
	public static float difficulty(final Item fish) {
		return FISH_FIGHTS.getOrDefault(fish, OTHER_FISH_FIGHT).difficulty();
	}

	static FishingMinigame.Setup setup(final ItemStack caught, final float luck, final RandomSource random) {
		final Kind kind;
		final Fight fight;
		if (caught.is(ItemTags.FISHES)) {
			kind = Kind.FISH;
			fight = FISH_FIGHTS.getOrDefault(caught.getItem(), OTHER_FISH_FIGHT);
		} else if (caught.is(TREASURE) || caught.isEnchanted() || caught.has(DataComponents.STORED_ENCHANTMENTS)) {
			kind = Kind.TREASURE;
			fight = TREASURE_FIGHT;
		} else {
			kind = Kind.TRASH;
			fight = TRASH_FIGHT;
		}
		return new FishingMinigame.Setup(kind, fight.motion(), fight.difficulty(), luck, random.nextLong());
	}

	private FishingCatches() {
	}
}
