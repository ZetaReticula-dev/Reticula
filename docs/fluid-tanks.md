# Fluid tanks

`copper_fluid_tank`: a multiblock fluid tank that behaves like Create's. Code in `blocks/custom/fluid_tank/`, item in `items/custom/FluidTankItem`.
Rules were read from Create's MIT code and rewritten; its textures and models are All Rights Reserved, so ours are our own.

- **Joining:** neighbouring tanks form one square tank, 1-3 wide and up to 32 tall, 8 buckets per block. The controller is the lowest north-west block
  and holds the size, the window setting and all the fluid; the others only store their offset to it. A block takes the width that holds the
  most blocks, swallows narrower tanks but never wider ones, and never joins two different fluids. Placing (`setPlacedBy`) and breaking (`leave()`) work out the whole new shape in one go and only then
  write blockstates, so the tank never shows up in pieces. The client runs the same code for its own player (`setPlacedBy`, `playerWillDestroy`), as vanilla
  predicts single blocks. The scheduled tick in `onPlace` only matters for commands and structures.
- **Breaking** a block splits the tank: the rest keep up to 8 buckets each, filled from the bottom, then rejoin. The broken block's item takes only what they have no room for, so no fluid is lost.
  A lone tank keeps all of its fluid; mining a joined one gives empty, stackable tanks until it runs out of room, then filled ones. The fluid sits in the
  `reticula:fluid_tank_contents` component (fluid + droplets, `FluidTankContents`), shown in the tooltip and copied by the loot table. Tanks with the
  same contents stack. Breaking in creative or without the right pickaxe drops nothing, so that block's share is gone.
- **Placing** a filled tank puts its fluid back, and it joins the tank it touches if the fluids match (layers too).
- **Placing** a tank on top of or under a 2-3 wide one lays the whole layer if the stack has enough (sneak for one).
- **Use:** any item with a Fabric fluid storage (buckets, water bottles) fills or drains it. Wooden buckets do too, water only (registered in `ReticulaItems.bootstrap()`). In Create 6 that's creative only; here it works in survival because
  there are no pipes. An empty hand shows the contents. The Builder's Wrench toggles the windows. Comparators read the fill level from any block.
- **Other mods** reach it through Fabric's `FluidStorage.SIDED` from any block of the tank (registered in `ReticulaBlockEntities.bootstrap()`).
  Amounts are droplets (81000 a bucket); messages show mB.
- **Updates:** every block a change touches is remembered as it was (`Snapshot`); only those that end up different are saved, sent and told to comparators.
- **Refused changes** (spawn protection, claims): vanilla puts the blockstates back on the client; `FluidTankPrediction` notices and puts the sizes and fluid back
  too. Server data for a block always wins. If nothing comes back within 5 seconds the change is undone as well.
- **After loading** (`checkAfterLoad`, from Fabric's `BLOCK_ENTITY_LOAD`): turned or mirrored tanks are read back from their blockstates, since structures turn those but
  not the stored links, and tanks from before `wide` existed get their right lids.
- **Shading:** `getShadeBrightness` 1 and `propagatesSkylightDown` true, like glass; without them the full-cube blocks shade each other's insides nearly black.
- **Light:** a glowing fluid lights the layers it reaches at level 12 (`lit`), only with the windows open.
- **Looks:** blockstate only, no mixin or connected-texture code. `north/east/south/west/up/down` = joined on that side, `window` = shows glass (3-wide tanks only in
  the middle of each side), `wide` = in a 3-wide tank, so its corners pick the 3x3 lid instead of the 2x2 one. `generator/FluidTankModels` writes every wall and lid
  model and the multipart blockstate. Walls: two 4x4 tile sheets (alone / first / middle / last), `_side` and `_side_window` (with the window frame). Lids: vanilla
  `chiseled_copper` on 1-wide tanks, `_top_2x2` (32 px) and `_top_3x3` (48 px) spread over the wider ones, same on the bottom. `FluidTankRenderer` draws the fluid once per tank and eases its level.
- **Textures:** `dev_textures/copper_fluid_tank/` (`gen.py`; `preview.py` renders tanks from the generated models).
- **Not built:** Create's boiler / steam engine, the creative tank, pipes and pumps, and faucet or smelter hookup.
