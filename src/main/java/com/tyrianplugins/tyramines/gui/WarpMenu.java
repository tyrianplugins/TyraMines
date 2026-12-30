package com.tyrianplugins.tyramines.gui;

import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.MineSettings;
import com.tyrianplugins.tyramines.reset.MineResetter;
import com.tyrianplugins.tyramines.runtime.Mine;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/** {@code /mines}, for players: the mines they may go to, a click teleports. Nothing can be changed here. */
public final class WarpMenu extends PagedMenu<Mine> {

    private WarpMenu(TyraMines plugin, Player player) {
        super(plugin, player, null);
    }

    /** Opens the menu, or tells the player that there's no mine for them. */
    public static void open(TyraMines plugin, Player player) {
        WarpMenu menu = new WarpMenu(plugin, player);
        if (menu.entries().isEmpty())
            Message.WARP_NONE.send(player);
        else
            menu.open();
    }

    /**
     * Teleports the player to the mine: to its {@code reset-teleport-location} if it uses one, else on top of it.
     * Doesn't check permissions.
     */
    public static void warp(TyraMines plugin, Player player, Mine mine) {
        Component name = MineMenus.displayName(mine, player);
        Location spot;
        try {
            spot = spot(plugin.getResetter().compile(mine), player);
        } catch (CompiledMine.CompileException e) {
            Message.WARP_FAILED.send(player, name); // /tmines info tells admins why
            return;
        }
        if (!player.teleport(spot)) { // another plugin stopped it
            Message.WARP_FAILED.send(player, name);
            return;
        }
        Message.WARP_SUCCESS.send(player, name);
        player.playSound(spot, Sound.ITEM_CHORUS_FRUIT_TELEPORT, 0.3f, 1f);
    }

    private static Location spot(CompiledMine compiled, Player player) {
        Location own = compiled.resetTeleportLocation();
        if (own != null && compiled.definition().settings().resetTeleport() == MineSettings.ResetTeleport.LOCATION)
            return own.clone();
        Location top = compiled.topCenter(null);
        MineResetter.outOfRoof(top);
        top.setYaw(player.getLocation().getYaw());
        top.setPitch(player.getLocation().getPitch());
        return top;
    }

    private boolean mayWarp(Mine mine) {
        return player.hasPermission("tyramines.warp") || player.hasPermission("tyramines.warp." + mine.name());
    }

    @Override
    protected Component title() {
        return Message.GUI_TITLE_WARP.component(player);
    }

    @Override
    protected boolean live() {
        return true;
    }

    /** /tmines gui opens the admin menus, never this one. */
    @Override
    protected boolean remembered() {
        return false;
    }

    @Override
    protected List<Mine> entries() {
        return plugin.getMineRegistry().names().stream().map(plugin.getMineRegistry()::get).flatMap(Optional::stream)
                .filter(this::mayWarp).filter(mine -> plugin.getResetter().problems(mine).isEmpty()).toList();
    }

    @Override
    protected ItemStack icon(Mine mine) {
        return Icons.item(MineMenus.icon(mine.definition()), Icons.WARP_MINE, player,
                MineMenus.displayName(mine, player), Math.round(mine.state().remainingPercent()),
                MineMenus.nextReset(plugin, mine, player));
    }

    @Override
    protected @Nullable Click click(Mine mine) {
        return type -> {
            player.closeInventory();
            // Deleted, renamed or no longer allowed while the menu was open
            if (plugin.getMineRegistry().get(mine.name()).orElse(null) != mine || !mayWarp(mine))
                Message.WARP_FAILED.send(player, MineMenus.displayName(mine, player));
            else
                warp(plugin, player, mine);
        };
    }
}
