package me.catalysmrl.catamines.gui;

import me.catalysmrl.catamines.CataMines;
import me.catalysmrl.catamines.lang.Message;
import me.catalysmrl.catamines.runtime.Mine;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** {@code /cm gui}: every mine, with blocks left and the next reset; broken mine files at the end. */
public final class MineListMenu extends PagedMenu<String> {

    public MineListMenu(CataMines plugin, Player player) {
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
        if (!player.hasPermission("catamines.quick"))
            return;
        // Left click: a finished mine from the first preset. Right click: an empty one
        set(bar() + ADD, Icons.item(Material.EMERALD, Icons.LIST_MINE_ADD, player), type -> {
            String how = type.isRightClick() ? "create" : "quick";
            askThen(Message.GUI_PROMPT_NEW_MINE, name -> {
                if (command(how, name, how + " " + name) && plugin.getMineRegistry().get(name).isPresent())
                    new MineMenu(plugin, player, this, name).open();
            });
        });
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
