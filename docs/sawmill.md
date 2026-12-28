# Sawmill

The stonecutter for wood (`blocks/custom/sawmill/`: `SawmillBlock`/`SawmillMenu`/`SawmillRecipe`, `client/SawmillScreen`,
all copies of vanilla's stonecutter classes; model layout after Woodworks' sawmill, whose assets are All Rights Reserved,
so textures are our own). Recipes are `reticula:sawmill` (stonecutter JSON shape), generated in `ReticulaRecipeProvider`
with `sawing(...)` under `recipe/sawmill/`, with Woodworks' counts (log → 4 planks, 8 slabs, 4 stairs, ...; plank → 2 slabs, 1 stair, ...),
plus our vertical slabs, plank walls and log stairs/slabs/walls. No sticks, signs or ladders (sticks come from leaves).
A custom recipe type gets no vanilla option list, so `SawmillRecipe.optionsFor` builds it from Fabric-synced recipes on both
sides, sorted by result item registry id so button indices match. Crafted with planks + iron ingot + a wooden slab.
