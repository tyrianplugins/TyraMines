# CataMines (Tyrian fork)

Mines that reset by themselves, for Paper servers. This is a fork of
[CataMines by CatalysmRL](https://github.com/CatalysmRL/CataMines) that makes setting up a mine one command and fixes
several bugs. Your existing CataMines 3 mines, settings, permissions and placeholders keep working.

**[Download the latest version](https://github.com/tyrianplugins/CataMines/releases/latest)**

## Make a mine

1. Select an area with the WorldEdit wand (`//wand`).
2. Type `/cm quick gold`.

That's it: the mine is filled, resets by itself, and players can mine it even in a WorldGuard region. Pick other blocks
with a preset, like `/cm quick gold diamond`, change anything in `/cm gui`, or take it back with `/cm undo`.

The presets `starter`, `iron`, `gold`, `diamond` and `nether` are in `plugins/CataMines/presets.yml`. Adding your own
takes three lines and no reload:

```yaml
emerald:
  blocks: { stone: 80, emerald_ore: 20 }
  timer: 10m
  remaining: 20%
```

## Commands you need

| Command | What it does |
|---|---|
| `/cm quick <mine> [preset]` | Makes a finished mine from your selection |
| `/cm gui` | Every mine and setting in menus |
| `/cm set <mine> <block> [weight]` | Adds a block, or changes how common it is |
| `/cm unset <mine> <block>` | Removes a block |
| `/cm timer <mine> <10m\|off>` | Resets this often |
| `/cm remaining <mine> <20%\|off>` | Resets when this much is left |
| `/cm reset <mine>` | Resets now |
| `/cm teleport <mine>` | Takes you there |
| `/cm list`, `/cm delete <mine>` | Lists or deletes mines |
| `/cm undo` | Takes back your last change |

`/cm help 2` and later pages have the rest: several regions, variants, holograms, rules, custom drops. The
[wiki](https://catalysmrl.github.io/CataMines/) of the original plugin explains those (it doesn't know `/cm quick`).

Commands need the permission `catamines.<command>`, like `catamines.quick`. Operators have all of them.

## Requirements

- Paper 1.21 or newer, or a fork like Purpur
- Java 21 or newer (or whatever your server version needs)
- [WorldEdit](https://modrinth.com/plugin/worldedit) or
  [FastAsyncWorldEdit](https://modrinth.com/plugin/fastasyncworldedit) (recommended, resets run in the background)

Optional: WorldGuard, PlaceholderAPI, Vault, Skript, ItemsAdder, Oraxen, Nexo, MMOItems, MythicMobs.

## Switching from the original

Stop the server, back up `plugins/CataMines/`, replace the jar, start. What changed is in the
[changelog](CHANGELOG.md).

## Releasing a version

Change `version` in `build.gradle.kts`, add a `## <version>` section to `CHANGELOG.md` and push to `main`. GitHub
Actions builds it, runs the tests and publishes the release with the jar. Other pushes are only built and tested.

## License

GNU General Public License v3.0, see [LICENSE.md](LICENSE.md). CataMines is made by CatalysmRL (C4t4lysm) and
contributors; modified by TyrianPlugins since 2026-12-30.
