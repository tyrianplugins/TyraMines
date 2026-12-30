package com.tyrianplugins.tyramines.api.rules;

/**
 * An action for rules, like {@code - myaction{amount=5} @trigger}. Register it with
 * {@link com.tyrianplugins.tyramines.api.TyraMinesApi#registerAction}.
 */
@FunctionalInterface
public interface RuleAction {

    /** Runs once per target ({@link RuleCall#target()}). */
    void run(RuleCall call);

    /**
     * Checks the arguments when a mine is loaded, so mistakes show up front.
     *
     * @throws IllegalArgumentException with a short message
     */
    default void validate(RuleArguments args) {
    }
}
