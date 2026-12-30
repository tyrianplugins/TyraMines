package com.tyrianplugins.tyramines.api.rules;

import java.util.List;

/**
 * A targeter for rules, like {@code - message{m=Hi} @myteam}. Register it with
 * {@link com.tyrianplugins.tyramines.api.TyraMinesApi#registerTargeter}.
 */
@FunctionalInterface
public interface RuleTargeter {

    /** The targets; {@link RuleCall#target()} is the trigger here. */
    List<RuleTarget> targets(RuleCall call);

    /** @throws IllegalArgumentException with a short message if the arguments are wrong (when a mine loads) */
    default void validate(RuleArguments args) {
    }
}
