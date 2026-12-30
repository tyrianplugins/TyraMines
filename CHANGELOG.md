# Changelog

Changes of this fork. It starts from CataMines 3.4.2 by CatalysmRL.

## 3.5.0

**New**
- `/cm quick <mine> [preset]` makes a finished mine from your WorldEdit selection: filled, resetting by itself and open in WorldGuard. One `/cm undo` takes it back.
- `presets.yml` with five ready-made mines (starter, iron, gold, diamond, nether). Add your own, no reload needed.
- A **New mine** button in `/cm gui`.
- The first page of `/cm help` has everything a normal mine needs, special cases come after.

**Fixed**
- An unreadable `stats.yml`, `pity.yml` or `variables.yml` was replaced with empty data on the next save. It is now kept as a `.broken` copy, and the console says so.
- One mine file with an unexpected error, like a timer with far too many digits, could stop all mines from loading.
- Players in a mine under a roof were moved into the roof on a reset. They now go to the first spot with room, up to 32 blocks up.
- Spectators were teleported out of resetting mines.
- A block a player placed where a mine block was just mined could get that mine block's drop settings.
- Deleting a mine while it was resetting ran its reset rules anyway and brought its data file back.
- `/cm reload` during a reset lost that reset's block count.
- With plain WorldEdit, two mines next to each other resetting together let go of each other's loaded chunks.

**Faster**
- Finishing a reset with plain WorldEdit no longer counts a box-shaped mine block by block.
- The `allblocks` placeholders no longer add up every player each time a scoreboard asks.

**Removed**
- bStats statistics.
- The update check asks this fork's GitHub releases, not Hangar and Modrinth.
