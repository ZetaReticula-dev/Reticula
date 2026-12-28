# Wild fish

22 fish (8 freshwater, 6 ocean, 8 other). Built 2026-12-27, compile-only so far.

- **Entity:** one class, `entities/custom/WildFish` (vanilla `Cod` + a school size; 1 = loner). Each species is its own
  `EntityType` in `ReticulaEntities`, with its own hitbox, health and spawns. `FollowOwnKindGoal` replaces vanilla's flock goal,
  which groups by Java class and would mix species.
- **Models:** `entities/custom/client/FishModels` is **generated**. Change `dev_textures/fish_entities/<fish>/gen.py`, then from
  `dev_textures/` run `python -I fish_entities/build_all.py` and
  `python -I fish_entities/export_java.py ../src/main/java/usa/reticula/entities/custom/client/FishModels.java`
  (it checks every face against the preview geometry first). Skins: `textures/entity/fish/`, copied from `final/fish_entities/`.
- **Animation:** `FishModel`; a species picks a `FishModel.Swim` (SMALL, LARGE, FAST, EEL, FLAT) in `ReticulaClient`.
- **Drops:** the raw fish item (`Foods.COD` values) + 5% bone meal, hand-written loot tables.
- **Buckets and spawn eggs:** `<fish>_bucket`, `<fish>_spawn_egg`; pickup is vanilla's `Bucketable`. Art:
  `dev_textures/fish_eggs_buckets/gen.py` (writes `out/`, copied to `textures/item/`). Our buckets don't count for vanilla's
  Tactical Fishing advancement.
- **Tags:** the fish are in the same five vanilla entity tags as cod, and the items in `minecraft:fishes`, buckets in
  `minecraft:nautilus_bucket_food` and `c:buckets/entity_water`.

## Spawns

All `WATER_AMBIENT`. Freshwater rule: two deep, from 13 below sea level up. Ocean: vanilla's surface rule. Anglerfish: 20+ below
sea level. Cavefish: dark water 13+ below sea level.

| Where | Fish |
|---|---|
| River | bass, bluegill, trout, perch, pike, catfish, carp, sturgeon, eel |
| Frozen river | arctic char, trout, perch, pike |
| Swamp | bass, bluegill, catfish, carp, alligator gar |
| Mangrove swamp | alligator gar, catfish, eel |
| Jungles | piranha (jungle rivers count as river biome, so only water inside the jungle itself) |
| Cherry grove | koi |
| Ocean | mackerel, herring, flounder; deep: tuna, swordfish |
| Cold ocean | herring, mackerel, flounder, arctic char |
| Lukewarm ocean | red snapper, mackerel, tuna, swordfish |
| Warm ocean | lionfish, red snapper, swordfish |
| Frozen ocean | arctic char |
| Any deep ocean | anglerfish |
| Dripstone and lush caves | cavefish |

## Open

Cooked versions and fillets, own sounds, a glowing anglerfish lure, attacks (piranha).

Fishing them up: `docs/fishing.md`.
