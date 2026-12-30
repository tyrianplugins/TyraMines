package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.gui.Menu;
import com.tyrianplugins.tyramines.gui.MineListMenu;
import com.tyrianplugins.tyramines.gui.MineMenu;
import com.tyrianplugins.tyramines.lang.Message;

/** {@code /tmines gui [mine]}: the menu the player was in last (else the mine list), or one mine's menu. */
public class GuiCommand extends SubCommand {

    public GuiCommand(TyraMines plugin) {
        super(plugin, "gui", Message.GUI_USAGE, Message.GUI_DESCRIPTION, "menu");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            if (!Menu.reopenLast(player(ctx)))
                new MineListMenu(plugin, player(ctx)).open();
            return Command.SINGLE_SUCCESS;
        }).then(singleMine().executes(ctx -> {
            new MineMenu(plugin, player(ctx), new MineListMenu(plugin, player(ctx)), mine(ctx).name()).open();
            return Command.SINGLE_SUCCESS;
        }));
    }
}
