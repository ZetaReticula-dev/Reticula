# Removed vanilla recipes (40)

Each is overridden by `src/main/resources/data/minecraft/recipe/<id>.json`: a shaped recipe whose only ingredient is the
empty tag `#reticula:removed_recipe_ingredient`, so it exists (vanilla advancements still reference the id; a
missing recipe fails world load with "Unbound values in registry minecraft:recipe") but can never be crafted.
To restore one, delete its file.

## Copper (10) — ingots + sticks
copper_pickaxe, copper_axe, copper_shovel, copper_hoe, copper_sword, copper_spear,
copper_helmet, copper_chestplate, copper_leggings, copper_boots

## Iron (10) — ingots + sticks
iron_pickaxe, iron_axe, iron_shovel, iron_hoe, iron_sword, iron_spear,
iron_helmet, iron_chestplate, iron_leggings, iron_boots

## Gold (10) — ingots + sticks
golden_pickaxe, golden_axe, golden_shovel, golden_hoe, golden_sword, golden_spear,
golden_helmet, golden_chestplate, golden_leggings, golden_boots

## Diamond (10) — diamonds + sticks
diamond_pickaxe, diamond_axe, diamond_shovel, diamond_hoe, diamond_sword, diamond_spear,
diamond_helmet, diamond_chestplate, diamond_leggings, diamond_boots

## Deliberately kept
- All 12 netherite smithing upgrades (restored on request): diamond item + netherite ingot -> netherite tool/armor
- Wooden and stone tools (stone tools are progression-locked via advancements)
- Leather armor + dyeing, leather/wolf horse armor, turtle helmet
- Shears, bucket, mace, flint and steel, and other iron items that aren't tools/armor
- All crafting of blocks (iron/gold/diamond/netherite/copper blocks, ingot <-> nugget <-> block)
- `netherite_upgrade_smithing_template` and netherite ingot recipes
- Vanilla advancements that reward these recipes (a missing recipe is skipped silently)
