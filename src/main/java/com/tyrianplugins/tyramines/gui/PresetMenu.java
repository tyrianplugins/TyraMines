package com.tyrianplugins.tyramines.gui;

import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.BlockEntry;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.Preset;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** The presets of {@code presets.yml}: a click makes a mine with it from the selection. */
public final class PresetMenu extends PagedMenu<Preset> {

    private final RegionDefinition selection;
    private final List<Preset> presets;

    PresetMenu(TyraMines plugin, Player player, MineListMenu parent, RegionDefinition selection,
            Collection<Preset> presets) {
        super(plugin, player, parent);
        this.selection = selection;
        this.presets = List.copyOf(presets);
    }

    @Override
    protected Component title() {
        return Message.GUI_TITLE_PRESETS.component(player);
    }

    @Override
    protected boolean remembered() {
        return false; // the selection and the file may be different later
    }

    @Override
    protected List<Preset> entries() {
        return presets;
    }

    @Override
    protected ItemStack icon(Preset preset) {
        MineDefinition mine = preset.toMine(preset.name(), selection);
        double total = preset.blocks().stream().mapToDouble(BlockEntry::weight).sum();
        String blocks = preset.blocks().stream().map(entry -> entry.block().replace("minecraft:", "") + " "
                + percent(entry.weight() / total)).collect(Collectors.joining(", "));
        return Icons.item(MineMenus.icon(mine), Icons.PRESET, player, preset.name(), blocks,
                ResetConditionsMenu.timer(player, preset.reset()),
                ResetConditionsMenu.remaining(player, preset.reset()));
    }

    private static String percent(double share) {
        double percent = share * 100;
        return percent >= 1 ? Math.round(percent) + "%" : String.format(Locale.ROOT, "%.2g%%", percent);
    }

    @Override
    protected @Nullable Click click(Preset preset) {
        return type -> askThen(Message.GUI_PROMPT_NEW_MINE, name -> {
            if (command("quick", name, "quick " + name + " " + preset.name())
                    && plugin.getMineRegistry().get(name).isPresent())
                new MineMenu(plugin, player, parent, name).open();
        });
    }
}
