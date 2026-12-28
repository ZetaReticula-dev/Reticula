package usa.reticula.items.custom.enchanting;

import java.util.Map;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.StructureLootOdds;

/**
 * Where enchanting tablets are found: a tablet in some chests of a structure, about two per structure ({@link StructureLootOdds}) (or the elder guardian's drops,
 * since monuments have no chests). Each structure has its own tablet item, carved with the enchantments that fit the place
 * (set where it's registered in {@code ReticulaItems}). Added to the vanilla loot tables with Fabric's
 * {@code LootTableEvents.MODIFY} rather than editing structure files, so a Minecraft update doesn't need them redone.
 */
public final class EnchantingTablets {
	/** Looked up by loot table at load time, hence a map. Suppliers so the items are read after they're registered. */
	public static final Map<ResourceKey<LootTable>, Supplier<Item>> TABLETS = Map.ofEntries(
			Map.entry(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/elder_guardian")), () -> ReticulaItems.TIDAL_TABLET),
			Map.entry(BuiltInLootTables.SHIPWRECK_TREASURE, () -> ReticulaItems.MARINER_TABLET),
			Map.entry(BuiltInLootTables.UNDERWATER_RUIN_BIG, () -> ReticulaItems.MARINER_TABLET),
			Map.entry(BuiltInLootTables.NETHER_BRIDGE, () -> ReticulaItems.INFERNAL_TABLET),
			Map.entry(BuiltInLootTables.BASTION_TREASURE, () -> ReticulaItems.PIGLIN_TABLET),
			Map.entry(BuiltInLootTables.ABANDONED_MINESHAFT, () -> ReticulaItems.DELVER_TABLET),
			Map.entry(BuiltInLootTables.DESERT_PYRAMID, () -> ReticulaItems.DESERT_TABLET),
			Map.entry(BuiltInLootTables.JUNGLE_TEMPLE, () -> ReticulaItems.JUNGLE_TABLET),
			Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, () -> ReticulaItems.RAIDER_TABLET),
			Map.entry(BuiltInLootTables.WOODLAND_MANSION, () -> ReticulaItems.MANSION_TABLET),
			Map.entry(BuiltInLootTables.IGLOO_CHEST, () -> ReticulaItems.FROST_TABLET),
			Map.entry(BuiltInLootTables.STRONGHOLD_LIBRARY, () -> ReticulaItems.STRONGHOLD_TABLET),
			Map.entry(BuiltInLootTables.ANCIENT_CITY, () -> ReticulaItems.SCULK_TABLET),
			Map.entry(BuiltInLootTables.TRIAL_CHAMBERS_REWARD, () -> ReticulaItems.TRIAL_TABLET),
			Map.entry(BuiltInLootTables.END_CITY_TREASURE, () -> ReticulaItems.END_TABLET));

	public static void bootstrap() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			final Supplier<Item> tablet = TABLETS.get(key);
			if (tablet != null && source.isBuiltin()) {
				tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(tablet.get()))
						.when(LootItemRandomChanceCondition.randomChance(StructureLootOdds.chance(key))));
			}
		});
	}

	private EnchantingTablets() {
	}
}
