# XP tank

`xp_tank` stores experience; `xp_bottle` carries it. Code in `blocks/custom/xp_tank/`, item in `ReticulaItems`.

- **Points, not levels:** everything is stored as experience points (`ExperienceMath`) and only shown as levels, counted from nothing
  (30 levels = 1395 XP). Storing plain level counts would create experience: a player's 1st level costs 7 points, their 30th 107.
  So a 5-level bottle takes a level 0 player to level 5, but is only half a level to someone at 30.
- **Put in:** right-click with an empty main hand for one level (plus any part-filled bar), sneak for everything.
- **Take out:** a glass bottle gets one level's worth (7 XP); using an XP bottle on the tank tops it up to its next level, so holding the
  button fills one bottle level by level. Sneaking puts everything into the bottle. There is no capacity limit (short of the int limit).
- **XP bottle:** drunk, not thrown, and gives exactly what it holds. Bottles holding the same amount stack to 16. Not vanilla's bottle o' enchanting; the
  enchanting infuser's bottle slot doesn't take it.
- **Sneaking** goes through `XpTankEvents` (`UseBlockCallback`): vanilla skips block use when a sneaking player holds anything.
- **Moving it:** drops with any tool or none and keeps its XP in `reticula:stored_experience` (`StoredExperience`, shared with the
  bottle: tooltip, and `ConsumableListener` for drinking). The loot table has no explosion condition, and creative breaking still drops a filled tank, like a shulker box.
- **Looks:** `fill` 0-4 (any XP, then 10, 20, 30 levels) picks `block/xp_tank_<fill>` and the light level (3 per step). The item shows full or empty by
  `has_component`. The amount isn't synced; the client only sees `fill`. Comparators: one per 2 levels, at least 1 if not empty.
- **Model:** like vanilla's beacon: obsidian lid and base, glass walls, and a block of experience inside that is 2, 5, 8 or 10 pixels tall. `getShadeBrightness` and
  `propagatesSkylightDown` are glass's, so the inside isn't shaded dark.
- **Textures:** `dev_textures/xp_tank/` (`gen.py` draws the textures and writes the five models, `preview.py` renders them). Copy both into the mod after a change.
