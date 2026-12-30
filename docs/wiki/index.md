---
hide:
  - toc
---

<div class="cm-hero" markdown>
<div class="cm-hero__text" markdown>

# TyraMines

**Mines that refill themselves**, on a timer, when they're mined out or by command. You decide what fills them, what
they drop and what happens when players mine them. Set it all up in the menus (`/tmines gui`), and undo any change.

[Set up your first mine](getting-started.md)
[Download](download.md)

</div>
<div class="cm-mine" data-cm-mine></div>
</div>

## What a mine can do

<div class="cm-clips" markdown>
<div class="cm-clip" markdown>

### Reset your way

On a timer, below a percentage of blocks left, or by command, with warnings, a countdown and a reset message. All at
once, or layer by layer: see [Settings](settings.md).

</div>
<div class="cm-clip" markdown>

### Hit the jackpot

[Variants](mines.md#variants) give a mine different outcomes, like a rare jackpot. Fill each one with any mix of
[blocks](blocks.md), a WorldEdit pattern or a schematic.

</div>
<div class="cm-clip cm-clip--wide" markdown>

### Show what's coming

[Holograms](mines.md#holograms) with the time until the next reset, the blocks left, the next variant or the top miners.

</div>
<div class="cm-clip" markdown>

### Make blocks fight back

[Tougher blocks](blocks.md#tougher-blocks) take several hits or longer to mine. Heads with skins, filled chests and
the blocks of resource pack plugins work too.

</div>
<div class="cm-clip" markdown>

### Hide some treasure

[Glowing blocks](blocks.md#glowing-blocks), [custom drops](drops.md) with chances and Fortune, and
[rules](rules/index.md) that pay money, play effects or run commands.

</div>
</div>

## Where to start

- **New here?** Follow the [Quick tour](tour.md): about 10 minutes from an empty field to a mine with a jackpot,
  a hologram and rewards.
- **Looking for ideas?** Copy a setup from the [Examples](rules/examples.md).
- **Coming from CataMines 2?** Your mines convert automatically: [Migrating from CataMines 2](migrating-from-v2.md).

## Requirements

- Paper 1.21 - 26.4.1, or a fork of Paper (Purpur, Pufferfish, Leaf, ...). Spigot isn't supported.
- Java 21 or newer
- Nothing else. FastAsyncWorldEdit is optional: resets run in the background with it
- Optional: PlaceholderAPI, Vault with an economy plugin, Skript 2.15 or newer

## Help

Found a bug or missing something? Open an issue on [GitHub](https://github.com/tyrianplugins/TyraMines/issues), or
ask on [Discord](https://discord.gg/CFGKQ3rRD5).
