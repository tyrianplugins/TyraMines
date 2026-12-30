package com.tyrianplugins.tyramines.skript;

import ch.njol.skript.lang.Condition;
import ch.njol.skript.lang.Expression;
import ch.njol.skript.lang.SkriptParser;
import ch.njol.util.Kleenean;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import org.bukkit.Location;
import org.bukkit.event.Event;
import org.jetbrains.annotations.Nullable;

/** {@code player's location is in mine "diamonds"}: inside any region of the mine. */
public final class CondInMine extends Condition {

    private Expression<Location> locations;
    private Expression<String> mine;

    @Override
    @SuppressWarnings("unchecked")
    public boolean init(Expression<?>[] exprs, int matchedPattern, Kleenean isDelayed,
            SkriptParser.ParseResult parseResult) {
        locations = (Expression<Location>) exprs[0];
        mine = (Expression<String>) exprs[1];
        setNegated(matchedPattern == 1);
        return true;
    }

    @Override
    public boolean check(Event event) {
        String name = mine.getSingle(event);
        Mine found = name == null ? null : TyraMines.getInstance().getMineRegistry().get(name).orElse(null);
        CompiledMine compiled;
        try {
            compiled = found == null ? null : TyraMines.getInstance().getResetter().compile(found);
        } catch (CompiledMine.CompileException e) {
            compiled = null;
        }
        if (compiled == null)
            return isNegated();
        CompiledMine finalCompiled = compiled;
        return locations.check(event, finalCompiled::contains, isNegated());
    }

    @Override
    public String toString(@Nullable Event event, boolean debug) {
        return locations.toString(event, debug) + (isNegated() ? " is not" : " is") + " in mine "
                + mine.toString(event, debug);
    }
}
