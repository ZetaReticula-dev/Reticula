# Living World — biome audit and idea list

Goal: every biome should have something to notice, pick up, hear and find. Each biome is checked against five layers:

- **Ground**: clutter you walk past or pick up (rocks, sticks, bones, stumps)
- **Plants**: wild crops, bushes and flower patterns
- **Water**: what grows or lies at the water's edge
- **Life & sound**: particles, ambient sounds, small critters, mobs
- **Landmark**: small structures worth walking over to

✓ = already in the mod (as of 2026-12-21). Everything else is a proposal; nothing here is committed to.

## Status

### Already in vanilla 26.4 (don't rebuild)
Checked against the 26.4 rc-2 biome and feature JSON:
- **Fallen trees**: oak, birch, spruce, jungle and poplar, inside the tree selectors of forests, taigas, jungles, plains, savannas, windswept and snowy biomes. Dark forest has fallen oak and birch.
- **Abandoned camps** (jigsaw tents + chests) in 18 biomes: bamboo/sparse jungle, birch and old growth birch, cherry grove, dappled forest, flower forest, forest, meadow, both old growth taigas, pale garden, savanna, snowy taiga, swamp, taiga, windswept forest, wooded badlands.
- Leaf litter, bushes, firefly bushes (near water), wildflowers (birch forest, meadow), dry grass and dead bushes (desert, badlands), mossy forest rocks (old growth taigas), sweet berries (taigas), pale moss.
- No overworld biome has `audio/ambient_sounds` or `visual/ambient_particles`; only the Nether does.

### Built 2026-12-21 (compile-checked only, not seen in game yet)
Surface landmarks (farm, prospector camp, oasis, shepherd's hut, coffee plantation) use the `reticula:spaced` placement (`worldgen/SpacedPlacement`, a structure-set style grid: 11/5, 10/4, 8/3, 7/3, 6/2 chunks spacing/separation) instead of `rarity_filter`, so they can't bunch up; the "1 in N chunks" figures below are now that grid's average. Those are tries: a landmark still gives up on uneven or wet ground (about half do). The hut and plantation search their whole chunk for a flat spot (`LandmarkPlacement.findFlat`). Verified on a test server 2026-12-25 (farm, camp, oasis, hut, plantation, stumps, frosted rocks all generate). All placement is in `worldgen/ReticulaConfiguredFeatures`; configs are hand-written JSON in `data/reticula/worldgen`.

| Pass | What | Where |
|---|---|---|
| 1 | `patch_loose_rock_rocky`: rocks on stone, gravel, coarse dirt, tuff, calcite and cobble surfaces | every overworld biome but oceans (the surface check limits it) |
| 1 | Warm beaches get fewer pebbles than other water edges: `patch_beach_grey_rock` (4 tries) replaces `patch_loose_rock` (12), and `patch_beach_loose_flint` (2) replaces `patch_loose_flint` (6) | `minecraft:beach` |
| 1 | `patch_loose_flint_gravel`: flint pebbles on gravel | same |
| 1 | `cave_loose_rock` (y 0–60) / `cave_deepslate_loose_rock` (bottom–0) | cave floors, underground decoration step |
| 1 | `<wood>_stump` placed features for all 12 stump woods | each wood's own biomes; rare oak stumps on plains; nylium for crimson/warped. Snowy forests are skipped (snow layer) |
| 1 | `fallen_acacia/dark_oak/cherry/pale_oak_tree` (vanilla `fallen_tree` type) | savannas / dark forest / cherry grove / pale garden |
| 1 | Boulders (`block_blob`): andesite, mossy cobblestone, sandstone, cobblestone | windswept hills, stony peaks, meadow / plains, forests / desert / stony shore |
| 1 | Wild crops in empty biomes: carrots (dark and dappled forest), onions (cherry grove), tomatoes (jungles) | |
| 2 | Retextured loose rocks: `mossy_`, `sandstone_`, `red_sandstone_`, `deepslate_`, `blackstone_`, `end_stone_loose_rock`. All drop `rock` and are knapping surfaces | green biomes / desert and beach (beach: 2 tries per chunk, `patch_beach_loose_rock`) / badlands / caves below y=0 / Nether / outer End |
| 3 | `twigs` (drop 1–2 sticks), `bone_pile` (1–3 bones), `molehill` (no drop; switched off 2026-12-25, block kept, not added to any biome). `GroundClutterBlock`, no items. `twigs` has three layouts with their own textures and models (each drawn pixel raised in the model, source `dev_textures/twigs_b/gen.py`, redone 2026-12-25); `bone_pile` has three layouts of the vanilla bone item and smaller bones (`dev_textures/bone_pile/gen.py`, 2026-12-25); `molehill` is built from vanilla textures. `bone_pile` and `pinecones` have no random offset so they stay inside their block | forest floors / desert, badlands, soul sand valley / plains, meadow, forest |
| 4 | `wild_wheat` (BushBlock, vanilla `wheat_stage7` texture, drops wheat seeds + 50% wheat) | plains, sunflower plains, savannas |
| 4 | `OvergrownFarmFeature`: 7x7 broken fence ring, mixed wild crops, scarecrow (sometimes toppled), chest `chests/overgrown_farm` | plains, sunflower plains (1 in 110 chunks) |
| 4 | `ProspectorCampFeature`: cold campfire, water cauldron, lantern post, log seat, rails, barrel `chests/prospector_camp` | badlands, eroded badlands (1 in 90 chunks) |

### Built 2026-12-21, round 2 (compile-checked only, not seen in game yet)

| What | Where |
|---|---|
| `frosted_loose_rock` (loose rock model with snow on top, drops `rock`, knappable) and `spruce_stump_snowy`. Both step down onto snow layers: `offset y -1` + a `matching_blocks minecraft:snow` predicate | snowy plains/taiga/beach, ice spikes, grove, snowy slopes, frozen/jagged peaks; stumps in snowy taiga and grove |
| Termite colonies (see "Termites") | savanna, savanna plateau |
| Our loot in vanilla `chests/abandoned_camp_common_chest` (`items/custom/AbandonedCampLootEvents`): 1–3 of flint shard, bark, hemp/cabbage/tomato seeds, rock; 25% Field Guide | every vanilla abandoned camp |
| `OasisFeature`: elliptical pond on sand, grass ring, sugar cane, 1–2 jungle-log palms | desert (1 in 60 chunks) |
| `MinersCampFeature`: lantern, chest `chests/miners_camp`, crafting table, rails ending in cobble, cobwebs; refuses spots within 8 blocks of the surface | every overworld biome, cave floors y −48..40 (1 in 12 chunks) |
| `ShepherdsHutFeature`: 5x5 spruce cabin on a cobble footing, slab roof, wool bedroll, barrel `chests/shepherds_hut`, hay, lantern | meadow (1 in 45 chunks) |
| `CoffeePlantationFeature`: 7x9 rows of wild coffee on podzol, jungle-fence corners, trapdoor drying rack, cold campfire, barrel `chests/coffee_plantation` | jungles (1 in 40 chunks) |
| Wild `wild_coffee` / `wild_peppers` / `wild_blueberries` (coffee and peppers are BushBlocks; `wild_blueberries` is a sweet berry bush clone, `BerryBushBlock`: ages 0-3, planted with `blueberries`, picked by right-click) → `coffee_cherries` (roast in furnace/smoker/campfire → `roasted_coffee_beans`, Speed 30 s), `chili_pepper`, `blueberries` | jungles / badlands / taigas (blueberries also snowy taiga) + windswept forest |
| `seashells` (1 px tall boxes built from its texture by `dev_textures/living_world/seashells_model.py`; rerun it if the art changes; drops 1–2 `seashell`; seashell → 2 bone meal) and `pinecones` decal (drops 1–3 `pinecone`, small furnace fuel) | beach (1 try per chunk) / taigas + windswept forest |
| Critters: `butterfly` (6 wing patterns: monarch, orange-tip, morpho, swallowtail, rose, luna; art and 3D preview in `dev_textures/butterfly/`, redone 2026-12-25; daytime on grass; spawned by `entities/ButterflySpawner`, see "Butterfly spawning"), `crab` (creature, sand/gravel/mud; see "Crab" below). Spawn eggs for both. Fliers share `entities/custom/FlyingCritter` (vanilla bat wander without roosting); renderers in `entities/custom/client/CritterRenderers` | butterflies: plains, sunflower plains, flower forest, meadow, cherry grove, forests, dappled forest; crabs: beach, mangrove swamp |

Cattails were dropped: reeds already render cattail heads.

Reeds are freshwater only: ocean, beach and stony shore biomes are excluded in `ReticulaConfiguredFeatures`, and both `patch_reeds_*` placed features reject any spot with an ocean biome within 8 blocks. Don't widen that radius (or the patch's ±5 spread): reading biomes two chunks away crashes world generation.

All small ground clutter (loose rocks, twigs, bone pile, molehill, seashells, pinecones) is in `#minecraft:washed_away_by_fluids`; add new clutter to it. It has no collision, so mobs spawn in those spaces without any extra handling.

**Textures** for the round-2 content were approved and installed 2026-12-21 (source: `dev_textures/living_world/gen.py`, copies in `dev_textures/final/living_world/`). They cover the five new blocks, the six new items, the three spawn eggs and the critter skins. The frosted rock uses vanilla textures and need no art.

### Termites
A living block, no entity (chosen 2026-12-26). Code in `blocks/custom/termites/`, worldgen in `worldgen/TermiteMoundFeature`.
- `termite_nest` replaces the ground block under a multi-block mound of `termite_mound` up to 5x5 and 7 tall: all full blocks. `TermiteBlueprint` holds four shapes; shape and rotation come from the nest position. Worldgen builds it whole (1 in 80 savanna chunks, lowered from 12 as too common). Only mound blocks the colony built (`live=true`) crawl with particles and swarm when broken; player-placed ones are plain building blocks.
- The nest ticks every second and takes a bite about every 10 s, closest first, within 8 blocks: dead bushes, twigs, wild stumps (`natural=true`, set only by the stump feature files) and fallen logs. Logs become `chewed_log` first. About 24 bites = up to 3 more blueprint blocks, lowest first (which also repairs damage); a finished colony founds another 33-56 blocks away, never within 32 of a nest. Random ticks only patch the block above the nest and start the clock on worldgen nests.
- A "fallen log" is judged by shape: a sideways, unstripped overworld log run of 8 or less, on soil, with only natural blocks around it. A player's lone log lying on grass passes that test.
- Game rule `reticula:termites_eat_builds` (on since 2026-12-26) adds `#reticula:termite_build_food` (wooden blocks without block entities, standing trees included). Crimson and warped are never eaten.
- Breaking a live mound block sets the nest swarming for about 5 s (`reticula:termites` damage). The nest drops termites and fungus, or itself with Silk Touch.
- Textures (red earth, redone 2026-12-26 after the user's reference): `dev_textures/termites/gen_earth.py` draws the mound and nest, `gen_crawl.py` the animated faces; items and chewed log are from `gen.py`. `layer` (0-2, mound blocks underneath) picks burrowed, pitted or bare. `live=true` uses the `*_crawling` models, where termites walk from hole to hole; bare blocks never show termites (user's call). Breaking the nest clears `live` on its mound. The sounds are vanilla silverfish placeholders.

### Butterfly spawning
- `entities/ButterflySpawner` (a level tick event, like vanilla's `CatSpawner`): every 15 s on dry days it adds 1–2 butterflies 14–36 blocks from each player, next to flowers when it finds some, up to 3 within 64 blocks (turned down from every 3 s and 10 on 2026-12-26). Obeys the `spawn_mobs` game rule.
- Biomes: the `reticula:spawns_butterflies` biome tag.
- Category is `MISC`, not `AMBIENT`: the natural spawner's ambient cap (15) is shared with cave bats.
- Flight: `Butterfly` has no gravity (at its slow speed vanilla gravity beat its lift, so it only sank) and `pickTarget` aims 3–7 blocks above the ground, with a dip to 0–1 one time in five.
- `FlyingCritter.shouldRenderAtSqrDistance` widens the render distance. Vanilla scales it by hitbox, which hid butterflies past ~23 blocks while the natural spawner only places mobs 24+ blocks away, so nobody saw them (fixed 2026-12-25).

### Critter sounds and water
- Butterfly and crab sounds are cut from real CC0 recordings (sources in `dev_sounds/references/critters/SOURCES.md`) (synthesized ones were rejected as unreal, 2026-12-25). `dev_sounds/critters/options/gen.py` cuts three options per sound and a `preview.html` to choose from, `dev_sounds/critters/gen.py` holds the picks (2026-12-26), and `export.py` puts them in the mod (`dev_sounds/ogg.py`, using Audacity's libsndfile). Files in `assets/reticula/sounds/mob/`. The butterfly's idle flutter is option A (paper) at 0.15, chosen in game (2026-12-27): `Butterfly.getSoundVolume` 0.5 (also used by hurt and death) times `"volume": 0.3` on its three `sounds.json` entries. Keep the normal 16 block range: an 8 block one could not be heard. The set used before 2026-12-26 is in `dev_sounds/critters/previous/` (its `gen.py` is kept to read, its paths no longer resolve).
- Butterflies avoid water (climb when it is within 2 blocks below, never dip over it) and drown in about a second if they end up in it. Rain does not hurt them.

### Crab
Modelled on the Minecraft Live 2023 mob-vote crab: blue fiddler crab, one oversized claw, waves at nearby players and crabs.
- **Neutral** (`NeutralMob`, vanilla polar bear pattern): 6 HP, pinches for 2 when hurt, stays angry 10–20 s, doesn't call other crabs.
- **Sideways walk** is visual: `Crab.getSidewaysAmount` turns the model a quarter turn while walking, back to facing when it stops, waves or pinches.
- **Sounds** (`entity.crab.*`) are our own (see "Critter sounds"); `Crab.nextStep` makes the scuttle patter. Idle is claw ticks, one time in four bubbling; `WaveGoal` drums the claw as it goes up; a warning rattle follows 6 ticks after it picks a target (delay as in vanilla's `ZombifiedPiglin`).
- **Drops** 0–1 seashell. The claw in the offhand gives +3 `block_interaction_range` (placing, mining and using) through a vanilla attribute-modifier component.
- **Claw**: only source of `crab_claw`. A pinch that hurts a player wearing armor snaps it off; the crab calms down, shows a stub and regrows it in one Minecraft day.
- **Thieving**: now and then an adult snatches a survival player's main-hand stack, shows it in its claw and keeps away. Any hit (or death) drops it.
- **Breeding**: seagrass. One parent lays 1–3 `crab_eggs` (`CrabEggBlock`, a turtle egg subclass) on sand, gravel or mud; they hatch in about ten minutes.
- **Shinies** (`#reticula:crab_shinies`) are stolen far more eagerly. Seagrass buys held loot back, or takes a quarter off claw regrowth.
- **Shells**: adults shed `crab_shell` every 1–3 days; 3 bone meal, or 5 make a `crab_shell_helmet` (turtle-helmet stats).
- **Bucket of Crab** with a water bucket (keeps age, claw and eggs). **Crab rave**: they dance near a playing jukebox.
- **Art**: `dev_textures/crab/gen.py` (shell, helmet and bucket: `goods_final.py`); `render3d.py` there previews the skin on the model.

### Brown bear
Vanilla's polar bear in the woods: `BrownBear` extends `PolarBear`, so it is neutral, rears up before it swipes, defends its cubs, and can't be tamed. Unlike a polar bear it breeds: feed two adults a raw salmon each.
- **Forager** (goals in `entities/custom/bear/`, added 2026-12-29). A bear that is angry, hurt or burning drops all of them; cubs only follow food and eat it.
  - *Food nose*: follows a player holding `#reticula:brown_bear_food` (fish, berries, honey) and sits down to eat such items off the ground. The item is only used up at the last bite, so it can be snatched back. Fed bears ignore food for a minute.
  - *Berry raids*: strips ripe sweet berry bushes (vanilla's and ours). Obeys `mob_griefing`. Thorns don't hurt or slow it.
  - *Fishing*: slaps at open water (10+ source blocks in the 5x5) from the bank; 65% of slaps land a vanilla salmon. It makes the salmon from nothing, whether or not fish live there.
  - *Back scratching*: rears up against a tree with natural leaves and drops 1-2 `bark`, every 2-5 minutes at most. Player log builds don't count and the tree is unharmed.
- **Foxes are left alone**: vanilla's fox-hunting goal is removed, or bears would clear the taiga of them.
- **Spawns** in taiga, both old growth taigas and windswept forest, alone or as an adult with a cub (weight 4).
- **Drops** 0-2 leather and 0-2 salmon (cooked if it burned).
- **Model**: `BrownBearModel` (blocky head, deep muzzle, rump higher than the shoulders; redone 2026-12-29 after the user's reference picture). The cub is vanilla's baby polar bear model.
- **Sounds** are the polar bear's.
- **Art**: `dev_textures/brown_bear/gen.py`; `render3d.py` there previews the skins on the models.

### Still open
- **Biome ambient particles**: tried (spore motes in dark forest/swamps, white ash in the pale garden) and removed 2026-12-21 at the user's request. Don't re-add without asking.
- **Biome ambient sounds** (birdsong, crickets, frogs, wind): no fitting vanilla sounds, so this needs `.ogg` files.
- Herbs, fish critters, more landmarks from the biome list below.

---

## Shared building blocks

Most biome entries reuse these. Build them once, then place them per biome with configured/placed features.

| Building block | What it is | Notes |
|---|---|---|
| Loose rock / flint ✓ | Pebbles near water | Extend inland: rocky ground, gravel, cave floors |
| Pebble variants | Sandstone, red sandstone, deepslate, blackstone, end stone pebbles | Same block class, one per stone. Knappable or decorative only? |
| Twigs | Sticks on the forest floor, pick up by hand | Wood-age counterpart to pebbles; feeds kindling |
| Natural stumps | Our existing stumps for all 11 woods ✓ (block) — not generated yet | Placed in their wood's forest |
| Fallen logs | 3–6 block horizontal log, sometimes with moss carpet / mushrooms on top | Hand-written feature, one per wood type |
| Boulders | 2–5 block clumps of the local stone with pebbles scattered around them | Mossy cobble (plains/forest), andesite (hills), sandstone (desert), packed ice (snow) |
| Bones | Bone pile / skull decoration blocks | Desert, badlands, Nether, deep dark |
| Shells | Pick-up beach shells (clam, conch, scallop) | Decoration + maybe a crafting use |
| Mounds | Molehill / burrow decoration block | Plains, meadow, savanna |
| Ambient particles | Emitted from our own blocks' `animateTick` (no mixin) | Pollen (flowers/crops), seed fluff, embers |
| Biome sounds | Fabric biome modification: additions sound / mood sound | Birdsong, crickets, frogs, wind, dripping |
| Critters | Tiny ambient entities: butterflies, fish, crabs, beetles | Most work; maybe start with particles and only promote the best to entities |
| Wild crops ✓ | onions, carrots, potatoes, tomatoes, cabbages, lettuce, beetroots, rice, hemp | Extend to more biomes and add new ones (wheat, berries, herbs) |
| Abandoned sites | Small camps, ruined farms, carts, caches with Field Guide pages | One template set, reskinned per biome |

---

## Temperate

### Plains / Sunflower Plains
Has: wild onions ✓, lone apple trees ✓, wild hemp ✓ (bush biomes), loose rock/flint by water ✓, reeds by water ✓
- **Ground**: mossy cobble boulders with pebbles around them; molehill clusters; odd oak/birch stumps near lone trees
- **Plants**: wild wheat clumps (and barley/oats if added); flower drifts (dense single-flower patches instead of even sprinkle); short hedgerow lines of bushes; sunflower plains gets wild sunflower-seed heads to harvest
- **Water**: small reed-ringed ponds with wild beetroot/rice at the edge
- **Life & sound**: butterfly particles over flowers by day, cricket sounds at night, occasional wind gusts; grasshopper particle when walking through tall grass
- **Landmark**: overgrown farm plot (broken fence square, mixed wild crops, collapsed scarecrow, rotted chest); abandoned wagon with a cold campfire

### Meadow
Has: wild onions ✓
- **Ground**: limestone/calcite boulders; molehills
- **Plants**: wildflower carpets denser than plains; wild herbs (thyme, chamomile) as a new crop line; wild clover patches
- **Water**: snow-melt trickles (tiny one-block springs) with flint
- **Life & sound**: bees already; add butterfly particles, alpine birdsong, cowbell-like ambient chime near passive mobs
- **Landmark**: shepherd's hut (small stone shelter with hay and a wool bed); stone cairn trail markers leading up the mountain

### Forest
Has: wild carrots ✓, apple trees ✓, hemp ✓
- **Ground**: oak/birch stumps; fallen oak logs with mushrooms; twigs; leaf litter heaps
- **Plants**: wild berry bushes (a non-sweet-berry variety); wild garlic in shady spots; mushroom rings
- **Water**: mossy stream banks
- **Life & sound**: birdsong; woodpecker tapping; falling-leaf particles from oak leaves (vanilla has some, could add more for autumn feel)
- **Landmark**: woodcutter's camp (chopping stump with an axe in it, stacked logs, sawmill ✓ remnant); forager's cache under a tree root

### Flower Forest
Has: mooblooms ✓, moolips ✓, wild carrots ✓, apple trees ✓
- **Ground**: mossy stumps covered in flowers; fallen logs with flowers growing on them
- **Plants**: flower drifts by colour; wild herbs; honey-dripping beehive trees (vanilla) + wild honeycomb clumps
- **Life & sound**: heavier butterfly/pollen particles than anywhere else; bee hum ambience
- **Landmark**: abandoned apiary (broken hives, beeswax candles); a flower-crowned stone circle

### Birch Forest / Old Growth Birch
Has: wild carrots ✓ (birch forest)
- **Ground**: white birch stumps and fallen birch logs (bark peeling texture); twigs
- **Plants**: wild mushrooms (chanterelle-style), ferns under the tall birches
- **Life & sound**: woodpeckers; light wind through leaves
- **Landmark**: birch-bark lean-to (ties to bark basket ✓)

### Dark Forest
Has: nothing specific
- **Ground**: huge dark oak stumps and fallen trunks; thick moss carpets; mushroom clusters on logs
- **Plants**: shelf fungus on trunks (wall-attached block); glowing mushrooms at night; wild truffles under the soil (dig with shovel)
- **Life & sound**: owl hoots, rustling, firefly-type particles at dusk
- **Landmark**: witch's garden (overgrown herb beds, cauldron, brewing leftovers); collapsed charcoal kiln

### Pale Garden
Has: nothing specific
- **Ground**: pale oak stumps and fallen logs draped in pale moss; bleached twigs
- **Plants**: pale mushrooms; ghostly wild crop variant (pale berries?) that only grows here
- **Life & sound**: near-silence with rare creaks; drifting pale spore particles
- **Landmark**: abandoned watch post (rotted lantern, broken eyeblossom pots)

### Swamp
Has: wild beetroots ✓, wild rice ✓, reeds ✓
- **Ground**: rotting fallen logs half-sunk in water; bone fragments in mud
- **Plants**: cattails (distinct from reeds); flowering lily pads; hanging moss on oaks; bog cranberries
- **Water**: muddy shallows with clams; reed beds ✓
- **Life & sound**: frog chorus at night, bubbles rising from mud, mosquito buzz
- **Landmark**: stilt hut ruin; sunken rowboat; eel trap baskets

### Mangrove Swamp
Has: wild rice ✓
- **Ground**: driftwood tangles; oyster clusters on roots
- **Plants**: mangrove propagule clusters, salt-marsh grass
- **Water**: crabs (ambient critter or particle bubbles); fish shadows
- **Life & sound**: tropical birds, crab clicking, dripping
- **Landmark**: fisherman's dock ruin with nets and barrels

### River
Has: wild beetroots ✓, wild rice ✓, reeds ✓, loose rock/flint ✓
- **Ground**: gravel bars with more flint; driftwood piles on bends
- **Plants**: watercress at the edge; reeds ✓
- **Water**: freshwater clams; jumping-fish particle splash
- **Life & sound**: running-water ambience; kingfisher-type bird calls
- **Landmark**: abandoned fishing spot (rod stand, bucket, campfire); old stepping-stone ford

---

## Cold / Taiga

### Taiga / Old Growth Pine / Old Growth Spruce
Has: wild potatoes ✓, hemp ✓
- **Ground**: spruce stumps; fallen spruce trunks with moss; pinecones to pick up; twigs; mossy boulders (vanilla) ringed with pebbles
- **Plants**: wild blueberries / lingonberries; wild mushrooms (porcini-style); ferns
- **Life & sound**: owl hoots, wind in pines, falling needle particles
- **Landmark**: hunter's lean-to (skins, smoking rack); trapper's cabin ruin

### Snowy Taiga / Snowy Plains / Ice Spikes
Has: nothing specific (reeds/pebbles excluded by temperature)
- **Ground**: frosted pebbles; packed-ice boulders; frozen stumps; antlers/bones half-buried in snow
- **Plants**: winterberries poking out of snow; frost-lichen on rocks
- **Water**: ice-fishing holes in frozen lakes (a hole block with a fish chance)
- **Life & sound**: howling wind, crunching snow, drifting snowflake particles on calm days; snow golem variants ✓ (Snowman / Frozen / Blue Ice entities exist — spawn them?)
- **Landmark**: igloo is vanilla; add an abandoned sled with supplies; ice-fishing camp

### Grove / Snowy Slopes / Frozen Peaks / Jagged Peaks
Has: iceologer ✓ (slopes and peaks)
- **Ground**: frosted pebbles and flint on exposed stone; snow-dusted boulders
- **Plants**: alpine flowers poking through snow (grove)
- **Life & sound**: strong wind, distant avalanche rumble, eagle calls
- **Landmark**: mountaineer's cache (rope, pick, frozen rations); summit cairn; iceologer camp

### Stony Peaks / Windswept Hills / Windswept Gravelly / Windswept Forest
Has: wild potatoes ✓ (windswept hills)
- **Ground**: inland pebbles and flint on stone and gravel (top priority for progression); andesite/stone boulders; scree slopes of gravel with flint
- **Plants**: alpine herbs; heather patches
- **Life & sound**: wind, goat bells, falling-pebble sound near cliffs
- **Landmark**: abandoned quarry (cut stone, broken pick, stonecutter), mountain shrine

---

## Dry

### Desert
Has: sandy shrub ✓
- **Ground**: sandstone pebbles; bleached bone piles and skulls; sandstone boulders; tumbleweeds (rolling entity or drifting block)
- **Plants**: wild agave/aloe; desert flowers after rain; dates if palm trees ever get added
- **Water**: rare oasis pond with reeds and palms — the one place reeds are allowed in deserts
- **Life & sound**: heat-shimmer particles at noon, hot wind, scorpion/beetle critters, vultures circling (particle or entity)
- **Landmark**: buried caravan camp (half-sunk cart, water jars); ruined well; skeleton camp with a Field Guide page

### Badlands / Eroded / Wooded Badlands
Has: wild tomatoes ✓
- **Ground**: red sandstone and terracotta pebbles; bones; dead bush clusters; copper-stained rocks hinting at ore
- **Plants**: wild peppers / chili; prickly pear cactus with fruit
- **Life & sound**: canyon wind echo, hawk calls, dust devils (particle columns)
- **Landmark**: abandoned prospector camp (sluice box, gold pan, mine-cart rails into a hill) — fits the smelting progression ✓; wooded badlands gets a ranger cabin

### Savanna / Savanna Plateau / Windswept Savanna
Has: wild tomatoes ✓, snapnut trees ✓ (not windswept)
- **Ground**: acacia stumps and fallen acacia; termite mounds (coarse-dirt mound block); bone remains; burrows
- **Plants**: wild millet/sorghum grain; baobab-style fruit on acacias (hanging fruit like apples ✓)
- **Life & sound**: cicada drone by day, dry grass rustle, occasional lion-like distant roar (atmosphere only)
- **Landmark**: herder's camp (fence pen, hay, campfire); watering hole

---

## Tropical

### Jungle / Sparse Jungle / Bamboo Jungle
Has: nothing specific, snapnut trees ✓ (sparse jungle)
- **Ground**: fallen jungle trunks with moss and mushrooms; giant leaf litter; mossy boulders
- **Plants**: wild coffee bushes (on brand for Reticula!), wild cocoa clusters, wild pineapple, vanilla vines, bananas as hanging fruit
- **Water**: jungle streams with flowering lily pads
- **Life & sound**: parrots already; add insect drone, frog calls, monkey-like calls, butterfly particles in clearings
- **Landmark**: overgrown coffee plantation ruin (rows of wild coffee, drying racks, broken roaster) — a signature landmark for the mod; explorer camp

### Beach
Has: wild cabbages ✓, loose rock/flint ✓
- **Ground**: shells (clam, conch, scallop); driftwood; seaweed wash-up strips at the tide line
- **Plants**: beach grass; sea kale / sea beet wild crops
- **Water**: tide pools with small fish/crab critters
- **Life & sound**: gulls, crashing waves, sand crabs
- **Landmark**: shipwreck debris on shore (vanilla shipwrecks are mostly underwater); beachcomber hut

### Stony Shore
Has: loose rock/flint ✓ (near water)
- **Ground**: lots of pebbles and flint; barnacle-covered boulders; driftwood
- **Water**: mussel clusters on rocks; rock pools
- **Life & sound**: crashing waves, gulls
- **Landmark**: lighthouse ruin

### Mushroom Fields
Has: nothing specific
- **Ground**: small mushroom rings; spore puffballs that burst into particles when stepped on
- **Plants**: wild truffles, edible small mushrooms for cooking
- **Life & sound**: drifting mycelium spore particles (vanilla has some); soft, muffled ambience
- **Landmark**: mooshroom herder's hut

---

## Ocean

### Ocean / Deep / Lukewarm / Warm / Cold / Frozen
Has: nothing (pebbles deliberately kept off the sea floor)
- **Ground**: sea-floor shells and sand dollars (warm/lukewarm); oyster beds (temperate); kelp-tangled driftwood
- **Plants**: sea grass patches denser in warm water; sea lettuce wild crop
- **Life & sound**: fish-shadow particles, whale-song ambience in deep ocean, ice cracking in frozen ocean
- **Landmark**: buoy markers; sunken rowboats; frozen ocean gets stranded ice-fishing huts on the ice

---

## Underground

### Caves (default) / Dripstone Caves
Has: nothing
- **Ground**: loose rocks and flint on cave floors; deepslate pebbles below y=0; bone piles; dripstone pebbles in dripstone caves
- **Plants**: cave mushrooms; glow lichen already vanilla
- **Life & sound**: water dripping, distant rumbles, bat squeaks; dust particles in sunbeams near cave mouths
- **Landmark**: abandoned miner's camp (lantern, pick, rail end, ore cart) — good spot for a smelting hint ✓

### Lush Caves
Has: nothing
- **Ground**: mossy pebbles; fallen cave-vine tangles
- **Plants**: wild glow berries already vanilla; add cave ferns, luminous mushrooms
- **Life & sound**: axolotl already; add drips, glowing spore particles, firefly-type glow
- **Landmark**: hidden grotto pool

### Deep Dark
Has: nothing
- **Ground**: bone piles; sculk-covered skulls; deepslate pebbles
- **Life & sound**: deliberate near-silence; rare heartbeat-like thrum
- **Landmark**: lost explorer's camp (journal page, burnt-out lantern) — light lore only

---

## Nether

| Biome | Ideas |
|---|---|
| Nether Wastes | netherrack and blackstone pebbles; bone piles; ember particles from magma; abandoned piglin trade camp |
| Crimson Forest | fallen crimson stems (fireproof, skip flammability); crimson fungus shelves; spore particles already vanilla, add hoglin bones |
| Warped Forest | fallen warped stems; warped shelf fungus; enderman-friendly quiet ambience |
| Soul Sand Valley | more bone piles and skulls; soul-flame wisps; ghostly wind |
| Basalt Deltas | basalt pebbles; steam vents (particle column block); obsidian shards to pick up |

## The End

| Biome | Ideas |
|---|---|
| End Highlands / Midlands | end stone pebbles; chorus fruit litter; drifting void particles |
| Small End Islands / Barrens | sparse pebbles only; faint wind |
| The End (main island) | keep as is; it's the boss arena |

---

## Suggested order

1. **Inland pebbles and flint** (windswept/stony biomes, gravel, cave floors). Fixes the progression gap; reuses existing blocks.
2. **Stumps, fallen logs, twigs** across all forest types. Reuses the 11 stump blocks; one new feature type.
3. **Particles from our own blocks** (pollen on wild crops) and **biome sounds**. Cheap, makes every biome move.
4. **Boulders** (plains, meadow, hills, desert, snow): one feature, local stone per biome.
5. **New ground clutter blocks**: pebble variants, shells, bones, mounds.
6. **New wild crops**: wheat, berries, herbs, coffee (jungle), peppers (badlands).
7. **Landmarks**: one abandoned-site template, reskinned per biome; start with the overgrown farm (plains) and coffee plantation (jungle).
8. **Critters** last, promoting only the best particle effects to real entities.
