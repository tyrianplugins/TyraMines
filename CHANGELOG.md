# Changelog

TyraMines starts from CataMines 3.4.2 by CatalysmRL.

## 1.3.1

**Fixed**
- Players older than 1.19.4 (like 1.8, through ViaVersion) saw all lines of a hologram on top of each other. They now get their own version of it, with the lines below each other. Works with ViaVersion on the server or on Velocity. Sizes, outlines and backgrounds don't exist in those versions.

## 1.3.0

**New**
- `/mines` for players: a menu of the mines they can go to, a click takes them there. Give them `tyramines.warp` for every mine, or `tyramines.warp.<mine>` for one. `/mines <mine>` goes straight to it.
- Reset times to click: 1, 5, 10, 15, 30 or 60 minutes under **Reset conditions** in a mine's menu. Choose your own with `timer-choices` in `config.yml`. `/tmines timer` suggests them too, and typing `7` offers `7m`.
- **New mine** in `/tmines gui` lets you pick a preset and shows its blocks and timer.
- `/tmines pause <mine>` and `/tmines resume <mine>`, or a click on the status dye in a mine's menu: a paused mine keeps its settings but doesn't reset by itself.
- **Reset all mines** in `/tmines gui`.

## 1.2.1

**Fixed**
- Without a server restart (with a plugin manager like PlugMan), the plugin ran but `/tyramines` and `/tmines` didn't exist. They are added now, though a restart is still the safer way.

## 1.2.0

**Changed**
- The command is now `/tyramines`, or short `/tmines`. `/mine` and `/mines` are gone, `/cm` still works. Texts you didn't change in the language files are updated by themselves.

## 1.1.0

**New**
- Hungarian: set `language: hu` in `config.yml`, or `language: auto` to show each player their own game language. All messages, menus and command help are translated.

## 1.0.0

**New**
- The first version as TyraMines. The command is `/mine`; `/cm` still works. The first start copies the mines, settings and data of CataMines 3. Permissions now start with `tyramines.`.
- WorldEdit isn't needed anymore. With it (or FastAsyncWorldEdit) you still get its selections, patterns, schematics, blocks with NBT and background resets.
- `/mine wand`: left click one corner, right click the other. The box shows its outline while you hold the wand.
- `/mine quick <mine> [preset]` makes a finished mine from your selection: filled, resetting by itself and open in WorldGuard. One `/mine undo` takes it back.
- `presets.yml` with five ready-made mines (starter, iron, gold, diamond, nether). Add your own, no reload needed.
- A **New mine** button in `/mine gui`.
- The first page of `/mine help` has everything a normal mine needs, special cases come after.

**Fixed**
- An unreadable `stats.yml`, `pity.yml` or `variables.yml` was replaced with empty data on the next save. It is now kept as a `.broken` copy, and the console says so.
- One mine file with an unexpected error, like a timer with far too many digits, could stop all mines from loading.
- Players in a mine under a roof were moved into the roof on a reset. They now go to the first spot with room, up to 32 blocks up.
- Spectators were teleported out of resetting mines.
- A block a player placed where a mine block was just mined could get that mine block's drop settings.
- Deleting a mine while it was resetting ran its reset rules anyway and brought its data file back.
- `/mine reload` during a reset lost that reset's block count.
- Without FastAsyncWorldEdit, two mines next to each other resetting together let go of each other's loaded chunks.
- Schematic mines no longer add another copy of the schematic's entities (item frames, armor stands) on each reset; only its blocks are placed.

**Faster**
- Finishing a reset without FastAsyncWorldEdit no longer counts a box-shaped mine block by block.
- The `allblocks` placeholders no longer add up every player each time a scoreboard asks.

**Changed**
- Mines from a convex WorldEdit selection can have a few more blocks on their surface, which rounding used to leave out.

**Removed**
- bStats statistics.
- The update check asks the TyraMines GitHub releases, not Hangar and Modrinth.
