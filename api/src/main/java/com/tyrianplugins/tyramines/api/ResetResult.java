package com.tyrianplugins.tyramines.api;

/** How a reset asked for with {@link TyraMine#reset()} ended. */
public enum ResetResult {
    /** The mine was reset and filled. */
    RESET,
    /** The mine was already resetting; nothing more happened. */
    ALREADY_RESETTING,
    /** A listener of {@link com.tyrianplugins.tyramines.api.event.TyraMineResetEvent} cancelled it. */
    CANCELLED
}
