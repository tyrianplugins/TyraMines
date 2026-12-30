package com.tyrianplugins.tyramines.api.rules;

/**
 * A condition for rules, in {@code if:} or inline ({@code - give{...} @trigger ?mycondition{level=5}}). Register it
 * with {@link com.tyrianplugins.tyramines.api.TyraMinesApi#registerCondition}.
 */
@FunctionalInterface
public interface RuleCondition {

    /** Whether it holds. {@link RuleCall#target()} is the action's target inline, the trigger in {@code if:}. */
    boolean test(RuleCall call);

    /** @throws IllegalArgumentException with a short message if the arguments are wrong (when a mine loads) */
    default void validate(RuleArguments args) {
    }
}
