package com.tyrianplugins.tyramines.utils;

import com.destroystokyo.paper.ParticleBuilder;
import com.tyrianplugins.tyramines.blocks.BlockVector3;
import com.tyrianplugins.tyramines.blocks.CuboidRegion;
import com.tyrianplugins.tyramines.blocks.RegionOutline;
import com.tyrianplugins.tyramines.blocks.Vector3;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.model.RegionDefinition.Vec3;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * The selection wand ({@code /tmines wand}): left click one corner, right click the other. The box shows its outline
 * while the wand is in hand. With WorldEdit its selections work too; whichever the player made last counts.
 */
public final class Selections implements Listener {

    public static final String PERMISSION = "tyramines.wand";
    private static final Color OUTLINE = Color.LIME;
    private static final long OUTLINE_TICKS = 10;
    /** Bigger boxes still work, but their outline can't be seen as a whole anyway. */
    private static final double OUTLINE_DISTANCE = 128;

    private static final class Selection {
        final World world;
        @Nullable BlockVector3 first;
        @Nullable BlockVector3 second;
        /** The WorldEdit selection when this one was made: a different one later is newer. */
        @Nullable RegionDefinition worldEdit;
        /** The outline's points, null after a change. */
        @Nullable List<Vector3> outline;

        Selection(World world) {
            this.world = world;
        }

        @Nullable CuboidRegion box() {
            return first == null || second == null ? null : new CuboidRegion(first, second);
        }
    }

    private final NamespacedKey key;
    private final Map<UUID, Selection> selections = new HashMap<>();

    public Selections(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "wand");
        Bukkit.getScheduler().runTaskTimer(plugin, this::showOutlines, OUTLINE_TICKS, OUTLINE_TICKS);
    }

    // ---- Selection ----

    /**
     * What the player selected, or null if nothing (or only one corner).
     *
     * @throws IllegalArgumentException for a kind of WorldEdit selection mines can't have
     */
    public @Nullable RegionDefinition get(Player player) {
        Selection own = selections.get(player.getUniqueId());
        CuboidRegion box = own == null ? null : own.box();
        WorldEditSupport worldEdit = WorldEditSupport.get();
        if (box == null)
            return worldEdit == null ? null : worldEdit.selection(player);
        RegionDefinition other = worldEditSelection(player);
        if (other != null && !other.equals(own.worldEdit))
            return other;
        return new RegionDefinition.Cuboid(own.world.getName(), vec(box.min()), vec(box.max()));
    }

    private static @Nullable RegionDefinition worldEditSelection(Player player) {
        WorldEditSupport worldEdit = WorldEditSupport.get();
        try {
            return worldEdit == null ? null : worldEdit.selection(player);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Vec3 vec(BlockVector3 v) {
        return new Vec3(v.x(), v.y(), v.z());
    }

    /** Selects a box. */
    public void select(Player player, World world, CuboidRegion box) {
        Selection selection = new Selection(world);
        selection.first = box.min();
        selection.second = box.max();
        selection.worldEdit = worldEditSelection(player);
        selections.put(player.getUniqueId(), selection);
    }

    public void clear(Player player) {
        selections.remove(player.getUniqueId());
    }

    /** Sets one corner; the other one stays if it's in the same world. */
    public void corner(Player player, boolean first, Block block) {
        Selection selection = selections.get(player.getUniqueId());
        if (selection == null || !selection.world.equals(block.getWorld())) {
            selection = new Selection(block.getWorld());
            selections.put(player.getUniqueId(), selection);
        }
        BlockVector3 at = BlockVector3.at(block.getX(), block.getY(), block.getZ());
        boolean same = at.equals(first ? selection.first : selection.second);
        if (first)
            selection.first = at;
        else
            selection.second = at;
        selection.worldEdit = worldEditSelection(player);
        if (same)
            return; // clicked twice: nothing new to tell
        selection.outline = null;
        String corner = at.x() + ", " + at.y() + ", " + at.z();
        CuboidRegion box = selection.box();
        if (box == null) {
            (first ? Message.WAND_FIRST : Message.WAND_SECOND).send(player, corner);
            return;
        }
        BlockVector3 size = box.max().subtract(box.min()).add(1, 1, 1);
        Message.WAND_SELECTED.send(player, corner, size.x() + "x" + size.y() + "x" + size.z(), box.getVolume());
    }

    // ---- Wand ----

    public boolean isWand(@Nullable ItemStack item) {
        return item != null && item.getType() == Material.BLAZE_ROD
                && item.getPersistentDataContainer().has(key, PersistentDataType.BOOLEAN);
    }

    /** Puts a wand into the player's inventory, unless they have one. @return false if there's no room */
    public boolean give(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (isWand(item))
                return true;
        }
        ItemStack wand = new ItemStack(Material.BLAZE_ROD);
        wand.editMeta(meta -> {
            meta.itemName(Message.WAND_NAME.component(player));
            meta.lore(Message.WAND_LORE.lines(player));
            meta.setEnchantmentGlintOverride(true);
            meta.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, true);
        });
        return player.getInventory().addItem(wand).isEmpty();
    }

    /** First of all listeners: selecting works in protected areas too, it changes nothing. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null || !isWand(event.getItem()) || !event.getPlayer().hasPermission(PERMISSION))
            return;
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);
        if (event.getHand() == EquipmentSlot.HAND)
            corner(event.getPlayer(), event.getAction() == Action.LEFT_CLICK_BLOCK, block);
    }

    /** The wand never breaks anything, not even in creative mode. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreak(BlockBreakEvent event) {
        if (isWand(event.getPlayer().getInventory().getItemInMainHand()))
            event.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        clear(event.getPlayer());
    }

    private void showOutlines() {
        for (Map.Entry<UUID, Selection> entry : selections.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            Selection selection = entry.getValue();
            CuboidRegion box = selection.box();
            if (player == null || box == null || !Objects.equals(player.getWorld(), selection.world)
                    || !isWand(player.getInventory().getItemInMainHand()))
                continue;
            if (selection.outline == null)
                selection.outline = RegionOutline.of(box);
            draw(player, selection.world, selection.outline, OUTLINE);
        }
    }

    /** Shows points as particles, only to this player and only those near enough to see. */
    public static void draw(Player player, World world, List<Vector3> points, Color color) {
        ParticleBuilder particle = new ParticleBuilder(Particle.DUST).receivers(player).force(true).color(color, 1.2f);
        double x = player.getX();
        double y = player.getY();
        double z = player.getZ();
        for (Vector3 p : points) {
            if (Math.abs(p.x() - x) < OUTLINE_DISTANCE && Math.abs(p.y() - y) < OUTLINE_DISTANCE
                    && Math.abs(p.z() - z) < OUTLINE_DISTANCE)
                particle.location(world, p.x(), p.y(), p.z()).spawn();
        }
    }
}
