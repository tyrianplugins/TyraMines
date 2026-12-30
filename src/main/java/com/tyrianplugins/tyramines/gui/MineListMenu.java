package com.tyrianplugins.tyramines.gui;

import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.runtime.Mine;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** {@code /tmines gui}: every mine, with blocks left and the next reset; broken mine files at the end. */
public final class MineListMenu extends PagedMenu<String> {

    public MineListMenu(TyraMines plugin, Player player) {
        super(plugin, player, null);
    }

    @Override
    protected Component title() {
        return Message.GUI_TITLE_LIST.component(player);
    }

    @Override
    protected boolean live() {
        return true;
    }

    @Override
    protected List<String> entries() {
        return plugin.getMineRegistry().newestFirst();
    }

    @Override
    protected void draw() {
        super.draw();
        if (!player.hasPermission("tyramines.quick"))
            return;
        // Left click: a finished mine from the first preset. Right click: an empty one
        set(bar() + ADD, Icons.item(Material.EMERALD, Icons.LIST_MINE_ADD, player), type -> {
            String how = type.isRightClick() ? "create" : "quick";
            if (!hasSelection()) {
                player.closeInventory();
                command("wand", "", "wand"); // tells how to select; back here with /tmines gui
                return;
            }
            askThen(Message.GUI_PROMPT_NEW_MINE, name -> {
                if (command(how, name, how + " " + name) && plugin.getMineRegistry().get(name).isPresent())
                    new MineMenu(plugin, player, this, name).open();
            });
        });
    }

    private boolean hasSelection() {
        try {
            return plugin.getSelections().get(player) != null;
        } catch (IllegalArgumentException e) {
            return true; // the command says what's wrong with it
        }
    }

    @Override
    protected ItemStack icon(String name) {
        Mine mine = plugin.getMineRegistry().get(name).orElse(null);
        if (mine == null)
            return Icons.item(Material.BARRIER, Icons.LIST_MINE_BROKEN, player, name);
        List<String> problems = plugin.getResetter().problems(mine);
        if (!problems.isEmpty()) {
            return Icons.item(Material.RED_STAINED_GLASS, Icons.LIST_MINE_SUSPENDED, player, name,
                    MineMenus.displayName(mine, player), problems.size());
        }
        return Icons.item(MineMenus.icon(mine.definition()), Icons.LIST_MINE, player, name,
                MineMenus.displayName(mine, player), Math.round(mine.state().remainingPercent()),
                MineMenus.nextReset(plugin, mine));
    }

    @Override
    protected @Nullable Click click(String name) {
        if (plugin.getMineRegistry().get(name).isEmpty())
            return null;
        return type -> new MineMenu(plugin, player, this, name).open();
    }
}
