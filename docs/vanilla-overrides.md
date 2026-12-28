# Vanilla overrides — recheck on any Minecraft bump

- `data/minecraft/worldgen/material_rule/end.json` — vanilla's is a single `end_stone` block rule. Ours puts each alien End biome's
  ground on the top floor block (`quellmire` → `quellskin`, `halo_expanse` → `thren_sod`, `vesh_coils` → `vesh_crust`), then falls back
  to vanilla's `end_stone` rule unchanged. On a bump, check vanilla's file is still that one rule; if it gained more, keep ours as a
  `sequence` of our biome conditions followed by the new vanilla rule. See `docs/end-update.md`.
- `data/minecraft/worldgen/noise_settings/end.json` — vanilla's, with our biomes' terrain added inside `final_density` (terms multiplied by
  `reticula:end_cell_weight`; see `docs/end-update.md`) and the "Final Density" debug entry dropped. On a bump, diff vanilla's file and carry changes over.
- `data/minecraft/tags/fluid/{swimmable,entity_floatable}.json` — add void brine (they merge).
- `data/minecraft/dimension_type/the_end.json` — exact vanilla copy with only `min_y: -64`, `height: 384`,
  `logical_height: 384` changed. On a version bump, re-copy the new vanilla file and reapply those three values.
- `data/minecraft/worldgen/biome/deep_{,cold_,lukewarm_,frozen_}ocean.json` — exact vanilla copies with only
  `water_color`, `visual/water_fog_color` and `visual/water_fog_end_distance` changed. Re-copy and reapply on a bump.
- Progression rework (see `docs/progression.md`): `data/minecraft/loot_table/blocks/stone.json` (vanilla copy + a `gathers_rocks` entry
  and a `breaks_stone_into_rocks` entry ahead of the cobblestone entry), `data/minecraft/advancement/recipes/building_blocks/*_planks.json`
  (vanilla copies with `has_logs` swapped for `has_hatchet`). Re-check each against vanilla on a bump.
- `data/minecraft/advancement/recipes/decorations/crafting_table.json` — vanilla copy with the `unlock_right_away` tick criterion swapped for `has_hatchet` (otherwise vanilla unlocks the oak table at once, bypassing the lock). Re-copy and reapply on a bump.
- The clay furnace checks `reticula:clay_smelting` recipes (`ClaySmeltingRecipe`, same JSON shape as smelting) before vanilla smelting. Only it gives nuggets for raw copper (`recipe/copper_nugget_from_clay_smelting_raw_copper.json`, 3 per raw copper); the vanilla furnace and blast furnace give one ingot, smelters give more (see "Ore yield" in `smelting.md`). No classtweaker needed (it isn't a vanilla furnace).
- Wood workstation variants (`<wood>_{cartography_table,fletching_table,smithing_table,loom,lectern,composter,barrel}`, 12 woods each (composter: 13, spruce included), every wood but the
  one vanilla's texture uses): `ReticulaRecipeProvider` overrides vanilla's recipe ids (`WORKSTATION_RECIPE_IDS`) so the vanilla block needs that base wood
  (barrel spruce, cartography/smithing dark oak, fletching birch, lectern/loom oak). Cartography/smithing/loom menus hardcode the vanilla block in
  `stillValid`, hence `Reticula{CartographyTable,Smithing,Loom}Menu`; fletching tables go by `#reticula:fletching_tables`; lectern/barrel are valid
  blocks of vanilla's block entity types. They're job sites through `PoiTypes.registerBlockStates` (opened in `reticula.classtweaker`,
  one call per variant in `ReticulaBlocks`; recheck that method on a bump). Villager farmers only compost into `Blocks.COMPOSTER` (`WorkAtComposter`). Textures: `dev_textures/workstations/gen.py`.
  The vanilla composter is the "used" composter: any wooden slabs around one dirt.
- `data/minecraft/loot_table/blocks/oak_leaves.json` — vanilla copy (as 26.4 datagen formats it) with the apple pool swapped for `reticula:acorn` and its fortune chances ×4 (2% base, same as the stick pool). Re-copy and reapply on a bump.
- Advancement tree (see `docs/advancements.md`): `data/minecraft/advancement/story/{mine_stone,smelt_iron}.json` are
  exact vanilla copies with only `parent` changed (→ `reticula:story/rock`, `story/hot_topic`);
  `story/root.json` is a vanilla copy plus a `log` criterion OR'd with `crafting_table` (crafting tables are locked until
  a hatchet). Re-copy and reapply on a bump; check no new vanilla story advancement should be re-parented too.
- `assets/minecraft/items/{copper,iron,golden,diamond,netherite}_{pickaxe,axe,shovel,hoe,sword,spear}.json` — vanilla's item model wrapped in a `select` on `reticula:handle_wood` (fallback = vanilla's model). If vanilla changes one of these files, rewrap it; if a vanilla tool texture changes, rerun `dev_textures/handled_tools/gen.py` and reinstall.
- `assets/minecraft/atlases/blocks.json` — adds only `entity/enchantment/enchanting_infuser_book` (atlas files merge, so nothing of vanilla's is
  replaced). `EnchantingInfuserRenderer.submit` is a copy of `EnchantTableRenderer.submit` with that sprite: re-diff it on a bump.
- `data/minecraft/tags/villager_trade/librarian/level_{1..4}.json` — vanilla copies (`replace: true`) minus the
  `emerald_and_book_enchanted_book` trades, so librarians sell no enchanted books (see `docs/enchanting.md`). Re-copy and re-strip on a bump.
- `data/minecraft/tags/**` — confirm each tag file still exists in vanilla; a renamed tag is silently ignored
  (26.4 renamed `freeze_immune_entity_types` → `immune_to_freezing`).
- Deprecation warnings that vanilla itself still triggers (`FluidTags.WATER`/`LAVA`, `ofLegacyCopy`, `isSolid`,
  `hurt`, `removeComponentsFromTag`, `Mth.getSeed(int,int,int)`) are not migration debt — leave them.
