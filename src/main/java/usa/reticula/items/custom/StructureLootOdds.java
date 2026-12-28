package usa.reticula.items.custom;

import java.util.Map;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * How often a structure find (an enchanting tablet, a themed eye) should be in any one chest so that a structure holds about
 * {@link #FINDS_PER_STRUCTURE} of them on average: that many divided by how many chests (or elder guardians) the structure
 * usually has, capped at 1. A structure with one chest (outpost, igloo, shipwreck) always has exactly one.
 * <p>
 * The chest counts are rough typical values, not measured: retune a number here if a structure turns out stingier or more
 * generous in play. Mineshafts (chest minecarts) and ancient cities vary the most.
 */
public final class StructureLootOdds {
	public static final float FINDS_PER_STRUCTURE = 2.0F;

	/** Looked up by loot table at load time, hence a map. */
	private static final Map<ResourceKey<LootTable>, Integer> TYPICAL_CHESTS = Map.ofEntries(
			Map.entry(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/elder_guardian")), 3),
			Map.entry(BuiltInLootTables.SHIPWRECK_TREASURE, 1),
			Map.entry(BuiltInLootTables.UNDERWATER_RUIN_BIG, 1),
			Map.entry(BuiltInLootTables.NETHER_BRIDGE, 4),
			Map.entry(BuiltInLootTables.BASTION_TREASURE, 2),
			Map.entry(BuiltInLootTables.ABANDONED_MINESHAFT, 12),
			Map.entry(BuiltInLootTables.DESERT_PYRAMID, 4),
			Map.entry(BuiltInLootTables.JUNGLE_TEMPLE, 2),
			Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, 1),
			Map.entry(BuiltInLootTables.WOODLAND_MANSION, 6),
			Map.entry(BuiltInLootTables.IGLOO_CHEST, 1),
			Map.entry(BuiltInLootTables.STRONGHOLD_LIBRARY, 2),
			Map.entry(BuiltInLootTables.ANCIENT_CITY, 15),
			Map.entry(BuiltInLootTables.TRIAL_CHAMBERS_REWARD, 6),
			Map.entry(BuiltInLootTables.END_CITY_TREASURE, 5));

	/** The chance per chest for this loot table; 1 for a table not listed. */
	public static float chance(final ResourceKey<LootTable> table) {
		return Math.min(1.0F, FINDS_PER_STRUCTURE / TYPICAL_CHESTS.getOrDefault(table, 1));
	}

	private StructureLootOdds() {
	}
}
