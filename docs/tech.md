# Tech: shafts, workshop, electricity, machines, pipes, belts, copper armor

Moved here from Mostly Airtight on 2026-12-28. **Nothing has been played in Reticula yet**, and the workshop, electricity and belts were never played in
Mostly Airtight either. Behaviour is in `blocks/custom/{motion,power,pipes,workshop,electric,blast_furnace,machine,belt,power_armor}`, registration in the shared
`Reticula*` classes. The numbers and the design reasons are still in Mostly Airtight's design docs.

## Not craftable yet

Since 2026-12-28 the tech's crafting and casting recipes, the Handbook's among them, and their recipe unlocks are switched off: each file starts with a
`fabric:load_conditions` entry asking for a mod that doesn't exist, `reticula_tech_unlocked`. Delete that entry to switch a recipe back on. The metals
(ores, ingots, alloys, blocks, cut brass, brass lantern) are still craftable.

## What another mod can add to

Mostly Airtight builds on these. Reticula never looks for it.

| Thing | How |
|---|---|
| Ships, planets, vacuum | `power/Surroundings.set(...)`: is a world moving, how thick is the air, who hears a burnt cable, where a player really is |
| Large machines | `MachineKind.large(...)`, `boost`, `onlyIf`, `outlet`; `Slot.of(...)`; `Structure.add(finder)` for shapes that aren't fixed |
| A hotter furnace | `FurnaceTier.add(...)`, then add its blocks to the block entity types |
| Fluid tanks | implement `pipes/PipedTank` on the block entity and `pipes/FluidPart` on the block. Reticula's copper tank already does |
| Things a battery fills | `power/Chargeable` on the item |
| Power armor | `PowerSuit`, `SuitLook.add(...)`, `SuitModel.addPose(...)` |

## Left for step 5, in Mostly Airtight

- Block entity aliases for `electric_blast_furnace` and `energy_hatch`, pointing at Reticula's. The converter can't rename those two, because the tungsten furnace
  has blocks by the same names.
- Recipes for chrome, stainless steel and nichrome in Reticula's furnace.
- The distillation tower, air separator, clean room and centrifuge as `MachineKind`s, and liquid oxygen as the arc furnace's `boost`.
- Its chapters of the Handbook.

## The Handbook

`assets/reticula/guide/engineers_handbook`. Pages about things that stayed behind were left out, including "What to Do Next"'s page about the skiff. **The other
texts are word for word**, so some still mention ships, chrome, stainless steel, tar or liquid oxygen, and two link to pages that aren't here (the distillation
tower and stainless steel). The user decides what they should say.
