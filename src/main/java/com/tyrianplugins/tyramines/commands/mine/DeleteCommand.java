package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.utils.undo.UndoManager;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;

/** {@code /tmines delete <mine>}: deletes the mine file (undoable with {@code /tmines undo}). */
public class DeleteCommand extends SubCommand {

    public DeleteCommand(TyraMines plugin) {
        super(plugin, "delete", Message.DELETE_USAGE, Message.DELETE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(singleMine().executes(ctx -> {
            Mine mine = mine(ctx);
            try {
                registry().delete(mine);
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not delete mine " + mine.name(), e);
                throw fail(sender(ctx), Message.DELETE_FAILED, mine.name());
            }
            UndoManager.record(sender(ctx), Map.of(mine.name(), mine.definition()), "/" + ctx.getInput());
            Message.DELETE_SUCCESS.send(sender(ctx), mine.name());
            return Command.SINGLE_SUCCESS;
        }));
    }
}
