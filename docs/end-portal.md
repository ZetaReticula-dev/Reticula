# End portal

A stronghold portal needs twelve different themed eyes (`items/custom/ender/`: `ThemedEye` enum, `ThemedEyeItem`, `ThemedEyes`).
`ThemedEyes` adds one guaranteed eye per chest to twelve structures with `LootTableEvents.MODIFY` (same pattern as `EnchantingTablets`;
mapping table there) and blocks the plain Eye of Ender from frames with `UseBlockCallback`, so it only finds strongholds. Placing a
themed eye swaps the vanilla frame for `themed_end_portal_frame` (`blocks/custom/ender/ThemedEndPortalFrameBlock`, `eye` + `facing`),
pops out any eye the stronghold spawned with, and refuses an eye already in that ring; the portal opens from the block's own copy of
vanilla's pattern when all twelve differ. No mixins. Textures (`item/<eye>_eye`, `block/end_portal_frame_<eye>_eye`, the latter
used by the datagen `END_PORTAL_FRAME_FILLED` models) come from `dev_textures/themed_eyes/v2/gen.py`: vanilla's round
eye outline with a shell, iris and pupil of its own per structure (`themed_eyes/gen.py` is the old recolour set). Edit and rerun it; don't hand-edit the PNGs.
