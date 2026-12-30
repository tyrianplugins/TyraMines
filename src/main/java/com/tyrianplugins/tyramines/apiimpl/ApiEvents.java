package com.tyrianplugins.tyramines.apiimpl;

import com.tyrianplugins.tyramines.api.event.TyraMineChangeEvent;
import com.tyrianplugins.tyramines.api.event.TyraMineCreateEvent;
import com.tyrianplugins.tyramines.api.event.TyraMineDeleteEvent;
import com.tyrianplugins.tyramines.api.event.TyraMineRenameEvent;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.runtime.MineRegistry;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.plugin.Plugin;

/** Tells other plugins about created, changed, renamed and deleted mines (on the main thread). */
public final class ApiEvents implements MineRegistry.ChangeListener {

    private final Plugin plugin;

    public ApiEvents(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void created(Mine mine) {
        call(new TyraMineCreateEvent(MineView.of(mine)));
    }

    @Override
    public void changed(Mine mine, MineDefinition before) {
        call(new TyraMineChangeEvent(MineView.of(mine)));
    }

    @Override
    public void renamed(Mine mine, MineDefinition before) {
        call(new TyraMineRenameEvent(MineView.of(mine), before.name()));
    }

    @Override
    public void deleted(MineDefinition definition) {
        call(new TyraMineDeleteEvent(definition.name()));
    }

    private void call(Event event) {
        if (Bukkit.isPrimaryThread())
            event.callEvent();
        else if (plugin.isEnabled())
            Bukkit.getScheduler().runTask(plugin, event::callEvent);
    }
}
