# Sky lagoons (floating slime islands)

Built 2026-12-28, compile-checked only, not seen in game yet. User's choices: tropical look, slime wood as the reward,
no built-in way up (build or glide).

## Generation
- Structure `reticula:sky_lagoon` (`worldgen/SkyLagoonStructure`, `SkyLagoonPiece`), any Overworld biome,
  spacing 96 / separation 48 chunks (32 / 12 put three in one view; the user wants them pretty rare). Find one with `/locate structure reticula:sky_lagoon`.
- Main island radius 15-21 with a water pool and 4-7 jellypalms, plus 0-2 islets with one palm. Waterline y 225-285 (above the
  clouds at 192; usually 225-249) and at least 80 above the ground at its centre; over very high peaks it doesn't generate.
- `postProcess` runs once per chunk, so shapes come only from the piece's saved seed. Never read the world or the
  passed-in random to decide a shape, or islands get seams at chunk borders.
- Step is `top_layer_modification`, after vegetation, so grass and trees still grow on the ground below.
- Tropical slimes come from the structure's `spawn_overrides`; `ReticulaEntities` limits them to lagoon turf, in any light.

## Blocks
- **Lagoon turf** bounces and cancels fall damage (sneaking stops both), spreads to **lagoon loam** like grass to dirt (light 9+), dies back to it when covered or under water; bone meal
  grows reef tufts and the odd sprout. **Lagoon jelly** is a full slime block. **Jelly strands** are climbable.
- **Jellypalm**: log, wood, stripped versions, planks (hatchet-locked, sawmill), fronds (decay like leaves), sprout (also
  grows on normal sapling ground). The trunk leans up to 4 blocks. Burns and works as fuel like overworld wood.
- Not yet: stairs, slabs, doors, furniture, log variants, stumps, potted sprout.

## Textures
14 files in `textures/block/`, approved and installed 2026-12-28. Source `dev_textures/sky_lagoon/gen.py`, finished set in
`dev_textures/final/sky_lagoon/`. Slimy green turf over blue loam (user's choice), blue trunk and fronds, coral-pink timber.
Turf and loam are randomly rotated in four directions like vanilla grass and dirt. Loam strokes lean both ways so turned tiles do not show as swirls.
The dirt on `lagoon_turf_side` is loam's exact pixels, so change both together (`gen.py`).

## Sounds
Three sound sets (`data/reticula/block_sound_set/`, keys in `ReticulaSounds`): `lagoon_turf` = grass (also fronds,
sprout, reef tuft), `lagoon_loam` = gravel like vanilla dirt, `jellypalm` = wood. `sounds/client/HoneySoundLayer` plays the
matching honey block sound on top at 0.8 volume (honey over slime: user's choice). Lagoon jelly and jelly strands are plain honey.
