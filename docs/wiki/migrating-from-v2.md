# Migrating from CataMines 2

Your mines are converted automatically. Replace the old jar with the new one and start the server.

!!! warning "Back up first"
    The original mine files are kept, but test the update on a copy of your server first, especially on a big one.
    CataMines 3 needs Paper (or a fork) 1.21 or newer and Java 21.

## What happens

When the mines load, every mine file of CataMines 2 is converted to the new format. The original goes to
`plugins/TyraMines/mines/v2-backup/`. A CataMines 2 mine file added to `mines/` later is converted by `/tmines reload`.

A mine name with characters that aren't allowed anymore (like spaces) gets `_` instead: `Gold Mine` becomes
`Gold_Mine`.

Anything that doesn't carry over exactly is listed in the console for that mine. Read it once after the first
start.

## What carries over

| CataMines 2 | CataMines 3 |
|---|---|
| Region | A region `main` of the same shape (CataMines 2.6 shapes too: cylinder, ellipsoid, polygon, convex) |
| Composition | Variant `main` with one block list; the chances become the blocks' weights. Blocks with chance 0 are left out. |
| Replace mode | The step only refills mined-out blocks (`refill: air`) |
| Loot tables | Custom [drops](drops.md) of the block with chance, amount and Fortune. "Add loot table" keeps the vanilla drops. Items with a name, lore or enchantments are saved in the [item library](drops.md#item-library). |
| Reset mode, delay, percentage | The reset timer and/or the percentage of blocks left (0% becomes `0`: when it's fully mined) |
| Stopped mines | No reset conditions: they only reset by command |
| Teleport players, reset location | Where players inside go on a reset: on top, or to the location |
| Warnings, warn seconds, warn distance | Warnings, warning times and reset message in the [settings](settings.md). Messages and countdown go to players in the mine or within the warn distance (`messages-to`, `countdown-to`) |
| Warn global | The messages go to everyone online (`messages-to: "@server"`), the countdown stays near the mine |
| Hotbar | The countdown in the action bar |
| Own messages | Own warning, reset and countdown texts. `%mine%`, `%cm%`, `%seconds%`, `%remainingblocksper%` and `/n` become `<mine>`, `<prefix>`, `<time>`, `<mine.remaining-percent>` and `<newline>`. |
| Minimum Efficiency level | A break requirement: `enchant{e=efficiency, min=N}` |

## What doesn't

- The mine's own teleport location: `/tmines teleport` goes to the top of the mine.
- The old `config.yml`, `default_properties.yml` and language files, prefix included. They're moved to
  `plugins/TyraMines/v2-backup/` and a new `config.yml` is made. Set the language and defaults in the new
  [config.yml](settings.md#configyml), and the prefix and texts in the new [language files](messages.md).

## Placeholders and permissions

The PlaceholderAPI placeholders of CataMines 2 keep working. The new names are shorter, and there are some new
ones too (see [Integrations](integrations.md#placeholderapi)):

| CataMines 2 | CataMines 3 |
|---|---|
| `%tyramines_countdown_<mine>%`, `%tyramines_time_<mine>%` | `%tyramines_nextreset_<mine>%` |
| `%tyramines_timestring_<mine>%` | `%tyramines_nextresetlong_<mine>%` |
| `%tyramines_remainingseconds_<mine>%` | `%tyramines_nextresetseconds_<mine>%` |
| `%tyramines_totalblocks_<mine>%` | `%tyramines_total_<mine>%` |
| `%tyramines_remainingblocks_<mine>%` | `%tyramines_remaining_<mine>%` |
| `%tyramines_minedblocks_<mine>%` | `%tyramines_mined_<mine>%` |
| `%tyramines_remainingblockspercentage_<mine>%` | `%tyramines_remainingpercent_<mine>%` |
| `%tyramines_resetpercentage_<mine>%` | the same |

Some permissions changed with their commands. Give your groups the new ones:

| CataMines 2 | CataMines 3 |
|---|---|
| `tyramines.setdelay`, `tyramines.resetmode`, `tyramines.start`, `tyramines.stop` | `tyramines.timer` and `tyramines.remaining` (`/tmines timer <mine> off` stops a mine's timer) |
| `tyramines.resetpercentage` | `tyramines.remaining` |
| `tyramines.flag`, `tyramines.setteleport` | `tyramines.settings` (in the menus, with `tyramines.gui`) |
| `tyramines.break` (mine without the Efficiency level) | `tyramines-admin.bypass` |
| `tyramines.starttasks`, `tyramines.stoptasks` | gone |

All other permissions (`create`, `delete`, `set`, `reset`, `teleport`, ...) are the same. See
[Commands and permissions](commands.md#permissions).

## After converting

- Check `/tmines list`: mines with problems are marked, and `/tmines info <mine>` lists them.
- Look at a mine in `/tmines gui` to see the new options: variants, rules, drops, block health.
