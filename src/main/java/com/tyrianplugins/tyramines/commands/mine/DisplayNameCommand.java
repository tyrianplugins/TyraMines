package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument.Kind;
import com.tyrianplugins.tyramines.command.target.CommandTarget;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.lang.Lang;

/** {@code /tmines displayname <mine> <display name...>} */
public class DisplayNameCommand extends SubCommand {

    public DisplayNameCommand(TyraMines plugin) {
        super(plugin, "displayname", Message.DISPLAYNAME_USAGE, Message.DISPLAYNAME_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE).then(argument("name", StringArgumentType.greedyString()).suggests((ctx, builder) -> {
            // The current display name, to fix a small mistake without typing it all again
            CommandTarget target = typedTarget(ctx);
            if (target != null && !target.isGlobal())
                registry().get(target.mine()).ifPresent(mine -> suggestCurrent(builder, mine.definition().displayName()));
            return builder.buildFuture();
        }).executes(ctx -> {
            String displayName = StringArgumentType.getString(ctx, "name");
            return forEachTarget(ctx, (sender, mine, target) -> {
                Message.DISPLAYNAME_SUCCESS.send(sender, mine.name(), Lang.get().parseName(displayName, sender));
                return mine.definition().withDisplayName(displayName);
            });
        })));
    }
}
