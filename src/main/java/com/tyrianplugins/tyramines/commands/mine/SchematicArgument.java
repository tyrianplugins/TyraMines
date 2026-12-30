package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.CommandErrors;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** The way to {@link Schematics}, which can't even be loaded without WorldEdit. */
final class SchematicArgument {

    private SchematicArgument() {
    }

    static void suggest(TyraMines plugin, CommandSender sender, SuggestionsBuilder builder) {
        if (WorldEditSupport.get() != null)
            Schematics.suggest(plugin, sender, builder);
    }

    static RegionDefinition region(TyraMines plugin, Player player, String argument, String saveAs)
            throws CommandSyntaxException {
        if (WorldEditSupport.get() == null)
            throw CommandErrors.create(player, Message.CREATE_SCHEMATIC_NEEDS_WORLDEDIT);
        return Schematics.region(plugin, player, argument, saveAs);
    }
}
