package com.tyrianplugins.tyramines.model.yaml;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** {@code timer-choices} of {@code config.yml}: the reset times offered in the menu and the tab completion. */
public final class TimerChoices {

    /** As many as fit in a row of the menu. */
    public static final int MAX = 9;

    private TimerChoices() {
    }

    /**
     * @param problems gets what's wrong with the list; the rest of it still works
     * @return the times in the list's order; a plain number is minutes
     */
    public static List<Duration> read(List<?> list, List<String> problems) {
        List<Duration> choices = new ArrayList<>();
        for (Object value : list) {
            String text = String.valueOf(value).trim();
            Optional<Duration> time = Durations.parse(text.matches("\\d+") ? text + "m" : text);
            if (time.isEmpty() || time.get().isZero())
                problems.add("timer-choices: '" + text + "' isn't a time like 30s, 5m or 1h30m");
            else if (!choices.contains(time.get()))
                choices.add(time.get());
        }
        if (choices.size() > MAX) {
            problems.add("timer-choices: only the first " + MAX + " are used");
            return List.copyOf(choices.subList(0, MAX));
        }
        return List.copyOf(choices);
    }
}
