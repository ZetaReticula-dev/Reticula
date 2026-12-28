# Snare ball

Throwable item that catches any non-hostile mob and lets it out again. Code: `items/custom/SnareBallItem`,
`entities/custom/ThrownSnareBall`, `entities/custom/client/SnareBallModel` + `SnareBallRenderer`.

- **Storage:** the whole mob sits on the stack in vanilla's `ENTITY_DATA` (spawn egg format). Catching always works; there is no
  escape roll.
- **Phases** (`ThrownSnareBall.Phase`, synched by ordinal and saved, so only append):
  - catch: `FLYING` → `ABSORB` (hops back, opens, beam, closes; 24 ticks) → `FALL` (drops and bounces) → `SHAKE` (three, 16 ticks
    apart) → `CLICK` (squash and stars) → drops as the filled item.
  - release: `FLYING` → `RELEASE` (same timeline as `ABSORB`, mob growing instead) → drops as the empty item.
  - a miss drops the ball straight away.
- **The mob is never at risk mid-animation:** the real one is removed on the first tick of a catch and spawned when a release's beam
  ends. The one that shrinks or grows is a client-side copy built from the stack (`getDisplayMob`, like a spawner's), so no mixin
  into mob rendering is needed. A ball that falls into the void mid-catch drops its item where the mob stood.
- **Colours:** seven items, `<red|orange|yellow|green|blue|indigo|violet>_snare_ball`. They differ only
  in looks. The old `snare_ball` id is aliased to `red_snare_ball` (`ReticulaItems`), so balls saved before 2026-12-26 keep their mob.
- **Recipe:** 4 snapnut shells of one colour round an ender pearl make 4 balls of that colour (see "Snapnuts" in `farming-cooking.md`).
- **Model:** two skin layers like a player head and its hat: an 8 px cube, and the same cube 0.25 px larger all round. The dark jaw line is
  the inner layer showing through; the base's outer layer has one extra row that holds the lower teeth. The pearl is drawn again full bright.
- **Movement** runs on both sides. The hop is a start speed plus drag, bouncing is vanilla's `getEntityBounciness`.
- **Sounds** are vanilla ones for now.
- **Art:** `dev_textures/snare_ball_v2/finished.py` (on top of `jaws.py` and `head_skin.py`) makes the item icons and the 64x64 skins;
  `head_render.py` previews the skins. Installed 2026-12-26 as `textures/item/<colour>_snare_ball.png` and
  `textures/entity/snare_ball/<colour>_snare_ball.png` (the renderer finds the skin by item id). Icons also in `dev_textures/final/snare_ball/`.
