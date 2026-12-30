# TyraMines

Mines that reset by themselves, for Paper servers. One jar, no other plugins needed.

**[Download the latest version](https://github.com/tyrianplugins/TyraMines/releases/latest)**

## Make a mine

1. `/tmines wand`, then left click one corner and right click the other.
2. `/tmines quick gold`

That's it: the mine is filled, resets by itself, and players can mine it even in a WorldGuard region. Pick other blocks
with a preset, like `/tmines quick gold diamond`, change anything in `/tmines gui`, or take it back with `/tmines undo`.

The presets `starter`, `iron`, `gold`, `diamond` and `nether` are in `plugins/TyraMines/presets.yml`. Adding your own
takes four lines and no reload:

```yaml
emerald:
  blocks: { stone: 80, emerald_ore: 20 }
  timer: 10m
  remaining: 20%
```

## Commands you need

| Command | What it does |
|---|---|
| `/tmines wand` | Gives you the selection wand |
| `/tmines quick <mine> [preset]` | Makes a finished mine from your selection |
| `/tmines gui` | Every mine and setting in menus |
| `/tmines set <mine> <block> [weight]` | Adds a block, or changes how common it is |
| `/tmines unset <mine> <block>` | Removes a block |
| `/tmines timer <mine> <10m\|off>` | Resets this often |
| `/tmines remaining <mine> <20%\|off>` | Resets when this much is left |
| `/tmines reset <mine>` | Resets now |
| `/tmines pause <mine>`, `/tmines resume <mine>` | Stops a mine's own resets for a while |
| `/tmines teleport <mine>` | Takes you there |
| `/tmines list`, `/tmines delete <mine>` | Lists or deletes mines |
| `/tmines undo` | Takes back your last change |

`/tmines help 2` and later pages have the rest: several regions, variants, holograms, rules, custom drops. The
[docs](docs/wiki/index.md) explain them. `/tyramines` works too, and so does `/cm` from CataMines.

Commands need the permission `tyramines.<command>`, like `tyramines.quick`. Operators have all of them.

## For players

`/mines` shows players the mines they can go to, a click takes them there. They need a permission: `tyramines.warp` for
every mine, or `tyramines.warp.<mine>` for one. With LuckPerms:

```
/lp group default permission set tyramines.warp.starter true
```

## Requirements

- Paper 1.21 or newer, or a fork like Purpur
- Java 21 or newer (or whatever your server version needs)

Optional: [FastAsyncWorldEdit](https://modrinth.com/plugin/fastasyncworldedit) resets mines in the background, and it or
WorldEdit adds spheres, schematics and more ([full list](docs/wiki/integrations.md#worldedit)). Also works with
WorldGuard, PlaceholderAPI, Vault, Skript, ItemsAdder, Oraxen, Nexo, MMOItems and MythicMobs.

## Coming from CataMines 3

Stop the server, back up `plugins/CataMines`, replace the CataMines jar with this one and start. The first start copies
your mines, settings and data; `%catamines_...%` placeholders keep working. You need to change:

- permissions: `catamines.` is now `tyramines.`
- WorldGuard regions made with `/cm worldguard`: run `/tmines worldguard *` and delete the old `catamines_...` regions
- plugins using the CataMines API: the package is now `com.tyrianplugins.tyramines.api`

## Releasing a version

Change `version` in `build.gradle.kts`, add a `## <version>` section to `CHANGELOG.md` and push to `main`. GitHub
Actions builds it, runs the tests and publishes the release with the jar. Other pushes are only built and tested.

## License and credits

GNU General Public License v3.0, see [LICENSE.md](LICENSE.md). TyraMines is a fork of
[CataMines](https://github.com/CatalysmRL/CataMines) 3.4.2 by CatalysmRL (C4t4lysm) and contributors, modified by
TyrianPlugins since 2026-12-30.
