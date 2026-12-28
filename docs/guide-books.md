# Guide books

Forging For Dummies (`forge_handbook`) is a data-driven book, Patchouli-style. It reads like a vanilla written
book: one continuous run of spreads turned with vanilla's page arrows (no back button). Spread 1 = intro + clickable contents
(with page numbers); each category (chapter) then starts on a fresh page with "Chapter N", its name + description (no entry list), and its
entries run on after it in `sort` order like a printed book's sections: an entry starts a new page only when its heading + picture + two lines
don't fit; if just the heading and four lines fit, the picture floats to the top of the next page. Paragraphs split across pages keep
2+ lines on each side. Back-to-back crafting recipes on one page share a single grid that flips every 2 s (dots show which), so variant
pairs (brick/mud brick) cost one grid's height. The voice is casual For Dummies; keep new text that way. Contents rows and text links only jump to a page. `GuideBookItem` opens the book whose id is the item's own id, so a new book
= a new `GuideBookItem` + a new `guide/<book>/` folder. `GuideBookLoader` reads client resources (resource packs can override pages,
F3+T reloads; a broken file is logged and skipped). Entry ids are `reticula:<category>/<name>`. Page types (`GuidePage`):
`text`, `recipe` (`recipe`/`recipes` ids: shaped, shapeless, smelting, casting table/basin, cooking pot, steeping, cutting board, read from the server's synced recipes, so
never hand-copy a grid), `image` (any PNG by full path, e.g. `reticula:textures/gui/guide/bloomery.png`; its size is read
from the file and it fits the page width, so a big render/screenshot comes out sharp; optional `width`/`height` override; add a
`.png.mcmeta` with `{"texture": {"blur": true}}` for smooth downscaling of non-pixel-art pictures), `multiblock` (a still 3D
picture from the real block models, `pattern` layers top-down + `mapping` to `/setblock` block states, drawn by
`MultiblockPictureRenderer`; swap a page to `image` to use a PNG instead), `spotlight`, `process` (`rows` of `from`, `at`, `to`: what a machine turns into what), `bench` (tool bench rows, written out: the
bench has no recipe type). A `multiblock` with `"turns": true` turns slowly and can be dragged; cables and pipes in it get their arms from their neighbours. A recipe id starting
`machine/` shows a workshop or electric machine's recipe. Every page takes optional `title`/`text` lang keys; text that overflows flows onto the next page. Long headings wrap to a second line, contents rows cut long names with "...", and a recipe page's rows are separate blocks after the first, so tall recipe pages run on to the next page instead of off the bottom. Text
markup in lang values: `**bold**`, `__highlight__`, `[label](category/entry)` links, one paragraph per line, `- ` bullets,
`!tip ` / `!warning ` / `!remember ` paragraphs as boxed callouts.
Recipe pages need their serializer synced: `ReticulaRecipes` syncs shaped, shapeless, smelting and both casting serializers
(Fabric `RecipeSynchronization`). The multiblock picture adds its own picture-in-picture render state, which needs
`GuiGraphicsExtractor.guiRenderState`: opened by `src/main/resources/reticula.classtweaker` (an access widener, not a mixin).
Recheck that field on a Minecraft bump.

**The Cook Book** (`cook_book`; book + bowl) lists every cooking recipe: one entry per dish, ending with its hunger shanks and buffs written out in `en_us.json` (`guide.reticula.cook.*`). A new or rebalanced food needs its entry added or updated by hand.
