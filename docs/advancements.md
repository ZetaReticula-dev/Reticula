# Advancements

Hand-written JSON in `data/reticula/advancement/{story,husbandry}/`, lang keys
`advancements.reticula.<tab>.<name>.{title,description}`. They guide the player through the progression above and
live inside vanilla's tabs, never a tab of our own: no vanilla advancement is removed, ours are spliced into vanilla's chain
by re-parenting (see `docs/vanilla-overrides.md`). Story: knapping (off the root); Getting Wood → sticks → crude hoe → hemp → flint tools → planks → Benchmarking →
Time to Mine! (wooden axe+pick+shovel) → rock → vanilla Stone Age → vanilla Getting an Upgrade → Copper Age → Hot Topic (furnace) →
vanilla Acquire Hardware; side branches for the clay furnace, campfire and the smelters (off Hot Topic), with the first metal knife off the casting table. Husbandry: hide → cutting board → fat/tallow, bark basket, cooked fillet; plus the stove.
When a progression step changes, update its advancement's criterion/description to match.
