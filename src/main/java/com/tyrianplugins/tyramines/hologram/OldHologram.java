package com.tyrianplugins.tyramines.hologram;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A hologram for players whose Minecraft is older than display entities (before 1.19.4, like 1.8): an invisible armor
 * stand per row, with the text as its name or the item on its head. For them, ViaVersion would show every text display
 * as a name at the hologram's position, all on top of each other. Sizes, outlines and backgrounds don't exist there.
 */
class OldHologram {

    /** From one row of text to the next. A name is 0.25 blocks high. */
    private static final double TEXT_HEIGHT = 0.28;
    private static final double ITEM_HEIGHT = 0.65;
    /** How far the bottom of the name is above its armor stand. */
    private static final double NAME_OFFSET = 0.25;
    /** How far the bottom of a block on its head is above the armor stand. */
    private static final double HEAD_OFFSET = 1.44;

    /** A row: a text or an item, and how many ticks a turn of the item takes. */
    record Row(@Nullable Component text, @Nullable ItemStack item, @Nullable Integer spinTicks) {
    }

    private final List<ArmorStand> stands = new ArrayList<>();
    private List<Row> rows = List.of();

    /** Shows {@code rows} (top to bottom, the last one at {@code at}) to {@code viewers}; nobody else sees them. */
    void show(Plugin plugin, Location at, List<Row> rows, List<Player> viewers) {
        if (viewers.isEmpty()) {
            remove();
            return;
        }
        if (!sameShape(rows) || !stands.stream().allMatch(ArmorStand::isValid)) {
            remove();
            double y = at.getY();
            for (Row row : rows.reversed()) {
                boolean item = row.item() != null;
                Location spot = at.clone();
                spot.setY(y - (item ? HEAD_OFFSET : NAME_OFFSET));
                spot.setPitch(0);
                stands.addFirst(stand(spot, row));
                y += item ? ITEM_HEIGHT : TEXT_HEIGHT;
            }
        } else {
            for (int i = 0; i < rows.size(); i++) {
                if (!Objects.equals(rows.get(i).text(), this.rows.get(i).text()))
                    name(stands.get(i), rows.get(i).text());
            }
        }
        this.rows = List.copyOf(rows);
        for (Player viewer : viewers)
            stands.forEach(stand -> viewer.showEntity(plugin, stand));
    }

    /** Whether only texts are different, so the armor stands can stay. */
    private boolean sameShape(List<Row> next) {
        if (next.size() != rows.size())
            return false;
        for (int i = 0; i < next.size(); i++) {
            if (!Objects.equals(next.get(i).item(), rows.get(i).item()))
                return false;
        }
        return true;
    }

    /** Nobody sees it unless it's shown to them. Its own method because tests can't simulate it. */
    void hideByDefault(ArmorStand stand) {
        stand.setVisibleByDefault(false);
    }

    private ArmorStand stand(Location at, Row row) {
        return at.getWorld().spawn(at, ArmorStand.class, stand -> {
            hideByDefault(stand);
            stand.setPersistent(false);
            stand.setVisible(false);
            stand.setMarker(true); // no hitbox: never in the way of mining
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setSilent(true);
            if (row.item() != null)
                stand.getEquipment().setHelmet(row.item(), true);
            else
                name(stand, row.text());
        });
    }

    private static void name(ArmorStand stand, @Nullable Component text) {
        stand.customName(text);
        // An empty row stays empty, without the gray box of a name
        stand.setCustomNameVisible(text != null
                && !PlainTextComponentSerializer.plainText().serialize(text).isBlank());
    }

    /** Turns the items that spin. */
    void spin(long tick) {
        for (int i = 0; i < stands.size(); i++) {
            Integer ticks = rows.get(i).spinTicks();
            if (ticks != null)
                stands.get(i).setRotation(360f * (tick % ticks) / ticks, 0);
        }
    }

    void remove() {
        stands.forEach(ArmorStand::remove);
        stands.clear();
        rows = List.of();
    }

    /** The rows of a text with line breaks, each with the look it has in the whole text: a name has only one row. */
    static List<Component> split(Component text) {
        List<List<Component>> rows = new ArrayList<>();
        rows.add(new ArrayList<>());
        collect(text, Style.empty(), rows);
        return rows.stream().map(parts -> parts.size() == 1 ? parts.getFirst()
                : (Component) Component.text().append(parts).build()).toList();
    }

    private static void collect(Component component, Style outer, List<List<Component>> rows) {
        Style style = component.style().merge(outer, Style.Merge.Strategy.IF_ABSENT_ON_TARGET);
        if (component instanceof TextComponent text) {
            String[] parts = text.content().split("\n", -1);
            for (int i = 0; i < parts.length; i++) {
                if (i > 0)
                    rows.add(new ArrayList<>());
                if (!parts[i].isEmpty())
                    rows.getLast().add(Component.text(parts[i], style));
            }
        } else {
            rows.getLast().add(component.children(List.of()).style(style));
        }
        component.children().forEach(child -> collect(child, style, rows));
    }
}
