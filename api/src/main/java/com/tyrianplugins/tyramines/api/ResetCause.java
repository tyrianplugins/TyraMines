package com.tyrianplugins.tyramines.api;

/** Why a mine resets. Available to rules as {@code <reset.cause>} (lower case). */
public enum ResetCause {
    /** The mine's reset timer ran out. */
    TIMER,
    /** The blocks left reached {@code reset.remaining}. */
    REMAINING,
    /** {@code /tmines reset}, also from the menu. */
    COMMAND,
    /** Another plugin, through {@link TyraMine#reset()}. */
    PLUGIN,
    /** A rule's {@code reset} action. */
    RULE
}
