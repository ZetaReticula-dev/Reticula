# Reticula: the plan

Draft 1, 2026-12-28. **Steps 0 to 2 of moving day are done (2026-12-28); steps 3 and 4 too: the tech has moved and compiles, but none of it has been played** (see [tech.md](tech.md)). **Next is step 5, Mostly Airtight.** Espresso Flavored becomes **Reticula**, in a new folder, and takes the first
half of Mostly Airtight's tech with it. This file says what comes over, what's new, and how moving day goes.

*(mine)* marks suggestions the user hasn't decided on. They count until the user says otherwise.

## The idea

Vanilla plus: more to do, more to explore, a Minecraft that feels more complete. The tech is one path through it. It looks like the 1960s: steam, vacuum
tubes, dials, big switches and woven computer memory. **Old tech that does more than it should.**

Three questions for anything technical that wants in *(mine)*:

1. Can you understand it by watching it?
2. Does it send you out into the world, or keep you in the factory?
3. Can you ignore it and still have a full game? Nothing outside the tech ever needs a circuit.

## Decided by the user (2026-12-28)

| Question | Answer |
|---|---|
| Name | Reticula |
| Where the tech stops | Just past steam power |
| Voltages | Low and medium |
| Last furnace | The steel electric blast furnace. Not up to tungsten |
| Circuits | Very basic ones, in the style of the Apollo computers |
| Multiblocks | Some |
| Ores | Tin, zinc and nickel come over. Chromite and tungsten don't |
| How | One big moving day, into a new folder |
| The server | Reticula replaces Espresso Flavored on the user's server, and **its current world must be saved** |

## The two tiers

| | Low voltage, 100 V | Medium voltage, 1,000 V |
|---|---|---|
| Its job | Powers your workshop | Powers your whole base, over a distance |
| Power from | Hand crank, water wheel, windmill, then a boiler and piston engine | Large boilers and a steam turbine |
| Circuits | Vacuum tubes | Woven memory |
| Machines | Winder, assembler, belts | Arc furnace, computer |
| Reward | Copper power armor | The guidance computer *(mine, not confirmed)* |
| Ends with | Steel electric blast furnace | The finished computer |

- **Before both** comes the workshop: crusher, washer, press, lathe and wire mill, turned by shafts without any electricity.
- **The drop hammer and coil winder run on shafts,** not cables, so they fit anywhere after the workshop.
- **The arc furnace is what medium voltage is for first.** It takes 90 kW, and copper cable carries 60 kW at low voltage but 600 at medium.
- **No machine comes in a "medium voltage version"** *(mine)*. A new voltage brings new machines.
- A machine on the wrong voltage refuses and says so. That's already the rule in Mostly Airtight's `power-design.md`.

## What comes over

Everything here exists in Mostly Airtight today.

| Group | What |
|---|---|
| **Ores** | Tin, zinc, nickel: ore in stone and deepslate, raw, crushed, clean, ingot, block, molten, bucket |
| **Alloys** | Bronze, brass, cupronickel, with brass lantern and cut brass |
| **Crushed and clean ore** | Iron, copper and gold too |
| **Shafts** | Shaft, small and large gear, gearbox, clutch, flywheel, hand crank, water wheel, windmill, sail, dynamo, motor |
| **Workshop** | Crusher, washer, press, lathe, wire mill |
| **Parts** | Steel frame, bronze gear and their molds, plates, rods, screw, steel nugget, copper wire, coil, magnet, glass tube, tube circuit, silicon |
| **Electricity** | Power cable, heavy cable, battery, breaker, switch, meter, winder, assembler |
| **Belts** | Belt, extractor, splitter |
| **Steel furnace** | Casing, controller, three hatches, cupronickel coil |
| **Multiblocks** | Drop hammer, coil winder, arc furnace, and the casings, hatches and controls they're made of |
| **Pipes** | Pipe, valve, pump. Steam needs them |
| **Armor** | Copper power armor |
| **Book** | The Engineer's Handbook |

With each go its code, recipes, textures, sounds, tests, JEI pages and drafts in `dev_textures/`.

## What stays in Mostly Airtight

| Group | What |
|---|---|
| Metals | Chromite and chrome, stainless steel, nichrome, tungsten, with everything made of them |
| Furnaces | The tungsten furnace, the planned stainless one, and the spare coils |
| Multiblocks | Distillation tower, air separator, clean room, centrifuge |
| Electronics | Circuit board, chip, electronics bench |
| Fuel | Still, tank, generator, kerosene, ethanol, heavy oil, tar, liquid oxygen |
| Fighting | Steel and tungsten armor, every gun, sight and round |
| Flying | Ships and all their parts and dials, space, planets, the Flight Manual |

Mostly Airtight then requires Reticula and starts at stainless steel and high voltage. Its first small flyer can still come early, because that only needs Reticula's parts.

## What's new

None of this exists yet. Each gets its own build sheet, after a round of questions.

| New | What it is |
|---|---|
| Boiler, piston engine, turbine | Designed in `power-design.md`, step P3 |
| Transformer, medium voltage | Same step |
| Electrical steel *(mine)* | Steel with a little silicon, from the steel furnace. Transformers need it, so the furnace leads somewhere. Real ones are made of it |
| Power poles and hanging wires *(mine)* | How medium voltage crosses the hills |
| Woven memory, a loom for it, the guidance computer *(mine)* | One rope runs your machines, one guards your base, one charts places you haven't been. Mostly Airtight can use ropes to fly ships |

## Problems found in the code

Checked on 2026-12-28. These are what moving day has to solve.

| Problem | Way out *(mine)* |
|---|---|
| **Two things are called `copper_wire`.** Espresso Flavored's is a redstone wire block, Mostly Airtight's a crafting part | The part becomes `fine_copper_wire`, "Fine Copper Wire" |
| **Two steel ingots** | Reticula's stays. Mostly Airtight's old one becomes an alias |
| **The arc furnace needs tar.** Its graphite rods are made with a tar bucket, from the distillation tower that stays behind | New recipe: 4 coal and 1 clay ball. The bonus for liquid oxygen stays, but only Mostly Airtight can supply it |
| **`ShipParts` registers nearly everything,** from shafts to seats | Split it. Reticula's half goes into the shared registry classes |
| **Power, shafts and machines ask about ships** (`PowerNets`, `ShaftNets`, `WaterWheelBlock`, `WindmillBlock`, `MachineBlockEntity`, `WorkshopBlockEntity`, `PowerArmor`) | They ask a small hook in Reticula: is this place moving, is there air. Mostly Airtight fills it in |
| **`MachineKind` is an enum,** so another mod can't add to it | Make it a registry. Mostly Airtight adds its four multiblocks |
| **`PowerSuit` and the armor model know about steel, tungsten and guns** | Suits and arm poses can be added from outside |
| **The steel furnace makes chrome, stainless steel and nichrome** | Those recipes stay in Mostly Airtight as data files and add themselves to Reticula's furnace |
| **Two guide book systems** | Keep Mostly Airtight's 3D pages and add them to ours, then both mods use one |
| **The copper suit needs two mixins,** `AvatarRendererArmorMixin` and `LivingEntityRendererArmorMixin`. They hide the player's body and swap the arms in first person; no event does either | The user said yes, 2026-12-28 |
| **Our rule against packages for one feature.** Mostly Airtight is built that way | Behaviour goes to `blocks/custom/<group>` and so on, registration into the shared classes. More work on the day, but one mod with one style |

## The new folder

- **Folder:** `Desktop/Reticula`. **Mod ID:** `reticula`. **Package:** `usa.reticula`. Version 3.0.0-beta *(mine)*.
- **Classes:** `EspressoBlocks` becomes `ReticulaBlocks`, and so on. `EspressoFlavored` becomes `Reticula`.
- **Size of the rename:** 8,897 of 12,244 files in `src` contain the mod ID, and 278 Java files have an `Espresso` name in them. A script does it, not hands.
- **Comes along:** `src`, `docs`, `dev_textures`, `dev_sounds`, `blockbench`, `datapacks`, Gradle files.
- **Stays behind:** `build`, `.gradle` and `run` (about 3 GB, with the test worlds).
- **Both old folders stay as they are** until Reticula has been played. We copy, we don't move.

### The server world

**The world on the user's server must survive the move** (user, 2026-12-28). A world stores everything by its full name, so the new ID needs a converted world. The
user chose a converter over keeping the old ID hidden.

**Built 2026-12-28:** [`world_converter/`](../world_converter/README.md). It copies a world, renames everything in the copy, reads it back and writes a report. Tried on
copies of all 18 test worlds and the dev server's world: no errors, no old names left. A separate program compared two of them with the originals: the same apart
from the names. **Not tried in the game yet, nor on the real server world.**

- Terrain shape doesn't depend on the mod's name, so new land should line up with old land.
- **Moving something over from Mostly Airtight?** Add its line to `world_converter/renames.txt` in the same step (`mostly_airtight:tin_ingot -> reticula:tin_ingot`).
- Mostly Airtight's aliases from Espresso Flavored must point at `reticula:` after step 5.

## Moving day

Each step ends with something that works. Don't start one before the last one is green. **The game must be closed.**

| Step | Do | Done when |
|---|---|---|
| **0. Safety** | Zip Mostly Airtight without `build` and `run`: it has no Git at all. Compile both mods as they are | The zip opens, and both compile |
| **1. New folder** | Copy Espresso Flavored to `Desktop/Reticula`. Start a new Git history there, if the user wants one | It compiles, still under the old name |
| **2. Rename** | One script for IDs, packages, classes, file names, language file and texture scripts. Then datagen again | It compiles, a search for the old name only finds aliases and history, and datagen changes nothing the script didn't |
| **3. Room for the tech** | The hook for ships, `MachineKind` as a registry, suits and guide pages that can be added to | It compiles |
| **4. Move the tech** | In this order: metals, shafts, workshop, electricity, steel furnace, multiblocks and pipes, belts, copper armor, Handbook | It compiles after each group |
| **5. Mostly Airtight** | Take out what moved, require Reticula, fix recipes, tags and the build file | It compiles against Reticula's jar |
| **6. Tests** | Move the tests for motion, power, workshop, electricity, belts, metals, machines and copper armor. Run both mods' tests, with the user's OK | As many pass as before the move |
| **7. Papers** | Project notes in both, `factory-tree.md`, `power-design.md`, the split of the design docs | Nothing points at the old folder |
| **Server test** | Back up the server world. Convert it with `world_converter/`, open the converted **copy** in Reticula and check bases, chests, player inventories, mobs, the End biomes, sky lagoons and recipe unlocks | Nothing is missing. Only then does the real server switch, with the backup kept |
| **8. Play** | The user plays from flint to the copper suit | The user is happy, and only then do the old folders go |

- **No new features on moving day,** except what the table of problems asks for. Otherwise nobody can tell a broken move from a broken feature.
- **Known before we start:** `CruiseTest.crashBreaksShips` fails now and then already. It isn't the move's fault.
- **Handbook:** its pages only change when the user says so. The ones about the distillation tower, air separator, clean room, centrifuge, stainless steel, guns and
  the bigger suits would describe things Reticula doesn't have.

## After the move

1. **Play what's there.** Workshop, electricity and belts haven't been played by anyone. Fix those first.
2. Steam, with the boiler and piston engine.
3. Electrical steel, transformer, medium voltage, power poles, turbine.
4. Woven memory and the computer.

## Open

| # | Question | For now |
|---|---|---|
| R-a | How do we save the server world? | **A converter** (user, 2026-12-28), see "The server world" |
| R-g | Does the server run Mostly Airtight too? | Assume yes, so what moves over gets a line in `renames.txt` |
| R-b | Are the two mixins for the copper suit OK? | **Yes** (user, 2026-12-28) |
| R-c | Is the guidance computer the ending? | Yes, but it's built last |
| R-d | A new Git history in the new folder? | **Yes** (user, 2026-12-28) |
| R-e | What happens to the Handbook's pages for things that stay behind? | They stay in Mostly Airtight, as chapters it adds |
| R-f | Do the centrifuge and generator come too? | No |
