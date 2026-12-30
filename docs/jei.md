# JEI

Every custom recipe shows in JEI (Just Enough Items), which stays optional. Code is in `compat/jei/`, loaded only through the `jei_mod_plugin` entrypoint in
`fabric.mod.json`. **Nothing outside that package may refer to it**, or the mod crashes for players without JEI. `build.gradle` compiles against JEI's API only and
puts the full mod in the dev client (`localRuntime`); the version is `jei_version` in `gradle.properties`. JEI builds are per Minecraft version, so bump it with the game.

- `ReticulaJeiPlugin`: registers pages, recipes, stations, + buttons (transfer handlers) and click areas on our screens.
- `JeiTypes`: one JEI recipe type per page. `JeiLayout`: shared text, molten metal slots, smelter list.
- `<Station>Category`: one page layout each.

## Pages

- **From the data pack:** cooking pot, tea pot, cutting board, sawmill, melting, casting table, casting basin, enchanting infuser. These read the recipes
  the server syncs, so **a new recipe serializer must be synced in `ReticulaRecipes`** or its page is empty.
- **From hardcoded rules:** tool bench (`AssemblyTool.assemble` on real parts), clay and fireclay molds and mold pressing (`ForgePartShape`, `Molds.pressShape`), fletching table
  (constants in `FletchingTableMenu`), smelter alloying (the `Alloy` list, plus steel from `SmelterControlBlockEntity`). A new tool, metal, alloy or mold shape appears by itself; a new fletching
  recipe has to be added to its category's `entries()`.
- **Clay furnace:** its own recipes plus the vanilla smelting recipes it accepts. It is not a station on JEI's smelting page, which would claim it smelts iron.
- **JEI's own pages:** diamond upgrades (`crafting_shaped_upgrade`) show as crafting without any code. Our wood-variant crafting and smithing tables, the crafting bench, stove,
  skillet and kindling are added as stations.

## Choices

- Melting shows the lowest smelter that can melt the metal; the metal's tooltip lists yield and time for every capable one.
- The infuser's enchanted gear is drawn but not a JEI output. Otherwise looking up a plain sword would list every enchantment.
- JEI counts fluids in Fabric droplets (81 per mB); `JeiLayout.metal` converts.
- Slots are filled by position, so the pots add their empty ingredient slots too.
- No + button for smelters (their slots scroll) or the infuser. The tool bench's asks for the tool to be picked first.

Not covered: things done in the world rather than in a station (knapping, carving the clay furnace, tablets, spell book trials).
