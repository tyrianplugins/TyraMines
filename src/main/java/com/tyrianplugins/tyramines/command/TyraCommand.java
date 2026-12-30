package com.tyrianplugins.tyramines.command;

import com.tyrianplugins.tyramines.commands.mine.WarpCommand;
import com.tyrianplugins.tyramines.commands.mine.PauseCommand;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.commands.generic.ConfirmCommand;
import com.tyrianplugins.tyramines.commands.generic.HelpCommand;
import com.tyrianplugins.tyramines.commands.generic.ItemCommand;
import com.tyrianplugins.tyramines.commands.generic.VarCommand;
import com.tyrianplugins.tyramines.commands.generic.ListCommand;
import com.tyrianplugins.tyramines.commands.generic.StatsCommand;
import com.tyrianplugins.tyramines.commands.generic.TopCommand;
import com.tyrianplugins.tyramines.commands.generic.RedoCommand;
import com.tyrianplugins.tyramines.commands.generic.ReloadCommand;
import com.tyrianplugins.tyramines.commands.generic.UndoCommand;
import com.tyrianplugins.tyramines.commands.generic.VersionCommand;
import com.tyrianplugins.tyramines.commands.mine.*;

import java.util.List;

/**
 * The {@code /tyramines} (alias {@code /tmines}) root command. Register new subcommands in the list below.
 */
public final class TyraCommand {

    private static final List<String> ALIASES = List.of("tmines", "cm");

    private final HelpCommand help;
    private final SubCommand warp;
    private final List<SubCommand> subCommands;

    public TyraCommand(TyraMines plugin) {
        this.help = new HelpCommand(plugin, this);
        SubCommand.onIncomplete(help::showCommand);
        this.warp = new WarpCommand(plugin);
        this.subCommands = List.of(
                help,
                new ListCommand(plugin),
                new StatsCommand(plugin),
                new TopCommand(plugin),
                new InfoCommand(plugin),
                new WandCommand(plugin),
                new QuickCommand(plugin),
                new CreateCommand(plugin),
                new DeleteCommand(plugin),
                new RenameCommand(plugin),
                new DisplayNameCommand(plugin),
                new RedefineCommand(plugin),
                new CopyCommand(plugin),
                new SelectCommand(plugin),
                new HologramCommand(plugin),
                new ShowCommand(plugin),
                new RegionCommand(plugin),
                new VariantCommand(plugin),
                new PatternCommand(plugin),
                new SetCommand(plugin),
                new UnsetCommand(plugin),
                new ResetCommand(plugin),
                new TeleportCommand(plugin),
                warp,
                new TimerCommand(plugin),
                new RemainingCommand(plugin),
                PauseCommand.pause(plugin),
                PauseCommand.resume(plugin),
                new WorldGuardCommand(plugin),
                new GuiCommand(plugin),
                new ReloadCommand(plugin),
                new VersionCommand(plugin),
                new ItemCommand(plugin),
                new VarCommand(plugin),
                new ConfirmCommand(plugin),
                new UndoCommand(plugin),
                new RedoCommand(plugin));
    }

    public void register(Commands registrar) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("tyramines")
                .executes(ctx -> {
                    help.show(ctx.getSource().getSender());
                    return Command.SINGLE_SUCCESS;
                });
        subCommands.forEach(sub -> sub.createNodes().forEach(root::then));
        registrar.register(root.build(), "TyraMines command", ALIASES);
        // For players: /mines is /tmines warp
        registrar.register(warp.createNode("mines"), "The mines you can go to");
    }

    public List<SubCommand> getSubCommands() {
        return subCommands;
    }
}
