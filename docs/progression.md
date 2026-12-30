# Progression

Early game is deliberately slowed (modeled on Raspberry/Matcha Flavoured; reworked 2026-12-20). New players get the
**Field Guide** (`field_guide`, `guide/field_guide/`, friendly field-notes voice, one chapter per age up to copper, then a page sending players to Forging For Dummies (no smelter or steel info here) and a last chapter listing every other craftable book. Keep the intro to one page and the chapters to seven, or the contents leave page 2; `FieldGuideEvents` gives it once on
first join via a player tag; 2 bark + hemp string re-crafts it; its leather-and-twine page background `textures/gui/guide/field_guide.png` and item texture come from `dev_textures/field_guide/`). Order:
**Flint:** `loose_rock`/`loose_flint` (`LooseRockBlock`, carpet-like, no collision, worldgen `patch_loose_*`: random surface tries kept only with water within 2 blocks, in every overworld biome but oceans,
so they line rivers, lakes and beaches; placeholder models with vanilla textures) drop `rock`/flint. Away from water: `patch_loose_rock_rocky` (rocks on stone/gravel/coarse dirt/tuff surfaces), `patch_loose_flint_gravel`, and `cave_loose_rock`/`cave_deepslate_loose_rock` on cave floors. Retextured variants (`mossy_`, `sandstone_`, `red_sandstone_`, `deepslate_`, `blackstone_`, `end_stone_loose_rock`) all drop `rock` and are knapping surfaces; placement per biome in `docs/living-world.md`. Right-click flint on `#reticula:knapping_surfaces`
(`items/custom/knapping/KnappingEvents`, `UseBlockCallback`, 6-tick cooldown): 1 in 3 strikes turns 1 flint into 2 `flint_shard`. Sticks come only
from leaves (no logs → sticks); a knife, `#reticula:knives`, raises stick/acorn odds via `KnifeLootEvents`.
Shard + stick + `hemp_string` (3 hemp fiber = 3 hemp string) make the three flint tools, all 2x2 shaped (hatchet `FH/ S`, shovel `HS/F `, knife `H /SF`);
the `flint_knife` is a weak sword; they repair with `#reticula:flint_tool_materials` (flint, shard).
**Wood:** holding a hatchet (`#reticula:hatchets`) unlocks planks *and* crafting tables (all woods). `CraftingMenuLockedRecipesMixin` refuses any
crafting-grid recipe whose result is in `#reticula:locked_crafting_results` until it is in the player's recipe book; add items to that tag to
lock more, unlock them from a recipe advancement. Gamerules (`ReticulaGameRules`): `recipe_locks` (off = no locks, `RecipeLocks.isLockedFor`) and
`shared_recipe_unlocks` (`recipes/SharedRecipeUnlocks`: every 40 ticks, locked recipes any player knows are given to all, stored in command storage
`reticula:shared_recipe_unlocks` so late joiners get them too). `recipe_locks` defaults on, `shared_recipe_unlocks` off.
**Stone:** wooden/golden pickaxes (`#reticula:breaks_stone_into_rocks`) drop 2 rocks per stone (`data/minecraft/loot_table/blocks/stone.json`);
4 rocks craft a cobblestone; stone-tier and up drop cobblestone. Holding `#minecraft:stone_tool_materials` unlocks stone tools
(hand-written `data/minecraft/advancement/recipes/{tools,combat}/stone_*.json`).
**Copper:** raw copper in the clay furnace → 3 nuggets; holding a copper ingot unlocks the furnace (`.../decorations/furnace.json`). Iron ore is in
`incorrect_for_stone_tool` (copper tools and up); coal ores are in `needs_iron_tool`.
Tin, zinc, nickel, chromite and tungsten are in Mostly Airtight.
**Iron:** the bloomery (clay furnace + bricks) is iron-hot. Vanilla copper/golden/iron tool and armor recipes are removed (`data/minecraft/recipe/*` with
always-false Fabric load conditions), so iron gear is cast only.
**Steel:** fireclay+ smelters carburize iron with coal only (`#reticula:steel_carburizers`). Steel mines diamond ore (diamond ores are in
`incorrect_for_iron_tool`; steel's `ToolMaterial` uses our `incorrect_for_steel_tool` = `incorrect_for_diamond_tool`, so it also mines obsidian; Mostly Airtight adds its tungsten ore to it, which needs diamond). Diamond gear comes from steel (see `docs/smelting.md`).
The clay furnace only takes food (`FOOD` component) and
`#reticula:clay_furnace_smeltables`. Cutting boards (`blocks/custom/cutting/`, one per wood, Farmer's Delight geometry) run
data-driven `reticula:cutting_board` recipes (ingredient + tool ingredient → results): each animal's hide → its meat + leather (if it drops any) + fat, cod/salmon →
fillet + bone, log → stripped log + `bark`. Animals listed in `KnifeLootEvents` (`LootTableEvents.MODIFY_DROPS`) drop their own `<animal>_hide`
when killed with a knife, plus each meat/leather item at 50% (a second hide at 25% per Looting level); a sword kill drops
everything as normal plus a hide at 10% + 5% per Looting level. Other drops like wool stay. Fat cooks into tallow
(+ string = candle). 3 bark + string in the top-right of a 2x2 = `bark_basket` (`BarkBasketItem`): a bundle with 3 stack-sized
slots in vanilla `BUNDLE_CONTENTS`, placeable. Placed, right-click opens `BarkBasketMenu` (hopper layout, 3 slots;
`BarkBasketBlockEntity` is a `BaseContainerBlockEntity` that moves its slots to/from the item's `BUNDLE_CONTENTS`, not `CONTAINER`).
The model (user's Blockbench geometry, `models/block/bark_basket.json`, hand-written; textures `bark_basket`, `bark_basket_side`, `bark_basket_handle` from `blockbench/bark_basket_textures.py`) is the item
model everywhere (a block in the inventory), hung by the handle in hand via its `display` transforms. Not in `#minecraft:bundles` (the
bundle dye recipes take that tag), so there's no scroll-to-select. `flint_striker` (2 flint, 32 durability, `FlintStrikerItem`) lights on a 1-in-2 roll (campfire, kindling, candle, stove, placed fire); a miss is free.
Campfire Kindling is its own block (`CampfireKindlingBlock extends CampfireBlock`, listed in `#minecraft:campfires`, valid for vanilla's
`BlockEntityTypes.CAMPFIRE` via Fabric's `addValidBlock`; recipe 2 sticks + 2 logs, placed unlit): the item has 240 durability, a chained ticker costs 1
per 80 lit ticks and removes the block at 240, damage persists in the block entity's extra components and its loot table copies it back. Its model (three logs under three crossed sticks, food resting on the sticks at vanilla's y 7.19 spots) and `campfire_kindling_log(_lit)` textures come from `dev_textures/kindling/` (`gen.py`, `model.py`); don't hand-edit them. The vanilla
campfire is untouched. Vanilla flint-and-steel is untouched for now. The pre-stone furnace is the `clay_furnace` (no recipe: right-click a placed `clay_gravel` with the `flint_shovel` (flint + 2 sticks, `FlintShovelItem`) to carve it;
clay gravel = clay ball + gravel, a non-falling clay copy), `mineable/shovel` and breakable by hand. It has no menu (`ClayFurnaceBlock`/`ClayFurnaceBlockEntity`,
own `clay_furnace` type; a `fired` state flips on at its first lighting and never back, swapping raw-clay textures `clay_furnace_*` for
scorched `clay_furnace_fired_*`, and the loot table copies it onto the item): right-click up to 4 fuel in, light it (flint striker / flint and steel / fire charge; with no fuel it just fizzles with smoke), then
right-click one item at a time; a finished item pops out the front with its experience (no recipe unlock, since nobody takes it), and an empty hand takes out an unfinished item (or, unlit, a fuel back). Once lit it burns through all its fuel whether or
not anything is cooking, then goes out and must be relit. Unlit, held fuel loads as fuel first; lit, smeltables load as the item first.
It smokes from the top while cooking and hisses when an item finishes. No on-screen messages (fuel count, "needs lighting"); the Field Guide explains it.
