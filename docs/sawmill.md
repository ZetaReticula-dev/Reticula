# Sawmill

The stonecutter for wood (`blocks/custom/sawmill/`: `SawmillBlock`/`SawmillMenu`/`SawmillRecipe`, `client/SawmillScreen`,
all copies of vanilla's stonecutter classes). The model is our own frame saw in mangrove colours: a 7 px base with an iron skirt,
two posts with iron collars, a crossbeam, and a blade that strokes up and down in a slot running front to back
(`sawmill_top/front/side/saw`; `SawmillBlock.SHAPES` follows the model, so change them together). Recipes are `reticula:sawmill` (stonecutter JSON shape), generated in `ReticulaRecipeProvider`
with `sawing(...)` under `recipe/sawmill/`, with Woodworks' counts (log → 4 planks, 8 slabs, 4 stairs, ...; plank → 2 slabs, 1 stair, ...),
plus our vertical slabs, plank walls and log stairs/slabs/walls. No sticks, signs or ladders (sticks come from leaves).
A custom recipe type gets no vanilla option list, so `SawmillRecipe.optionsFor` builds it from Fabric-synced recipes on both
sides, sorted by result item registry id so button indices match. Crafted with planks + iron ingot + a wooden slab.
