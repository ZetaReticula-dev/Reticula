# Enchanting

Code in `blocks/custom/enchanting/` (infuser, recipes) and `items/custom/enchanting/` (tablets, spell book). Three steps: learn,
write, bind. **Learn:** each structure has its own tablet item (`tidal_tablet`, `mariner_tablet`, ... 14 in
`#reticula:enchanting_tablets`), its enchantments hard-coded as `ResourceKey`s in its `ReticulaItems` registration
(`EnchantingTabletItem`, looked up at max level when read; no component). `EnchantingTablets` adds a tablet to each structure's vanilla
chest loot table at a per-chest chance that averages about two per structure (`items/custom/StructureLootOdds`, shared with the
themed eyes; retune its chest counts there) with `LootTableEvents.MODIFY` (elder guardian drops for monuments; mapping table in that
class). Right-click adds `reticula:infusing` recipes (`InfusingRecipe`, one per
enchantment level) up to the tablet's level to the recipe book and the tablet is used up: the recipe book *is* the lock, as with
`RecipeLocks` (so infusing recipes must not be `isSpecial`; their `display()` is empty, so no toast). Copy: tablet + `blank_tablet`
+ 7 lapis → 2 of that tablet (plain shaped recipe per tablet, `tabletCopy` in `ReticulaRecipeProvider`; tablets must stack above 1, or the game drops the two-tablet result). **Write:** the `spell_book` opens `SpellBookMenu` (Fabric
`ExtendedMenuType`, opening data = learned levels as `ItemEnchantments`); pick a learned enchantment, pay `SpellTrial.cost` levels
up front, and the server rolls one of five trials at random (`SpellTrial.Trial`: needle timing, runes Mastermind with
each dot marking the rune in its own slot, echo Simon-says, pairs memory match, sparks reaction); book level = floor(score × max level), so Mending needs a perfect run.
Server-authoritative through vanilla `DataSlot`s (shared slots reused per trial, see `SpellBookMenu`'s javadoc) +
`clickMenuButton` ids, no custom networking; needle and sparks are timed on the server with `SpellTrial.LAG_TICKS` slack, the
sparks' timers in the menu's `broadcastChanges` (called every server tick). `SpellBookScreen` blits everything (panel, list, ring plate, rune
cells and keys, cards, spark sockets, echo window, result seals) from `textures/gui/container/spell_book.png` (512x256, sprite map
in `dev_textures/spell_book/gui_gen.py`); rune keys, cards and sockets are drawn sprites with their own hit boxes, not buttons.
After changing its layout or its lang strings, run `dev_textures/spell_book/mock.py`: it renders every page with the real font and
reports text that leaves the page or overlaps (it mirrors the screen's constants by hand). **Bind:** the
**enchanting infuser** (`EnchantingInfuserBlock extends EnchantingTableBlock`; its `EnchantingInfuserBlockEntity` is vanilla's under our own type,
because renderers are one per type, and `EnchantingInfuserRenderer` is vanilla's with our animated book texture
`textures/entity/enchantment/enchanting_infuser_book.png`, added to the blocks atlas in `assets/minecraft/atlases/blocks.json`;
infusers saved before that type keep vanilla's book until placed again) offers every enchantment on books in chiseled bookshelves at vanilla's bookshelf offsets,
at any level up to the highest shelved (`InfuserOptions.shelfEnchantments`, sent as opening data since chiseled shelves don't sync books).
A row starts at its highest level; the bar under the list drags (or scrolls) to a lower one, never to one the item already has. The
screen previews the level locally while dragging and sends `LEVEL_BUTTON + level` on release; the menu checks it again. Infusing
clears the selection, so a double click can't buy the next level too. The chosen level is priced by its infusing recipe: lapis (one per enchantment level, 1-5), experience (`experience` levels, 1/3/5/6/8
for levels I-V, *or* `experience_bottles` vanilla bottles o' enchanting, 8/14/20/26/32; enchantments with
only one level, like Mending, cost 2 levels or 11 bottles; the bottle slot pays when it holds enough, otherwise levels do, never a mix) and
bookshelves (chiseled shelves count). There is no catalyst item. The price is fixed per enchantment level: other enchantments and
the anvil's repair cost don't change it, and infusing doesn't touch `REPAIR_COST`. It takes
gear only, not books. Recipes are generated in `ReticulaRecipeProvider` with `infusing(enchantment)` from
`InfusingRecipe.default*` formulas; curses have none. The vanilla table is untouched. The Enchanter's Codex (`enchanters_codex`,
guide `guide/enchanters_codex/`) has its own page background (`book.json` `background`) and `recipe` pages can show infusing
recipes. Librarians sell no enchanted books (see `docs/vanilla-overrides.md`); the codex deliberately doesn't mention that. Textures:
`dev_textures/enchanting/` (`infuser_v4.py` infuser top/side, `infuser_book.py` floating book, previewed with `_book3d.py`;
`gen.py` lectern and codex, its infuser part is the old design; `gui_v2.py` infuser screen, a 512x256 sheet with the sprite map in
its docstring, laid out like the game by `gui_mock.py`, which mirrors `EnchantingInfuserScreen`'s constants by hand; `gui_gen.py` is
the old screen; `book_gui/gen.py`); the infuser's bottom is
vanilla `crying_obsidian`. Spell
book (crimson) textures come from `dev_textures/spell_book/gen.py`; tablets and the blank tablet from `dev_textures/tablets/gen.py`
(one broken-slab shape, each cut from its structure's block with its own emblem; the tablet part of `spell_book/gen.py` is the old
design). Item models are hand-written. The codex is written in an archaic voice (thee/thou, -eth); keep new text that way. After changing
its text or entries, run `dev_textures/enchanting/book_gui/codex_mock.py`, which lays the book out like `GuideBookScreen` and
reports anything running off a page.
