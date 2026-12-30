package com.tyrianplugins.tyramines.gui;

import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.lang.Lang;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.BlocksLeft;
import com.tyrianplugins.tyramines.model.ResetConditions;
import com.tyrianplugins.tyramines.runtime.Mine;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

/**
 * When a mine resets: the timer and the blocks left. Left click types a value, right click turns it off,
 * shift click steps it up or down. Runs {@code /tmines timer} and {@code /tmines remaining}.
 */
public final class ResetConditionsMenu extends Menu {

    private final String name;

    public ResetConditionsMenu(TyraMines plugin, Player player, Menu parent, String name) {
        super(plugin, player, parent);
        this.name = name;
    }

    @Override
    protected Component title() {
        return Message.GUI_TITLE_RESET_CONDITIONS.component(player, name);
    }

    @Override
    protected int rows() {
        return 4;
    }

    @Override
    protected void draw() {
        Optional<Mine> found = plugin.getMineRegistry().get(name);
        if (found.isEmpty()) {
            Bukkit.getScheduler().runTask(plugin, () -> new MineListMenu(plugin, player).open());
            return;
        }
        ResetConditions reset = found.get().definition().reset();
        long timer = reset.timer() == null ? 0 : reset.timer().toSeconds();
        set(11, Icons.item(Material.CLOCK, Icons.MINE_TIMER, player, timer(player, reset)), type -> {
            switch (type) {
                case RIGHT -> command("timer", name, "timer " + name + " off");
                case SHIFT_LEFT -> setTimer(timer + 60);
                case SHIFT_RIGHT -> setTimer(timer - 60);
                case LEFT -> {
                    if (allowed("timer", name))
                        ask(Message.GUI_PROMPT_TIMER, answer -> command("timer", name, "timer " + name + " " + answer));
                }
                default -> {
                }
            }
            refresh();
        });
        BlocksLeft remaining = reset.remaining();
        set(15, Icons.item(Material.STONE_PICKAXE, Icons.MINE_REMAINING, player, remaining(player, reset)), type -> {
            switch (type) {
                case RIGHT -> command("remaining", name, "remaining " + name + " off");
                case SHIFT_LEFT -> stepRemaining(remaining, 1);
                case SHIFT_RIGHT -> stepRemaining(remaining, -1);
                case LEFT -> {
                    if (allowed("remaining", name))
                        ask(Message.GUI_PROMPT_REMAINING, answer -> command("remaining", name,
                                "remaining " + name + " " + answer.trim()));
                }
                default -> {
                }
            }
            refresh();
        });

        // Ready-made times (timer-choices in config.yml), in the middle of the row
        List<Duration> choices = plugin.getTimerChoices();
        for (int i = 0; i < choices.size(); i++) {
            Duration choice = choices.get(i);
            set(18 + (9 - choices.size()) / 2 + i, Icons.glow(Icons.item(Material.CLOCK, Icons.TIMER_CHOICE, player,
                    Lang.get().time(choice.toSeconds(), "short", player)), choice.equals(reset.timer())), type -> {
                setTimer(choice.toSeconds());
                refresh();
            });
        }
    }

    private void setTimer(long seconds) {
        command("timer", name, "timer " + name + " " + (seconds <= 0 ? "off" : seconds + "s"));
    }

    /** One step more or less: 5% for a percent, 10 blocks for a number; less than 0 turns it off. */
    private void stepRemaining(@Nullable BlocksLeft current, int direction) {
        if (current == null) {
            if (direction > 0)
                command("remaining", name, "remaining " + name + " 5%");
            return;
        }
        double next = current.amount() + direction * (current.percent() ? 5 : 10);
        if (current.percent())
            next = Math.min(95, next);
        next = Math.max(0, next);
        String value = current.amount() == 0 && direction < 0 ? "off"
                : (current.percent() ? BlocksLeft.percent(next) : BlocksLeft.blocks((long) next)).toString();
        command("remaining", name, "remaining " + name + " " + value);
    }

    static Object timer(Player player, ResetConditions reset) {
        return reset.timer() == null ? Message.GUI_OFF.component(player)
                : Lang.get().time(reset.timer().toSeconds(), "short", player);
    }

    static Object remaining(Player player, ResetConditions reset) {
        return reset.remaining() == null ? Message.GUI_OFF.component(player) : reset.remaining().toString();
    }
}
