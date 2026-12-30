package com.tyrianplugins.tyramines.command;

import org.bukkit.permissions.Permissible;

/**
 * Permissions for what can run console commands: editing rules, and blocks with NBT ({@code command_block{...}},
 * signs with click events). They are outside {@code tyramines.*} on purpose, also for permission plugins that grant
 * everything starting with {@code tyramines.} for {@code tyramines.*}: a helper given {@code tyramines.*} to manage
 * mines must not get console access with it.
 */
public final class AdminPermission {

    /** Editing rules in the GUI; {@code tyramines-admin.rules.<mine>} for one mine. */
    public static final String RULES = "tyramines-admin.rules";
    /** Blocks and patterns with NBT in {@code /tmines set}, {@code /tmines pattern} and the GUI. */
    public static final String NBT = "tyramines-admin.nbt";

    private AdminPermission() {
    }

    /** Whether {@code who} may use this block or pattern input. */
    public static boolean allowsBlock(Permissible who, String input) {
        return input.indexOf('{') < 0 || who.hasPermission(NBT);
    }
}
