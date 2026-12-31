# Smelting

Code lives in `blocks/custom/smelting/`. The front block of any smelter is its **control block** (`SmelterControlBlock`),
whatever its item is called (`brick_furnace`, `fireclay_smelter`, ...). Tier 1 is the bloomery, in two variants
(brick and mud brick, each with its own control block, drain, heater and casing tag); tiers 2-3 add lava fuel tanks.
A bloomery needs its heater (`SmelterHeaterBlock`/`SmelterHeaterBlockEntity`) directly under the control block. The fuel lives
in the heater (one slot, usable standalone); the control block's fuel slot delegates to it. The heater burns like a vanilla
furnace: lit only when there's something to melt, then burns down regardless; the control block is lit while the heater is.
Bloomery control blocks and heaters use vanilla `bricks`/`mud_bricks` on every face but the front. Bloomery drains
(`SmelterDrainBlock`) face like a furnace: small outlet `*_drain_front` toward the placer (the faucet side), large inlet
`*_drain_back` behind it, brick on the other faces; the facing is cosmetic (the structure check ignores it). Cinder copies every fireclay smelter face exactly (cinder bricks, steel for copper; `dev_textures/cinder_*/gen.py` read the fireclay layouts): its controller, drain, tank (own hand-written model, same elements) and sides/top of plain cinder bricks. The fireclay drain is the same `SmelterDrainBlock` but shows `fireclay_drain_front` (copper pipe collar) on all five non-back faces and `fireclay_drain_back` (copper funnel) inward. The fireclay fuel tank has see-through windows recessed 1 px (hand-written `models/block/fireclay_fuel_tank.json`: a cube whose `fireclay_fuel_tank.png` sides have the window cut out, copper reveal walls sampled from that texture's frame, and `fireclay_fuel_tank_glass` (glints only) set 1 px in; transparent pixels make 26.4 pick the cutout layer itself; the block is `noOcclusion`, ends are plain fireclay bricks): `SmelterTankRenderer` draws vanilla `lava_still` inside, its top rising over the window's 3-13 px with the synced lava amount.
A bloomery always has 3 melt slots + its fuel slot and holds at most 1620 mB
(2 blocks, `SmelterTier.maxCapacity`). Fireclay/cinder copy Tinkers' smeltery: one melt slot per interior block (container sized
for the tier's biggest interior, `SmelterTier.maxMeltSlots`, then a lava bucket slot and an empty bucket slot; only the first
`slotCount` = interior volume at the last complete scan take items and melt). Hard rule: no interior is wider than 7x7
(`SmelterTier.MAX_INTERIOR_WIDTH`, checked in the enum constructor). A lava bucket in the bucket slot is poured into the first fuel tank with 1000 mB room.

**Screens** (2026-12-29, `SmelterScreen`, `SmelterHeaterScreen`). Backgrounds and sprites come from `dev_textures/smelter_gui_v2/gen.py` (don't hand-edit): plain vanilla
frame, no brick frames and no flame on the tank tiers (user's calls). All tiers show the molten metal in a tank and, beside it, in a list of buttons (ingot + amount,
from `#c:ingots/<metal>`, or the molten texture if there is none) stacked from the bottom in pour order: the lowest, pressed in, pours next; clicking a row or a layer
moves that metal to the bottom. Melting items get a durability-style bar, stuck ones a badge (no heat / no room / can't melt; sync value 0 idle, 1-12 melting, 13-15 those)
with the reason in the tooltip. Bloomery: 176x168, furnace layout, tank mark = 1 ingot = 3 px, arrow with vanilla's red X while the structure is incomplete. Heater:
176x150. Fireclay/cinder: 230x220, left to right the lava gauge between the lava bucket slot and its empty-bucket slot, melt slots 4 to a row with 6 rows in view, the
tank (a long mark per interior block of height) and the list. Interior size + lit state are synced in the menu data. JEI opens from the bloomery's arrow and the lava gauge.

Placed molten metal (`MoltenMetalFluid`, a `LavaFluid`) spreads only 2 blocks from a source on flat ground in every dimension (`getDropOff` 3, slope distance 2).
Molten metal inside a smelter is never a real fluid: the control block keeps amounts in its `MoltenTank`,
`SmelterRenderer` draws the per-metal layers, and the control block fills the interior up to the same surface with the
invisible, metal-less `smelter_molten_metal` block (16 one-pixel layers; burns and slows like lava). Smelter interiors
accept air or that block. Units: nugget 10 / ingot 90 / block 810 / bucket 1000 mB. Molten metal buckets are
filled only by pouring onto an empty bucket on a casting table; the liquid they place can't be bucketed back up.
A copper can (`CopperCanItem`, Tinkers'-style: three copper ingots in a V make 3) holds 90 mB of any one fluid. It fills and empties at anything taking a bucket through the transfer API (the copper fluid tank, for one), at a smelter drain or fuel tank (lava only), and on a casting table under a faucet. It melts back to one ingot when empty, and can't place its fluid.
The **tool bench** (`ToolBenchBlock`/`ToolBenchMenu`/`ToolBenchScreen`, 2026-12-29) makes the molds and puts the tools together; it replaced the assembly anvil. Its screen is vanilla's
stonecutter (only vanilla textures and sprites, no GUI texture of ours) with two creative tabs on top (`ToolBenchMenu.Page`): Assemble Tools (parts in, tool out) and Make Molds (a clay ball, or a fireclay brick plus a part to copy, in; the mold out; `Molds.shaped`). The mold list shows the part, not the mold.
There are no wooden or stone parts, and no blank molds or templates: clay is the blank. Molds are one item per shape and tier. Clay molds (`pickaxe_head_clay_mold`, ...) also come from pressing a part, ingot, nugget or worn armor into
a clay ball on a casting table (drawn there as a slab with the item-less model `blank_clay_mold`). They only pour copper, gold and glass (and tin, zinc, brass, bronze) and are used up; there is none for the hammer and dolabra heads. Old ids (`*_sand_cast`, `blank_sand_cast`, `assembly_anvil`) are registry aliases.
Fireclay molds (`*_fireclay_mold`, every shape) take a fireclay brick and a part, ingot, nugget, bottle or worn armor piece of that shape at the bench, which is **not** used up. Two pours (durability 2, `MoldItem.FIRECLAY_USES`), and they also take iron, steel, nickel and cupronickel.
Netherite scrap molds (`*_netherite_scrap_mold`, every shape, unlimited, any metal, the only ones for netherite and molten debris) are poured: 1 netherite scrap (90 mB debris) over the part on the table, which is used up unless it's netherite.
Which metals a mold takes is only its presence in the pour recipes; lasting is `#reticula:survives_pouring` plus durability. Molds were called casts until 2026-12-29: every old `*_cast` id is a registry alias (`ReticulaItems.addMoldAlias`), so old worlds convert as they load. Iron casts become fireclay molds, except `gear_iron_mold` and `steel_frame_iron_mold` for the locked tech parts.
`#reticula:poured_over` iron tools/armor/hammer/dolabra also sit on the table: pouring steel over one (`keep_components` casting recipes) gives the steel piece with its components. Gold molds were removed pending a redesign.
Armor parts are one item per metal, like metal tool heads: `<metal>_helm`, `_chest_plating`, `_greaves`, `_sabatons` for copper, iron,
golden and steel only (no netherite/diamond parts; netherite armor stays vanilla smithing), poured into the armor molds (ids `helmet_plate_*_mold` etc.,
shown as Helm/Chest Plating/Greaves/Sabatons molds) and put on the matching cloth piece at the tool bench. Textures: `dev_textures/armor_parts/gen.py`
(the user's squished iron armor grids, recoloured per metal, plus the armor molds' holes); `blockbench/cast_textures.py` no longer makes the armor molds.
Every pour is a data-driven recipe (`reticula:casting_table` / `casting_basin`, generated in
`ReticulaRecipeProvider`); a recipe's `cast` list is what limits the tiers, and a table recipe with no `cast` needs a bare table (glass panes).
A table only takes molds, buckets, parts, ingots, nuggets, glass bottles and `#reticula:poured_over`: **a new pour over some other item needs that item in the tag.** What happens to the item on the table is
`Molds.afterPour`: anything outside `#reticula:survives_pouring` is used up, anything in it stays and loses one
durability if it has any. Cooling time is in each casting recipe too (`cooling_time`, from `CastingTableRecipe.defaultCoolingTime`: 3 s for a copper ingot, × pouring temp / copper's × √(mB / 90); buckets 1 tick); while it cools, `CastingRenderer` fades the result in over the metal, Tinkers'-style but untinted (full bright while hot, the metal fading over the last quarter; the molten textures already glow red-hot, so it reads as glow → the metal's own colour). A finished result in a mold that survives the pour sits in the hole, level with the mold's top. Melting is data too (`reticula:melting`, also generated there; each recipe's `time` is its melt time in ticks at the metal's pouring
temperature; a tier's max temperature (bloomery and fireclay = iron's, cinder = platinum's 1850 °C) gates what it melts and
divides the time by max temp / metal temp, written by `MeltingRecipe.defaultTime` from the metal's pouring temperature and optional in JSON); it is synced to
clients with Fabric's `RecipeSynchronization` because the smelter's slots check what's meltable on both sides.

**Ore yield** (`SmelterTier.nuggetsPerOreIngot`, `MeltingRecipes.yield`): per ingot's worth of raw ore a bloomery gives 12 nuggets (120 mB, 3 raw → 4 ingots),
fireclay 15 (150 mB, 3 raw → 5) and cinder 18 (180 mB, 3 raw → 6). Always whole nuggets, rounded down (nether gold ore, worth 4: 5 / 6 / 8), so nothing
is left in the tank that can't be poured; don't go back to percentages. Ancient debris is not an ore recipe: 1 debris is 90 mB, one netherite scrap, in any smelter.

**Casting channels** (`CastingChannelBlock`, 2026-12-27) spread one faucet's pour over several casting blocks. Bottom to top: tables/basins, channels, faucet, so
the drain sits two blocks above the tables. Channels join sideways by themselves and open a spout (`down`) over a casting block or another channel. They hold no
metal: every tick the faucet walks the run (`ChannelPour`, up to 64 channels) and splits its usual 9 mB/t between the castings that can take it. Castings
already filling go first, and a new one only starts if the tank can still finish it, so running short leaves one part-filled mold at most. A run still carrying
another metal refuses the pour. The block entity only remembers which metal to draw (`CastingChannelRenderer`), for 5 ticks after the last drop. Models are
hand-written (`casting_channel_*`): the faucet's profile and the faucet's own texture, region for region, so they must stay without `uvlock`.

**Metals and alloys from other mods** (2026-12-27). `MoltenMetal` and `Alloy` used to be enums; now they're lists with a `register` method, to be called while mods start up. Tin, zinc, nickel,
chrome, tungsten and their alloys moved to Mostly Airtight (`metal/Metals` there), and still melt, mix and pour in our smelters. Our only alloy left is netherite (tier 3), plus the steel in `SmelterControlBlockEntity`.
Alloys mix in the order they were registered, one tick's worth each, in whole nuggets so nothing unpourable is left. A metal brings its own texture; until it has one it can borrow ours.
Recipes name our metals without a namespace (`"metal": "iron"`) and other mods' with it (`"mostly_airtight:tin"`). Tanks, casting blocks, channels and faucets save metals by that name.
Worlds from before saved the enum's number: `MoltenMetal.OLD_ORDER` translates them, so never change that list. `SmelterControlBlockEntity.MOST_METALS` (64) is how many the smelter's screen has room for.
`minecraft:bell` is 5 gold ingots + a stick (bronze until the move; vanilla has no recipe).

**Molten glass** (`MoltenMetal.GLASS`, 1100 °C, any smelter) counts 90 mB a pane or bottle and 360 a block, so nothing is gained by melting glass back down. Sand, red
sand, glass, panes and bottles melt; stained glass doesn't. Pours: basin → glass, bare table → pane, `bottle_*_mold` → bottle, dye + 720 mB → 8 stained panes, iron bars
+ 360 mB → `reinforced_glass` (blast resistance 30: holds against creepers, charged creepers, TNT and end crystals, not the wither; a pickaxe block that drops
itself; also a smelter window). `ForgePartShape.BOTTLE` is a mold-only shape like ingot and nugget. Placeholders: vanilla lava (`MoltenGeometry.textureId`,
`ReticulaClient`), lava bucket, iron block, and glass + iron bars for reinforced glass. Drafts: `dev_textures/glass_casting/`. Clay mold textures: `dev_textures/clay_casts/gen.py`.

**Gold-dipped food** (user's prices, 2026-12-27, far under crafting on purpose): carrot or melon slice + 20 mB gold, apple + 180 mB.

Putting parts together at the tool bench (Tinkers' tinker station):
pick a tool from the list (`items/custom/forging/AssemblyTool`, which also holds each tool's slot layout and results), and its part
slots (head + stick, blade + guard + stick, or one plate) stack up on the left, head first; the result is always the vanilla item
of the parts' `ForgeMaterial` (`ForgeMaterial.ofPart`: the component, or the `<metal>_` item id for metal heads; no wooden/stone armor).
Recipes are hardcoded there. The handle slot takes a vanilla stick (the free default, from leaves) or a `tool_handle`: one item for every wood, its wood a bare id in the `handle_wood` component (`items/custom/forging/HandleWood`), sawn 1 plank → 2 at the sawmill and copied onto the finished tool (tooltip line via Fabric's `ItemComponentTooltipProviderRegistry`). Its looks are data only: `items/tool_handle.json` selects on the component, textures `textures/item/tool_handle/<wood>.png`, names `handle_wood.<ns>.<wood>`. Tools show it too: `assets/minecraft/items/<metal>_<tool>.json` (copper → netherite × pickaxe, axe, shovel, hoe, sword, spear; spears keep vanilla's inventory/in-hand switch inside each case) select on the component, falling back to vanilla's model; textures `textures/item/handled_tools/<metal>_<tool>/<wood>.png` (made by `dev_textures/handled_tools/gen.py`: vanilla tool, handle recoloured tone for tone, netherite keeps its grip wrap; don't hand-edit). Vanilla's own tool/armor crafting recipes are untouched for now.
The anvil's block model and textures (`assembly_anvil*`) are kept, unused, for the planned vanilla anvil rework.

**Steel** is the tier between iron and diamond: `MoltenMetal.STEEL` (pours at 1600 °C, so fireclay and up melt it) and `ForgeMaterial.STEEL`, whose
`ToolMaterial` lives in the enum (diamond's mining tier minus `#reticula:incorrect_for_steel_tool`, i.e. Mostly Airtight's tungsten ore; 750 durability, 7.0 speed, +2.5 damage; repairs with `#reticula:steel_tool_materials`).
Vanilla has no steel items, so `AssemblyTool.result` returns our `steel_*` tools/armor (armor material `ReticulaArmorMaterials.STEEL`, equipment asset
`reticula:steel`). It's made in tier 2+ smelters only: a `#reticula:steel_carburizers` item (coal only) in a melt slot dissolves
into the tank, turning 90 mB of molten iron into steel (`SmelterControlBlockEntity.carburize`; stalls grey with no iron). Steel pours through copper and
fireclay and netherite scrap molds like iron (no nugget). Steel hammer/dolabra exist with no recipe, like their siblings. Textures: `dev_textures/final/steel/`; the parts are cut
from those tools by `dev_textures/steel_parts/gen.py` (into `final/steel_parts/`). Steel tools show their handle wood like the vanilla metals
(`dev_textures/handled_tools/gen.py` covers steel; the select models are generated by `handledTool`/`handledSpear` in `ReticulaItemModelProvider`).
Diamond tools and armor come only from steel: vanilla's diamond recipe ids (`minecraft:diamond_<piece>`, generated) are the vanilla shape with the steel
piece where the sticks were (armor: in the gap), as `reticula:crafting_shaped_upgrade` (`items/custom/forging/UpgradeShapedRecipe`), which
copies the steel piece's components (handle wood, enchantments, damage, trim) onto the result.

**Knives** (`<metal>_knife`, copper to netherite) go through the whole casting path: `knife_blade` is a normal tool part (1 ingot, all three molds,
`<metal>_knife_blade` for copper, iron, golden, netherite and steel) and blade + handle make the knife at the tool bench. Steel poured over an iron knife
makes a steel one, and the diamond knife is a steel knife under one diamond (`crafting_shaped_upgrade`, so the handle wood and enchantments carry over).
They are weak, fast swords like the flint knife (+1.5 damage, -2.0 speed on their tier's `ToolMaterial`) and are in `#reticula:knives`, so they cut on cutting
boards and get hides. Textures: `dev_textures/metal_knives/`, `knife_parts/` (blades and molds) and `handled_tools/`.
