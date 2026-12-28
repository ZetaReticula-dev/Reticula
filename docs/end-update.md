# The End Update: "Beyond the Rim" (design proposal)

Status: **phase 1 built (compile-only), 2026-12-21; textures redrawn 2026-12-28.** The three biomes and trees under *Biomes* exist in code.
Everything from *Mobs* down is still a proposal.

## Pitch

Vanilla's outer End is pale end stone, chorus, and a few cities. This update turns the outer islands into a place that feels
**alien**: the colours are wrong, the light comes from the plants, things float that shouldn't, the ground hums, and the sky moves.
It shouldn't read as "Nether but purple" or as dark fantasy. The goal is a strange, quiet, beautiful place you can get lost in, with
a reason to keep going back after the dragon is dead.

### Design pillars

1. **Nothing from Earth.** No leaves, bark, ferns, coral, mushrooms or jellyfish: an alien world didn't evolve here, so nothing
   should look like it did. Each biome gets one rule Earth life doesn't follow (crowns that float free, trunks that never touch,
   jelly that holds a tree up) and is built around it. The light comes from the life, in teal, magenta and gold against void
   black. Sound is low and resonant (chimes, hums, squelches) rather than growls. BetterEnd's slimy, glowing trees are the
   benchmark for how far to push it.
2. **Every biome gets all five layers** from [`living-world.md`](living-world.md): ground, plants, water (here: void brine),
   life and sound, landmark.
3. **Plug into our systems:** smelting/casting, cooking pot, furniture woods, enchanting tablets, guide books, worn hats.
   Avoid stand-alone mechanics.
4. **Few mixins.** Terrain, mobs, structures, foods and effects all have data-driven or Fabric API routes. The one mixin so
   far lays the biomes out in cells (see *Technical routes*).
5. **The centre island stays vanilla.** The dragon fight and the gateway are unchanged; the update starts past the gateway.

---

## Inspiration: what players love about End mods

We take the *ideas* that made these popular. We copy no names, mobs, textures or layouts.

| Source | What players love | What we take |
|---|---|---|
| Enderscape | Verticality, nebula particles, each biome has its own mood | Ambient particles and sound per biome, tall vertical islands |
| BetterEnd | So many biomes, glowing plants everywhere | A lush, varied biome set; light from the flora |
| Nullscape | Dramatic terrain: arches, overhangs, floating shards | Reshape the outer island noise (data-only) |
| Endergetic Expansion | Floating, bouncy, friendly creatures | A gentle floating mob; bouncy/low-gravity plants |
| Outer End | Crystal biomes, a cool blue palette | Growing crystal spires that ring |
| Unusual End / Phantasm | A dreamlike, pastel, almost underwater feel | "Shallows" biome full of void brine and drifting fauna |
| Stellarity | Void fishing, a reason to re-fight the dragon | Fishing at the island edge; a reward for every dragon kill |
| Community wishlists (mob votes, Reddit) | End ships and trees, flying mounts, auroras, better chorus | Every one of these is covered below |

---

## World layout

```
 centre island (vanilla)  ──gateway──►  THE RIM (new biomes, reshaped terrain)  ──►  THE FAR DRIFT (rare, extreme)
     0 – 1000 blocks                       ~1000 – 6000 blocks                        6000+ blocks
```

- **The Rim:** the main ring. Vanilla's highlands/midlands/barrens are replaced or joined by the biomes below.
- **The Far Drift:** the outer edge. Islands get smaller and sparser and float higher. The rarest biome and the boss
  structure are only found here, which gives elytra and the mount a reason to exist.
- **Terrain (built):** `data/minecraft/worldgen/noise_settings/end.json` is vanilla's End with extra terms, each multiplied by
  `reticula:end_cell_weight` (`EndCellWeightFunction`: 0 outside the biome and on its border, 1 from about 24 blocks in). So only
  our biomes change; vanilla biomes and the dragon island match vanilla block for block (0 of 14,235 sampled columns differed over 2 seeds).
  Quellmire: flattened. Halo Expanse: islets floating at about y 80-115. Vesh Coils: tall fins to about y 95 with holes through them that
  make arches. All three: spikes hanging under the islands.

### Palette (shared)

| Swatch | Hex | Use |
|---|---|---|
| Void | `#0B0714` | Shadows, outlines, sky base |
| Coil magenta | `#5A1F4A` | Vesh stems and crust, shadowed stone |
| Ender teal | `#3FE0C5` | Glow, brine, jelly |
| Chorus magenta | `#C24FB8` | Chorus, blossoms |
| Starlight gold | `#F4D27A` | Thren planks and halos, starmetal, highlights |
| Pale stone | `#E6E2B0` | End stone base (vanilla) |

Per the texture rules (Jappa guidelines, compare to vanilla, hand-placed pixels): blocks stay restrained and get their glow
from a few emissive pixels. Items can be punchier.

---

## Biomes

### Built: phase 1

Three biomes share the outer End with vanilla in **cells** (`worldgen/EndBiomeCells` via `TheEndBiomeSourceCellsMixin`).
The outer End is cut into Voronoi cells about 190 blocks across with wavy, noise-warped borders. Each cell rolls its biome
from the world seed: 75% vanilla, one twelfth (8.33%) each new biome, so a quarter of the outer End is new (user, 2026-12-28; `EndBiomeCells.VANILLA_SHARES`). Any biome can border any other, and a cell is one biome from peak to
rim. The mixin wraps `createResolver`, not `getNoiseBiome`: Fabric's hook on the latter always cancels, and dev launches shuffle
mod order, so our biomes used to vanish for whole sessions at random. The mixin only swaps vanilla's highlands, midlands and barrens. The central island, the small end islands and anything
another mod put there through Fabric stay as they are. The biomes are still registered with Fabric's `TheEndBiomes`, but only as
the midlands and barrens of themselves, which Fabric never picks. That registration is what puts them in the End biome source's
possible-biome set, without which their features would never generate. (Fabric's own picker was tried first: it chooses every
biome from one noise value, which made nested bands and, at equal weights, about 59% vanilla and almost no Vesh Coils.)
Each biome's ground is laid by our `material_rule/end.json` override (see `vanilla-overrides.md`).
The ground blocks are nylium-like (`EndSodBlock`): they die back to end stone under an opaque block, and bone meal sprouts their
biome's undergrowth. All three woods are **fireproof** like crimson/warped, so they get no flammability entry and no fuel value.
Each placed ground block gets one of four random turns, like vanilla grass (`createEndSod` in the model provider). Their tops must tile at any turn: vesh cracks cross each edge only at its middle, quellskin has one blister across the middle of each edge (`dev_textures/ground_rotation/notes.md`).
Their plants root only on `#reticula:supports_end_vegetation` (the three grounds and end stone).

The forests are **open groves with clearings, and the giants are the landmarks** (user, 2026-12-28: the old dense forests felt cluttered
and roofed the giants out of sight). Measured over 600 ground spots per biome on real terrain, before -> after: open sky above eye level
5-23% -> about 70%, giants' tops in view 3-18% -> 55-69%, small trees per chunk 7-9 -> about 2. Check these again when adding a tree or plant.
- **Giants sit on a grid:** `reticula:spaced` (one chunk in each 5x5 cell, never nearer than 2 chunks) plus `offset` 8/8, so they stand at
  the middle of their chunk. That matters: a feature may only write to the 3x3 chunks around its own, so from the middle a tree can reach **23**
  blocks each way (`TreeBrush.REACH`) instead of 15. `TreeBrush` skips anything past that.
- **Small trees grow in groves:** `minecraft:noise_based_count` makes thick patches and empty glades, and `reticula:clear_of_giants`
  (`ClearOfGiantsPlacement`) keeps them 20 blocks off every giant. Its spacing, separation and salt must equal the giants' in all three biomes.
- Turn the density up or down with `noise_to_count_ratio` in `trees_{quell,thren,vesh}.json`.
- Placement uses the `WORLD_SURFACE_WG` heightmap (the bare terrain), not `MOTION_BLOCKING`, which rises to the crowns. It also ignores brine
  pools, so `AlienTrees.giantFoot` looks down through them; it also refuses spots over an island's edge or on thin islets.
- Trunks grow up through other trees' crowns, and small trees keep 3 blocks from other trunks (`AlienTrees.hasRoom`). Saplings follow the same rule.

**Giant trees** are about 85-120 blocks tall and up to 46 wide, drawn with `TreeBrush` (tubes along a curve, balls, rings at any tilt):
- **Giant quell**: a trunk on 6-7 arched roots you can walk under, veins of bladder light winding up it, side arms with small bells, and on top a
  see-through membrane bowl 40 wide, ribbed with stem, holding a pool of **void brine** that glows through from below. The pool is sealed with
  membrane wherever brine would touch air (0 leaks in 40 test trees), so it never flows.
- **Giant thren**: a fluted spire broken into four pieces that hang above each other with a halo round each gap, five blade roots, a rising spiral
  of floating splinters, and three rings (up to 42 wide) at different tilts around a floating core.
- **Giant vesh**: three strands standing far apart on the ground, winding into an open cage around a glowing heart of pods, then splitting into
  nine tendrils that curl over with pod clutches. Thin pale strands (stripped stem) wind the other way.

#### Quellmire: the slimy one
Wet teal flats whose ground, **quellskin**, squelches underfoot (honey sounds). Warped-spore motes drift through the air, with slime squishes and a low loop.
- **Quell tree** (`QuellTreeFeature`), three shapes: a swaying jelly **stem** with one or two small **membrane** bells near the top, a crook that bends
  over and hangs a glowing **bladder** like a lantern, and a squat stump of bladders. **Quell drips** (weeping-vine mechanics) trail from them.
- **Membrane** is see-through, merges into one sheet like slime and *swallows* falls (hay-bale damage) instead of bouncing.
- **Bladder** glows (light 12); breaking one gives a **quell bud**, the sapling. **Seepcups** (light 7) dot the ground.

#### Halo Expanse: the floating one
Pale **thren sod** under violet fog, with end-rod sparks and amethyst chimes.
- **Thren tree** (`ThrenTreeFeature`), three shapes: a bare chitin-white **stalk** (bone sounds) with two narrow glowing **lattice halos**, a stalk
  whose top half floats inside a halo standing on its edge, and a stump with a column of splinters hanging over it. Nothing holds them up.
- **Wisp bulbs** hang 1–5 blocks up in empty air, needing no support, and shed sparks. Breaking lattice can drop a **thren seed**.
  **Filament tufts** cover the ground.

#### Vesh Coils: the unsettling one
Dark magenta **vesh crust** (sculk sounds) under near-black fog, with reverse-portal motes, sculk clicks and the soul-valley drone.
- **Vesh tree** (`VeshTreeFeature`), three shapes: two **stems** twisting around nothing up to a knot of **blinkpods**, a strand that arches over and
  dives back into the ground, and one that curls up like a watch spring around a clutch of pods.
- **Blinkpods** open and shut on their own random ticks (light 12 open, 1 shut, with a soft chorus sound), so a canopy slowly
  blinks out of step with itself. Breaking one can drop a **vesh tendril**. **Coil sprouts** cover the ground.

#### What each wood has so far
Stem/stalk, wood, both stripped versions (axe-strippable), planks (4 per stem; locked behind a hatchet like every plank), canopy
blocks, a sapling, a ground block and undergrowth. Since 2026-12-28 also everything hardwood has: stairs, slab, vertical slab, wall,
fence, gate, door, trapdoor, shutter, button, pressure plate, the furniture family, cutting board, stumps and stem
stairs/slabs/walls. Not yet: tool handles (they need a texture per tool), signs, potted saplings. Set textures: `dev_textures/end_wood_sets/gen.py`
(furniture recoloured like hardwood; doors and trapdoors hand-drawn). Their recipes sit in `ReticulaRecipeProvider.buildEndWoodRecipes()`,
because `buildRecipes()` is at Java's 64 KB method limit: **new recipes go in a method of their own.** For the biome blocks, textures are done and installed (sources in `dev_textures/end_biomes_v2/gen.py`, finished set in
`dev_textures/final/end_biomes/`).

#### Block textures (`textures/block/`)
`quellskin`, `quellskin_side`, `thren_sod`, `thren_sod_side`, `vesh_crust`, `vesh_crust_side` (bottoms reuse `end_stone`);
`{quell_stem, thren_stalk, vesh_stem}` + `_top`, their `stripped_` versions + `_top`; `{quell,thren,vesh}_planks`;
`quell_membrane` and `quell_bladder` (translucent), `thren_lattice` (cutout); `blinkpod`, `blinkpod_open`; `quell_drip`,
`quell_drip_plant`; `quell_bud`, `thren_seed`, `vesh_tendril`, `seepcup`, `filament_tuft`, `coil_sprout`, `wisp_bulb` (cross sprites).

### Future biomes (to be redesigned to the same "nothing from Earth" rule)
The original list (Lumen Shallows, Prism Spires, Drift Hollows, Chorus Orchard, Aurora Barrens, the Hollow Heart) leaned on
Earth analogues: coral, ferns, jellyfish. They stay as slots for later phases: Aurora Barrens (fallen stars and starmetal),
Drift Hollows (low-gravity islets), the Hollow Heart (the boss biome, with plants growing downward). Each needs its own alien
rule before it's built. Chorus Orchard may be dropped now that the vanilla highlands still carry chorus.

---

## Mobs

| Mob | Biome | Behaviour | Drops / use |
|---|---|---|---|
| **Lumen Jelly** (rename: too Earth-like) | Quellmire | Passive, drifts slowly, pulses light. Can be scooped into a bucket like an axolotl | *Jelly*: food that gives short Slow Falling; *glow membrane* for lanterns |
| **Gloam Stalker** | Vesh Coils | Tall, thin and faceless. It only moves while you **aren't looking** at it and freezes when you are. Never attacks if you keep eye contact | *Stalker eye*: a rare ingredient for the Stargazer's Hood |
| **Glassback** | Prism Spires | Neutral crawler with a crystal shell. Hit it and the shell sheds shards; break the shell and it turns aggressive | Prismite shards, *living crystal* |
| **Void Ray** | Rim skies, mainly Drift Hollows | A huge manta that glides around islands. Feed it chorus to tame it. **Rideable flying mount** once saddled | Endgame transport between islands |
| **Murmurling / Skimmer / Chorus Moth** | Various | Small ambient critters, purely for life and sound | — |
| **Shulker juvenile** | Chorus Orchard | A small wandering shulker that settles into an adult when it finds a city | Lets players farm shulkers without killing a city |

### Boss: The Orrery Sentinel
It waits at the heart of the **Orrery** in the Hollow Heart: a floating observatory of brass rings around a captured star.
- **Phases:** (1) the rings spin and fire star-shards along their orbits, so you dodge in 3D under weak gravity; (2) the rings
  break off and become separate attackers; (3) the star core is exposed and pulls you toward it.
- **Drops:** the **Star Core** (a beacon-like block that makes a small gravity well), the Orrery's enchanting tablets, and a
  music disc.

---

## Starmetal: a new metal tier

**Fallen stars** appear in the Aurora Barrens: craters with a glowing ore core that cools over a few in-game days.
- Mine *raw starmetal*, melt it in a **cinder smelter** into **molten starmetal** (a violet-white hot glow, distinct from the other
  molten metals; see [`smelting.md`](smelting.md)), and cast it with the existing casts. Same units: nugget 10 / ingot 90 / block 810.
- **Tools** aren't just higher numbers. Each one gets one utility: the pickaxe *phases* (breaks the block behind the target too,
  sneak to turn off), the axe fells a whole quell, thren or vesh tree, the sword hits a little further.
- **Armor set bonus, "Tethered":** the first time per day you fall into the void, you're pulled back to the last island you
  stood on. This is the most-requested End quality-of-life feature.
- Sits **beside netherite**, not above it: netherite stays the combat tier, starmetal is the exploration tier.

---

## Hooks into existing systems

| System | What the End adds |
|---|---|
| Furniture | Quell, thren and vesh families (built) |
| Cooking pot | Void brine broth, jelly dishes, the chorus line, driftcap stew. The *Starlit* buff (night vision plus slow falling) on some dishes only, per the farming design |
| Smelting / casting | Molten starmetal, prismite casting into lenses |
| Enchanting | Tablets in Rootbound Shrines and the Orrery, plus two End-themed enchantments (e.g. *Tethering* for boots, *Resonance* for picks) |
| Guide books | **"An Atlas of the Far End"**, a data-driven book that fills in as you visit biomes (one entry per biome, unlocked by an advancement) |
| Worn hats | **Stargazer's Hood**: shows the aurora outside the Barrens and makes Gloam Stalkers visible through walls |
| Advancements | A new branch spliced into vanilla's End tab (see `advancements.md`) |
| Dragon | Every dragon kill drops **dragon scales**, so respawning it is worth doing (a popular request) |
| Fishing | **Void fishing** with a *void lure*, cast off an island edge. Catches void-touched fish, lost loot and rare pearl fragments |

---

## Sky and ambience

This is what will make the update look alien, so it gets a section of its own.

- **Per-biome ambience (data-only):** biome JSON `effects`: particles (teal motes, chorus pollen, prism glints), ambient loop,
  mood sound, additions, and our own music tracks.
- **The sky:** replace the End's flat static sky with a slow nebula drift, distant planets and the aurora curtains, which get
  stronger in the Aurora Barrens. Needs a custom sky renderer. Fabric's `DimensionRenderingRegistry` covered this in earlier
  versions, so **check it still exists on 26.4** before planning around it.
- **Sound palette:** glass chimes, low drones, whale-like Void Ray calls, wind over open void. Nothing that growls.

---

## Technical routes (one mixin so far: the biome cells)

| Feature | Route |
|---|---|
| Biomes in the outer End | `TheEndBiomeSourceCellsMixin` + `EndBiomeCells` (cell layout); `TheEndBiomes` midlands/barrens registration only to add them to the possible-biome set |
| Terrain shape | `data/minecraft/worldgen/noise_settings/end.json` + our density function type `end_cell_weight` (`ReticulaDensityFunctions`) |
| Plants, crystals, trees, fallen stars | Configured/placed features, hand-written JSON like our existing ones |
| Structures | Vanilla end cities, by adding our biomes to `data/minecraft/tags/worldgen/biome/has_structure/end_city.json` (user, 2026-12-28; custom End structures were tried as concepts and rejected) |
| Void brine | Built: `fluids/VoidBrineFluid`. Light 11, flows slower and half as far as water, no infinite sources, drowns nothing, doesn't hurt endermen (not in the `water` tag; it is in `swimmable` and `entity_floatable`). Drawn with vanilla's water textures tinted `#3FE0C5`. Pools from `lakes_void_brine` (2 tries a chunk in the Quellmire) and `lakes_void_brine_rare` (1 chunk in 10 in the other two) |
| Low gravity (driftmoss, Hollow Heart) | Block `stepOn` / biome-checked tick applying Slow Falling; puffbloom uses vanilla's bounce pattern |
| Gloam Stalker "freeze when looked at" | Its own goal, reusing vanilla's enderman look check |
| Tethered set bonus | `ServerLivingEntityEvents.ALLOW_DAMAGE` on void damage |
| Void fishing | Its own `void_lure` projectile entity. Changing the vanilla fishing hook would need a mixin, so we don't |
| Sky | `DimensionRenderingRegistry`, if it's still in 26.4. If not, **this is the one feature that might need a mixin**: ask first |
| Dragon scales | Loot table / `LootTableEvents` |

All registration goes through the shared `Reticula*` classes as usual, with no `EndBlocks`-style class. Behaviour classes can
live in `blocks/custom/end/`, `entities/custom/end/` and so on.

---

## Phases

1. **Foundation:** ✓ Quellmire, Halo Expanse, Vesh Coils with their trees, grounds and undergrowth. Textures done, end cities spawn in them.
   Wood building sets + furniture, terrain reshape and void brine: built 2026-12-28, compile-checked, not seen in game yet.
2. **Wonder:** Drift Hollows, Glassback, Void Ray (mount), Wreckfall.
3. **Depth:** Aurora Barrens, fallen stars and starmetal, Gloam Stalker, Stargazer's Hood, void fishing, the Atlas book.
4. **Climax:** Far Drift, Hollow Heart, the Orrery and its Sentinel, the custom sky, dragon scales.

## Open questions

- Should the new biomes *replace* vanilla's outer biomes or join them? (Joining keeps vanilla End cities common.)
- Should starmetal sit beside netherite (as proposed) or above it?
- Is the Void Ray mount too strong next to elytra? One option: it can't fly above build height or in the overworld.
- How many new music tracks and discs?
