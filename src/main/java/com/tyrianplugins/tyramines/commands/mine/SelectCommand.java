package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import com.tyrianplugins.tyramines.blocks.CuboidRegion;
import com.tyrianplugins.tyramines.blocks.Region;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.entity.Player;

/**
 * {@code /tmines select <mine[:region]>}: makes a region the player's selection (without a region, the mine's
 * first), to change it and {@code /tmines redefine} it, or to build around it.
 */
public class SelectCommand extends SubCommand {

    public SelectCommand(TyraMines plugin) {
        super(plugin, "select", Message.SELECT_USAGE, Message.SELECT_DESCRIPTION, "sel");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument(TARGET, new MineTargetArgument(registry(), this, MineTargetArgument.Kind.REGION, false))
                .executes(ctx -> {
                    Player player = player(ctx);
                    return forEachTarget(ctx, (sender, mine, target) -> {
                        MineDefinition definition = mine.definition();
                        String name = target.second() != null ? target.second()
                                : definition.regions().keySet().iterator().next();
                        RegionDefinition region = definition.regions().get(name);
                        if (region == null)
                            throw fail(sender, Message.INVALID_TARGET, target.raw());
                        CompiledMine compiled;
                        try {
                            compiled = plugin.getResetter().compile(mine);
                        } catch (CompiledMine.CompileException e) {
                            throw fail(sender, Message.SELECT_FAILED, mine.name(), String.join("; ", e.problems()));
                        }
                        Region shape = compiled.regions().get(name).region();
                        CuboidRegion box = new CuboidRegion(shape.getMinimumPoint(), shape.getMaximumPoint());
                        WorldEditSupport worldEdit = WorldEditSupport.get();
                        // The wand only knows boxes: other shapes stay what they are with WorldEdit
                        boolean exact = region instanceof RegionDefinition.Cuboid;
                        if (worldEdit != null && !(region instanceof RegionDefinition.Schematic)) {
                            plugin.getSelections().clear(player);
                            worldEdit.select(player, region);
                            exact = true;
                        } else {
                            plugin.getSelections().select(player, compiled.regions().get(name).world(), box);
                        }
                        if (!exact)
                            Message.SELECT_BOX.send(sender, mine.name(), name);
                        else if (region instanceof RegionDefinition.Ellipsoid sphere && sphere.cut())
                            Message.SELECT_CUT.send(sender, mine.name(), name, String.valueOf(sphere.lowestY()),
                                    String.valueOf(sphere.highestY()));
                        else
                            Message.SELECT_SUCCESS.send(sender, mine.name(), name);
                        return definition;
                    });
                }));
    }
}
