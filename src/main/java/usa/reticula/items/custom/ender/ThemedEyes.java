package usa.reticula.items.custom.ender;

import java.util.Map;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.phys.BlockHitResult;

import usa.reticula.items.ReticulaItems;
import usa.reticula.items.custom.StructureLootOdds;

/**
 * Where the themed eyes are found, the same way as {@code EnchantingTablets}: an eye in some chests of a
 * structure, about two per structure ({@link StructureLootOdds}) (the elder guardian's drops for monuments), added with Fabric's {@code LootTableEvents.MODIFY} so a
 * Minecraft update doesn't need structure files redone. Also keeps the plain Eye of Ender out of portal frames, with
 * Fabric's {@code UseBlockCallback} instead of a mixin: it still finds strongholds, but only themed eyes open them.
 */
public final class ThemedEyes {
	/** Looked up by loot table at load time, hence a map. Suppliers so the items are read after they're registered. */
	public static final Map<ResourceKey<LootTable>, Supplier<Item>> EYES = Map.ofEntries(
			Map.entry(BuiltInLootTables.DESERT_PYRAMID, () -> ReticulaItems.DESERT_EYE),
			Map.entry(BuiltInLootTables.JUNGLE_TEMPLE, () -> ReticulaItems.JUNGLE_EYE),
			Map.entry(BuiltInLootTables.IGLOO_CHEST, () -> ReticulaItems.FROST_EYE),
			Map.entry(BuiltInLootTables.SHIPWRECK_TREASURE, () -> ReticulaItems.MARINER_EYE),
			Map.entry(BuiltInLootTables.UNDERWATER_RUIN_BIG, () -> ReticulaItems.MARINER_EYE),
			Map.entry(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/elder_guardian")), () -> ReticulaItems.TIDAL_EYE),
			Map.entry(BuiltInLootTables.ABANDONED_MINESHAFT, () -> ReticulaItems.DELVER_EYE),
			Map.entry(BuiltInLootTables.PILLAGER_OUTPOST, () -> ReticulaItems.RAIDER_EYE),
			Map.entry(BuiltInLootTables.WOODLAND_MANSION, () -> ReticulaItems.MANSION_EYE),
			Map.entry(BuiltInLootTables.NETHER_BRIDGE, () -> ReticulaItems.INFERNAL_EYE),
			Map.entry(BuiltInLootTables.BASTION_TREASURE, () -> ReticulaItems.PIGLIN_EYE),
			Map.entry(BuiltInLootTables.ANCIENT_CITY, () -> ReticulaItems.SCULK_EYE),
			Map.entry(BuiltInLootTables.TRIAL_CHAMBERS_REWARD, () -> ReticulaItems.TRIAL_EYE));

	public static void bootstrap() {
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			final Supplier<Item> eye = EYES.get(key);
			if (eye != null && source.isBuiltin()) {
				tableBuilder.withPool(LootPool.lootPool().add(LootItem.lootTableItem(eye.get()))
						.when(LootItemRandomChanceCondition.randomChance(StructureLootOdds.chance(key))));
			}
		});
		UseBlockCallback.EVENT.register(ThemedEyes::onUseBlock);
	}

	/** Runs before {@code EnderEyeItem.useOn}, on both sides, so the plain eye never fills a frame. */
	private static InteractionResult onUseBlock(final Player player, final Level level, final InteractionHand hand, final BlockHitResult hit) {
		if (player.getItemInHand(hand).is(Items.ENDER_EYE) && level.getBlockState(hit.getBlockPos()).is(Blocks.END_PORTAL_FRAME)) {
			return InteractionResult.FAIL;
		}
		return InteractionResult.PASS;
	}

	private ThemedEyes() {
	}
}
