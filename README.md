# TyraMines

Mines that reset by themselves, for Paper servers. One jar, no other plugins needed.

**[Download the latest version](https://github.com/tyrianplugins/TyraMines/releases/latest)**

## Make a mine

1. `/mine wand`, then left click one corner and right click the other.
2. `/mine quick gold`

That's it: the mine is filled, resets by itself, and players can mine it even in a WorldGuard region. Pick other blocks
with a preset, like `/mine quick gold diamond`, change anything in `/mine gui`, or take it back with `/mine undo`.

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
| `/mine wand` | Gives you the selection wand |
| `/mine quick <mine> [preset]` | Makes a finished mine from your selection |
| `/mine gui` | Every mine and setting in menus |
| `/mine set <mine> <block> [weight]` | Adds a block, or changes how common it is |
| `/mine unset <mine> <block>` | Removes a block |
| `/mine timer <mine> <10m\|off>` | Resets this often |
| `/mine remaining <mine> <20%\|off>` | Resets when this much is left |
| `/mine reset <mine>` | Resets now |
| `/mine teleport <mine>` | Takes you there |
| `/mine list`, `/mine delete <mine>` | Lists or deletes mines |
| `/mine undo` | Takes back your last change |

`/mine help 2` and later pages have the rest: several regions, variants, holograms, rules, custom drops. The
[docs](docs/wiki/index.md) explain them. `/tyramines`, `/mines` and `/cm` work too.

Commands need the permission `tyramines.<command>`, like `tyramines.quick`. Operators have all of them.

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
- WorldGuard regions made with `/cm worldguard`: run `/mine worldguard *` and delete the old `catamines_...` regions
- plugins using the CataMines API: the package is now `com.tyrianplugins.tyramines.api`

## Releasing a version

Change `version` in `build.gradle.kts`, add a `## <version>` section to `CHANGELOG.md` and push to `main`. GitHub
Actions builds it, runs the tests and publishes the release with the jar. Other pushes are only built and tested.

## License and credits

GNU General Public License v3.0, see [LICENSE.md](LICENSE.md). TyraMines is a fork of
[CataMines](https://github.com/CatalysmRL/CataMines) 3.4.2 by CatalysmRL (C4t4lysm) and contributors, modified by
TyrianPlugins since 2026-12-30.
