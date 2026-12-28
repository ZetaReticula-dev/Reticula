package usa.reticula.items.custom;

import java.util.Map;
import java.util.Set;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;

import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

import usa.reticula.Reticula;
import usa.reticula.items.ReticulaItems;

/**
 * Knife and sword hide drops, applied through Fabric's loot events rather than by copying every vanilla animal and leaves
 * table, so those tables keep tracking vanilla. An animal killed with a knife drops its own hide (a second one more likely
 * with Looting) and only about half its meat and leather (cutting the hide on a cutting board gives the rest, plus fat); a
 * sword kill drops everything as normal and sometimes a hide too. Other drops (wool, ...) are untouched. Leaves
 * broken with a knife drop sticks, and oak leaves acorns, more often.
 */
public final class KnifeLootEvents {
	public static final TagKey<Item> KNIVES = TagKey.create(Registries.ITEM, Reticula.id("knives"));
	/** Looked up by loot table id when an animal dies. */
	private static final Map<String, Item> HIDES = Map.ofEntries(
			Map.entry("minecraft:entities/cow", ReticulaItems.COW_HIDE),
			Map.entry("minecraft:entities/mooshroom", ReticulaItems.MOOSHROOM_HIDE),
			Map.entry("reticula:entities/moobloom", ReticulaItems.MOOBLOOM_HIDE),
			Map.entry("reticula:entities/moolip", ReticulaItems.MOOLIP_HIDE),
			Map.entry("minecraft:entities/pig", ReticulaItems.PIG_HIDE),
			Map.entry("minecraft:entities/hoglin", ReticulaItems.HOGLIN_HIDE),
			Map.entry("minecraft:entities/sheep", ReticulaItems.SHEEP_HIDE),
			Map.entry("minecraft:entities/horse", ReticulaItems.HORSE_HIDE),
			Map.entry("minecraft:entities/donkey", ReticulaItems.DONKEY_HIDE),
			Map.entry("minecraft:entities/mule", ReticulaItems.MULE_HIDE),
			Map.entry("minecraft:entities/llama", ReticulaItems.LLAMA_HIDE),
			Map.entry("minecraft:entities/trader_llama", ReticulaItems.LLAMA_HIDE));
	/** What a hide replaces, raw or cooked by fire. */
	private static final Set<Item> HIDE_CONTENTS = Set.of(Items.LEATHER, Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP,
			Items.MUTTON, Items.COOKED_MUTTON);
	/** Each meat/leather item a knife kill would have dropped survives with this chance (so about half, Looting included). */
	private static final float KNIFE_KEPT_SHARE = 0.5F;
	private static final float KNIFE_EXTRA_HIDE_PER_LOOTING = 0.25F;
	/** Base and per-Looting-level chance of a hide from a sword kill, the same shape as vanilla's random_chance_with_enchanted_bonus. */
	private static final float SWORD_HIDE_CHANCE = 0.1F;
	private static final float SWORD_HIDE_PER_LOOTING = 0.05F;
	private static final float KNIFE_STICK_CHANCE = 0.1F;
	private static final float KNIFE_ACORN_CHANCE = 0.05F;

	public static void bootstrap() {
		LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
			final Item hide = holder.unwrapKey().map(key -> HIDES.get(key.identifier().toString())).orElse(null);
			if (hide == null || !(context.getOptional(LootContextParams.ATTACKING_ENTITY) instanceof final LivingEntity killer)) {
				return;
			}
			// Drops arrive already rolled with Looting, so halving them keeps Looting's share; only the hide rolls need it added.
			final int looting = context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.LOOTING)
					.map(enchantment -> EnchantmentHelper.getEnchantmentLevel(enchantment, killer)).orElse(0);
			final RandomSource random = context.getRandom();
			final ItemStack weapon = killer.getMainHandItem();
			// Knives are swords too (#minecraft:swords), so they're checked first.
			if (weapon.is(KNIVES)) {
				for (final ItemStack stack : drops) {
					if (HIDE_CONTENTS.contains(stack.getItem())) {
						int kept = 0;
						for (int i = 0; i < stack.getCount(); i++) {
							if (random.nextFloat() < KNIFE_KEPT_SHARE) {
								kept++;
							}
						}
						stack.setCount(kept);
					}
				}
				drops.removeIf(ItemStack::isEmpty);
				drops.add(new ItemStack(hide, random.nextFloat() < KNIFE_EXTRA_HIDE_PER_LOOTING * looting ? 2 : 1));
			} else if (weapon.is(ItemTags.SWORDS) && random.nextFloat() < SWORD_HIDE_CHANCE + SWORD_HIDE_PER_LOOTING * looting) {
				drops.add(new ItemStack(hide));
			}
		});
		LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
			final String path = key.identifier().getPath();
			if (!path.startsWith("blocks/") || !path.endsWith("_leaves")) {
				return;
			}
			final HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);
			tableBuilder.withPool(LootPool.lootPool()
					.add(LootItem.lootTableItem(Items.STICK))
					.when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, KNIVES)))
					.when(LootItemRandomChanceCondition.randomChance(KNIFE_STICK_CHANCE)));
			if (key.identifier().toString().equals("minecraft:blocks/oak_leaves")) {
				tableBuilder.withPool(LootPool.lootPool()
						.add(LootItem.lootTableItem(ReticulaItems.ACORN))
						.when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(items, KNIVES)))
						.when(LootItemRandomChanceCondition.randomChance(KNIFE_ACORN_CHANCE)));
			}
		});
	}

	private KnifeLootEvents() {
	}
}
