package com.tyrianplugins.tyramines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.ChatLayout;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.runtime.MiningStats;
import org.bukkit.command.CommandSender;

import java.util.List;

/** {@code /tmines top [mine]}: the players who mined the most blocks, everywhere or in one mine. */
public class TopCommand extends SubCommand {

    private static final int SIZE = 10;

    public TopCommand(TyraMines plugin) {
        super(plugin, "top", Message.TOP_USAGE, Message.TOP_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(this::show).then(argument("mine", StringArgumentType.word())
                .suggests((ctx, b) -> {
                    String typed = b.getRemainingLowerCase();
                    registry().fileNames().stream().filter(n -> n.startsWith(typed)).forEach(b::suggest);
                    return b.buildFuture();
                })
                .executes(this::show));
    }

    private int show(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSender sender = sender(ctx);
        String mine = null;
        try {
            String typed = StringArgumentType.getString(ctx, "mine");
            mine = registry().get(typed).map(Mine::name).orElse(null);
            if (mine == null)
                throw fail(sender, Message.MINE_NOT_EXISTS);
        } catch (IllegalArgumentException e) {
            // no mine: every mine
        }
        MiningStats stats = plugin.getStats();
        List<MiningStats.Entry> top = stats.top(mine, SIZE, System.currentTimeMillis());
        if (top.isEmpty()) {
            Message.TOP_EMPTY.send(sender);
            return Command.SINGLE_SUCCESS;
        }
        ChatLayout.header(sender, mine == null ? Message.TOP_HEADER.component(sender)
                : Message.TOP_HEADER_MINE.component(sender, mine));
        for (int i = 0; i < top.size(); i++)
            Message.TOP_ENTRY.send(sender, i + 1, top.get(i).name(), top.get(i).blocks());
        ChatLayout.footer(sender);
        return Command.SINGLE_SUCCESS;
    }
}
