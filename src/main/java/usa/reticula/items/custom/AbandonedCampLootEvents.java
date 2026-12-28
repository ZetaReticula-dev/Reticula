package usa.reticula.items.custom;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import usa.reticula.items.ReticulaItems;

/**
 * Vanilla 26.4's abandoned camps (tents in 18 forest, jungle, savanna and swamp biomes) are exactly the early-game
 * landmark this mod wanted, so instead of building our own we add early-progression leftovers to their common chest:
 * flint shards, bark, a few of our crop seeds, and sometimes a Field Guide. Added through {@code LootTableEvents.MODIFY}
 * (like {@link usa.reticula.items.custom.enchanting.EnchantingTablets}) so the vanilla table keeps tracking
 * vanilla. Only the built-in table is touched, so a datapack replacing it wins.
 */
public final class AbandonedCampLootEvents {
	private static final ResourceKey<LootTable> COMMON_CHEST = ResourceKey.create(Registries.LOOT_TABLE,
			Identifier.withDefaultNamespace("chests/abandoned_camp_common_chest"));
	private static final float FIELD_GUIDE_CHANCE = 0.25F;

	public static void bootstrap() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			if (!key.equals(COMMON_CHEST) || !source.isBuiltin()) {
				return;
			}
			tableBuilder.withPool(LootPool.lootPool().setRolls(ContextIntProviders.between(1, 3))
					.add(counted(ReticulaItems.FLINT_SHARD, 2, 4, 4))
					.add(counted(ReticulaItems.BARK, 1, 3, 3))
					.add(counted(ReticulaItems.HEMP_SEEDS, 1, 3, 3))
					.add(counted(ReticulaItems.CABBAGE_SEEDS, 1, 2, 2))
					.add(counted(ReticulaItems.TOMATO_SEEDS, 1, 2, 2))
					.add(counted(ReticulaItems.ROCK, 1, 3, 2)));
			tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ReticulaItems.FIELD_GUIDE))
					.when(LootItemRandomChanceCondition.randomChance(FIELD_GUIDE_CHANCE)));
		});
	}

	private static SingleEntryContainerBase.Builder<?> counted(final ItemLike item, final int min, final int max, final int weight) {
		return LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max)));
	}

	private AbandonedCampLootEvents() {
	}
}
