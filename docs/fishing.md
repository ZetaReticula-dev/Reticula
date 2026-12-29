# Fishing

Built 2026-12-27, not yet played in game. Code: `items/custom/fishing/`. No mixins; one classtweaker line (`FishingHook.nibble`).

## Catches

- `FishingCatches` adds one nested table per kind of water to vanilla's `gameplay/fishing/fish` pool with `LootTableEvents.MODIFY`
  (vanilla's file is not replaced). Tables: `data/reticula/loot_table/gameplay/fishing/<water>.json`, matched to the
  biomes in `docs/fish.md`. Weight 150 against vanilla's 100, so about 60% of fish are ours; junk and treasure odds are vanilla's.
- Trophy fish (sturgeon, gar, tuna, swordfish, anglerfish) have low weights and a `quality`, so Luck of the Sea helps.
- New fish: add it to the water tables and give it a motion + difficulty in `FISH_FIGHTS` (default: darting, 0.3).

## Minigame

1. Reeling in during a bite (`UseItemCallback`, server side) rolls the catch at once, keeps it in a `Fight`, holds the hook's bite
   timer open and sends `StartPayload` (kind, motion, difficulty, luck, seed: not the item).
2. `FishingMinigameScreen` runs `FishingMinigame` (plain Java, 20 ticks/s). Hold click or Space to raise the net; keep it over the
   catch until the bar is full. Empty bar, Esc or 60 s = it got away. The game doesn't pause.
3. On a win the server calls the rod's normal `use`, so wear, XP, stats and advancements stay vanilla; `MODIFY_DROPS` swaps in the
   catch rolled in step 1. The server refuses wins faster than `FishingMinigame.minTicks`. A loss costs nothing but the catch.

- Kinds: fish (`#minecraft:fishes`), treasure (`#reticula:fishing_treasure` or anything enchanted), trash (the rest).
- Motions: DART, GLIDE, SINK (heavy), DRIFT (trash). Luck of the Sea makes the net 3 px taller per level.
- Icons are vanilla-rendered items, one per kind: largemouth bass, enchanted book, leather boots.
- Game rule `reticula:fishing_minigame` (default on); off = vanilla reeling. Hooked mobs and empty reels are always vanilla.
- Balance (made harder 2026-12-28, Stardew-like) was tuned with a simulated player that anticipates better than most people:
  at 0.25 s reactions trash and easy fish ~100%, treasure ~90%, anglerfish/sturgeon ~50-60%, swordfish ~5%; doing nothing
  wins (almost) never. Not yet judged by hand.
- Art: `dev_textures/fishing_minigame/gen.py` -> `textures/gui/sprites/fishing/` (panel and net only).
