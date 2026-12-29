# The owner's commands

In `commands/`. Only the player named ZetaReticula can use them, operator or not. Replies go to the owner alone, and `/execute as` is turned down.
Trustworthy only with `online-mode=true`.

| Command | What |
|---|---|
| `/restoreinv <player> [deaths_ago]` | Gives back what they carried at one of their last 5 deaths, once each |
| `/whispers <sender> <receiver>` | `/msg` both ways, last 24 hours. Logged to `whisper_logs/` |
| `/invsee <player> [ender\|backpack\|belt]` | Their things, live. Read-only while the owner is in spectator, so also while vanished |
| `/lastdeath <player>` | Where and why, and takes you there |
| `/unstuck <player>` | Moves them to the nearest safe spot |
| `/goto <player>`, `/goto return` | There, and back to where you were before the first jump |
| `/bring <player>` | To you |
| `/whotook`, `/whotook nearby` | Container log for what you look at (or within 8 blocks), 30 days. `container_logs/`. No hoppers, explosions or minecarts |
| `/freeze <player>` | Holds them; again to thaw. Forgotten on restart or their death |
| `/vanish` | Spectator, but the player list shows your name as usual. `/vanish` or `/unvanish` to come back |
| `/vanish fake`, `/unvanish fake` | Also off the list, with the game's leave and join messages. `/list` still names you, and a real logout says "left" again |
| `/gm <mode>` | Your own game mode |
| `/smite <player> [damage]` | Lightning, harmless unless `damage` (which also starts fires) |
| `/spawnfor <player> <mob>` | 3 blocks behind them |

## What 26.4 refuses

A server won't start with any of these, and compiling doesn't notice: a plain lambda in `requires` (use Fabric's `PermissionPredicates`), Brigadier's number
and string argument types (use `IntegerArgument`, `StringArgument`), and a plain suggestion lambda (use `SuggestionProviders.serverOnly`).
