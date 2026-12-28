# World converter

Turns an Espresso Flavored world into a Reticula world. It makes a **new copy** and never writes to the old one. It needs only Java 25, which any computer that
runs this Minecraft version has.

## Converting the server

1. **Stop the server.** The converter refuses a world that's open.
2. Back up the whole server folder, and keep that backup.
3. Run this in this folder, with your own paths (the new folder must not exist yet):

   ```
   java WorldConverter.java "C:/server/world" "C:/server/world-reticula" --mod "C:/server/mods/reticula-3.0.0-beta.jar"
   ```

4. Read `world-reticula-report.txt`, next to the new world. **ERRORS must say none.** If it fails, the copy keeps the name `.unfinished`. Don't use it.
5. Open the copy in single player with Reticula and look around: bases, chests, inventories, mobs, the End, sky lagoons, unlocked recipes.
6. Only then: swap the mod on the server, point `level-name` in `server.properties` at the new world, and have every player switch too.
7. The server's `config/espresso_flavored.json` is now read as `config/reticula.json`. Rename it, or the settings go back to normal.

There has to be room on the disk for a second copy of the world.

## What it changes

Every mod name in chunks, block entities, items (also inside containers), mobs, players, biomes, structures, advancements, stats, recipe unlocks, game rules,
commands and datapacks, zipped ones too. File and folder names as well. Everything else stays byte for byte the same inside the chunks.

- `renames.txt` says what becomes what.
- **"Names this Reticula may not know"** in the report are things the mod no longer has. If something on that list is still in the game, a rename is missing.
- Chunks packed with LZ4 aren't supported. It says so and stops, and tells you what to do. Minecraft doesn't use LZ4 unless `server.properties` asks for it.
