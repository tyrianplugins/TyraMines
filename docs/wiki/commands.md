# Commands and permissions

The command is `/tyramines`, or short `/tmines` (`/cm` works too). Tab completion shows what each command
takes.

## Commands

| Command | |
|---|---|
| `/tmines help [page\|command]` | Lists the commands you can use, a page per topic. Hover over a command to see how to type it, click it to start typing it. A command typed without anything after it (like `/tmines region`) shows how to use it, and so does `/tmines help <command>`. |
| `/tmines gui [mine]` | Opens the menus (`/tmines menu`). Without a mine, you're back in the menu you had open last, so you can edit something, try it out and carry on where you were. |
| `/tmines list [page]` | Lists all mines, the newest first (the menu too). Click a mine for its details. |
| `/tmines stats [player]` | Shows how many blocks you or a player mined, in total and per mine. |
| `/tmines top [mine]` | Lists the 10 players who mined the most blocks, everywhere or in one mine. |
| `/tmines info [mine]` | Shows a mine's regions, variants, reset conditions, blocks left and problems. Without a name, the mine you're in (with a list to pick from where several overlap). Click a region to teleport there. |
| `/tmines wand [first\|second\|clear]` | Gives you the selection wand: left click one corner, right click the other. `first` and `second` set a corner where you stand, `clear` forgets the selection. |
| `/tmines quick <mine> [preset]` | Makes a finished mine from your selection with a [preset](getting-started.md#your-first-mine): filled, resetting by itself and open in WorldGuard. |
| `/tmines create <mine> [clipboard\|schematic]` | Creates a mine from your selection, or from your clipboard or a [schematic](mines.md#schematics). |
| `/tmines delete <mine>` | Deletes a mine. |
| `/tmines rename <mine[:variant]> <new-name>` | Renames a mine, or one of its variants. The current name is suggested, so a typo is quick to fix. |
| `/tmines copy <mine> <new-name> [here]` | Makes a [copy](mines.md#copying-a-mine) of a mine at your selection, or with `here` where you stand (`/tmines clone`). |
| `/tmines displayname <mine> <display name>` | Sets the name shown in messages and menus. The current one is suggested, to change a small part of it. |
| `/tmines set <mine[:variant[:region]]> <block> [weight]` | Adds a block or changes its weight (how common it is compared to the others, default 100). |
| `/tmines unset <mine[:variant[:region]]> <block\|*>` | Removes a block wherever it is in the mine (every variant and step), or only where you name. `*` removes every block. Undo with `/tmines undo`. |
| `/tmines pattern <mine[:variant[:region]]> <pattern>` | Fills a step with a pattern, like `50%stone,50%andesite` or `##logs`. With WorldEdit, anything `//set` takes. |
| `/tmines region add <mine> <name> [clipboard\|schematic]` | Adds a region: your selection, your clipboard or a [schematic](mines.md#schematics). |
| `/tmines region remove <mine:region>` | Removes a region no step uses. |
| `/tmines region rename <mine:region> <new-name>` | Renames a region, in the steps that fill it and the rules that name it too. |
| `/tmines variant add <mine> <name> [copy-of]` | Adds a variant: an empty block list on the first region (fill it with `/tmines set <mine:name> <block>`), or a copy of another variant. |
| `/tmines variant remove <mine:variant>` | Removes a variant (not the last one). |
| `/tmines variant rename <mine:variant> <new-name>` | Renames a variant, like `/tmines rename <mine:variant>`. |
| `/tmines variant weight <mine[:variant]> <weight>` | How often the variant is picked, compared to the others. |
| `/tmines region cut <mine:region> below\|above <y\|here>` | Cuts a sphere region: `below 64` keeps y 64 and up (a [dome](mines.md#domes-and-bowls)), `above 63` keeps 63 and down. `here` is where you stand. `/tmines region cut <mine:region> none` makes it whole again. |
| `/tmines redefine <mine[:region]>` | Moves a region to your selection. |
| `/tmines select <mine[:region]>` | Selects a region (`/tmines sel`), to change it and `/tmines redefine` it, or to build around it. A cut sphere selects the whole sphere, a schematic region the box around it. |
| `/tmines show <mine[:region]>` | Shows the outline of a mine's regions (or one region) with particles for a minute, each region in its own color. Only you see it. Run it again to hide it. |
| `/tmines reset <mine[:variant]>` | Resets a mine. With a variant (`/tmines reset gold:special`) it fills that one; the variant rolled for the next reset still comes after it. |
| `/tmines timer <mine> <time\|off>` | Resets the mine this often: `10m`, `1h30m`, or `90` for seconds (`/tmines delay`). |
| `/tmines remaining <mine> <amount\|off>` | Resets the mine once this many blocks or fewer are left: a percent (`25%`) or a number of blocks (`100`, `0` = fully mined). The old name `/tmines resetpercentage` works too. |
| `/tmines pause <mine>`, `/tmines resume <mine>` | Pauses a mine: it keeps its settings and can be mined, but doesn't reset by itself. `/tmines reset` still works. After `resume`, the timer starts over. |
| `/mines [mine]` | For players: a menu of the mines they can go to, or straight to one (`/tmines warp`, in case another plugin has `/mines` too). See [below](#mines-for-players). |
| `/tmines worldguard <mine> [remove]` | Creates a [WorldGuard region](integrations.md#worldguard-and-other-protection) for the mine so players can mine it, or removes it (`/tmines wg`). |
| `/tmines teleport <mine[:region]> [players]` | Teleports you or other players (`@a` works too) to the top of a mine, or of one of its regions (`/tmines tp`). |
| `/tmines hologram add <mine> [preset]` | Adds a [hologram](mines.md#holograms) at your eye height, with a [preset](mines.md#presets-and-defaults) of `holograms.yml` if you name one (`/tmines holo`). |
| `/tmines hologram edit <mine> [number]` | Opens the menu of a hologram: that number, else the one nearest to you, else the list of the mine's holograms. Sneaking + right clicking a hologram opens it too. |
| `/tmines hologram preset <mine> <preset>` | Gives the hologram nearest to you a preset; `none` takes it off. |
| `/tmines hologram move <mine> [number]` | Moves a hologram to your eye height: that number (1 is the first one in the list), else the one nearest to you. |
| `/tmines hologram remove <mine> [number]` | Removes a hologram: that number, else the one nearest to you. |
| `/tmines hologram text <mine> <line 1>\|<line 2>...` | Changes the text of the hologram nearest to you; `default` for its preset's or the language file's. |
| `/tmines item save\|give\|list\|delete ...` | The [item library](drops.md#item-library): `save <name>`, `give <name> [players] [amount]` (`@a` works too), `list [page]` (hover to see an item) and `delete <name>`. |
| `/tmines var set\|add\|delete\|get\|clear <variable> ...` | Changes [variables](rules/variables.md#from-commands) from the console, other plugins or a store, like `/tmines var set global.booster 1 for 1h`. |
| `/tmines reload [mine]` | Reloads mine files, `config.yml`, `items.yml`, `rules.yml`, `drop-tables.yml`, `holograms.yml` and the language files. |
| `/tmines version` | Shows the versions of TyraMines, the server, WorldEdit, Java and the plugins TyraMines works with. Click the last line to copy them all, then paste them into a bug report. |
| `/tmines undo`, `/tmines redo` | Undoes or redoes your last change, from commands or the menus. |
| `/tmines confirm` | Confirms a change to many mines at once. |

### Targets

Mine commands take a target:

- `gold`: the mine `gold`
- `gold:center`: the region `center` of the mine (`region`, `redefine`)
- `gold:jackpot:center`: the block list of variant `jackpot` that fills `center` (`set`, `unset`, `pattern`)
- `gold:jackpot:center#2`: when several steps of `jackpot` fill `center` (layers), only the 2nd of them. Without
  the number, all of them
- `gold:jackpot`: the first block list of variant `jackpot`
- `*` for every mine, like `/tmines reset *` (needs `tyramines.admin` and a `/tmines confirm`), or `gold:*` for every
  variant or region of a mine

## Permissions

Every command has the permission `tyramines.<command>`, like `tyramines.reset`. Mine commands also accept
`tyramines.<command>.<mine>` for one mine only, like `tyramines.reset.gold`.

| Permission | |
|---|---|
| `tyramines.*` | Every command. |
| `tyramines.admin` | Use `*` to target every mine at once. |
| `tyramines.gui` | Open the menus. Changes in them need the permission of the matching command. |
| `tyramines.settings` | Change mine settings in the menus. |
| `tyramines.updates` | Hear about new TyraMines versions when joining (turn the check off with `update-check: false` in `config.yml`). |

The others default to operators.

### /mines for players

Players see `/mines` once they have `tyramines.warp` (every mine) or `tyramines.warp.<mine>` (only that one). The menu
shows only their mines, without suspended ones.

It takes them on top of the mine. To pick the spot yourself, set the mine's `reset-teleport` to a
[location](settings.md#players-and-drops). Players stuck in a reset go there too.

The teleport is instant. If you use a combat plugin, add `mines` and `tmines` to its blocked commands.

### Admin permissions

These are **not** part of `tyramines.*`. The first two give the power to run commands as the console: only give
them to people you would trust with console access.

| Permission | |
|---|---|
| `tyramines-admin.rules` | Edit rules in the menus (rules can run console commands). `tyramines-admin.rules.<mine>` for one mine. |
| `tyramines-admin.nbt` | Use blocks with NBT in `/tmines set`, `/tmines pattern` and the menus (command blocks, signs with click events). |
| `tyramines-admin.bypass` | Mine without meeting a mine's `break-requires`, and in suspended mines. Nobody has it by default, not even operators, so you can test your requirements while opped. |

`rules` and `nbt` default to op. Rules and NBT in mine files written by hand always work, since only people with
access to the server's files can write those.
