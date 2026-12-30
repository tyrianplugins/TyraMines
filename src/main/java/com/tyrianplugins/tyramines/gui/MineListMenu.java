package com.tyrianplugins.tyramines.gui;

import java.util.logging.Level;
import java.io.IOException;
import com.tyrianplugins.tyramines.utils.Presets;
import com.tyrianplugins.tyramines.api.ResetCause;
import com.tyrianplugins.tyramines.model.yaml.PresetReader;
import com.tyrianplugins.tyramines.model.yaml.MineFormatException;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.command.SubCommand;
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
        List<Mine> resettable = resettable();
        if (player.hasPermission(SubCommand.ADMIN_PERMISSION) && !resettable.isEmpty()) {
            set(bar() + ROLL, Icons.item(Material.REDSTONE, Icons.LIST_RESET_ALL, player, resettable.size()),
                    type -> new ConfirmMenu(plugin, player, this, Icons.CONFIRM_RESET_ALL, resettable.size(), () -> {
                        List<Mine> mines = resettable(); // as they are now
                        mines.forEach(mine -> plugin.getResetter().reset(mine, ResetCause.COMMAND)
                                .exceptionally(e -> null)); // problems are logged by the resetter
                        Message.GUI_RESET_ALL.send(player, mines.size());
                        open();
                    }).open());
        }
        if (!player.hasPermission("tyramines.quick"))
            return;
        // Left click: a finished mine from a preset. Right click: an empty one
        set(bar() + ADD, Icons.item(Material.EMERALD, Icons.LIST_MINE_ADD, player), type -> {
            if (!hasSelection()) {
                player.closeInventory();
                command("wand", "", "wand"); // tells how to select; back here with /tmines gui
                return;
            }
            if (!type.isRightClick()) {
                pickPreset();
                return;
            }
            askThen(Message.GUI_PROMPT_NEW_MINE, name -> {
                if (command("create", name, "create " + name) && plugin.getMineRegistry().get(name).isPresent())
                    new MineMenu(plugin, player, this, name).open();
            });
        });
    }

    /** The mines "reset all" is for: working ones the player may reset. */
    private List<Mine> resettable() {
        return plugin.getMineRegistry().all().stream()
                .filter(mine -> player.hasPermission("tyramines.reset")
                        || player.hasPermission("tyramines.reset." + mine.name()))
                .filter(mine -> plugin.getResetter().problems(mine).isEmpty()).toList();
    }

    private void pickPreset() {
        RegionDefinition selection;
        try {
            selection = plugin.getSelections().get(player);
        } catch (IllegalArgumentException e) {
            Message.CREATE_UNSUPPORTED_SELECTION.send(player);
            return;
        }
        try {
            new PresetMenu(plugin, player, this, selection, Presets.load(plugin).values()).open();
        } catch (MineFormatException e) {
            Message.QUICK_PRESETS_BROKEN.send(player, String.join("; ", e.getProblems()));
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not read " + PresetReader.FILE, e);
            Message.QUICK_PRESETS_BROKEN.send(player, String.valueOf(e.getMessage()));
        }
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
                MineMenus.nextReset(plugin, mine, player));
    }

    @Override
    protected @Nullable Click click(String name) {
        if (plugin.getMineRegistry().get(name).isEmpty())
            return null;
        return type -> new MineMenu(plugin, player, this, name).open();
    }
}
