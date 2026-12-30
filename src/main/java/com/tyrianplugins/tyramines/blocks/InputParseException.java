package com.tyrianplugins.tyramines.blocks;

/** Text that isn't a block, pattern or mask; the message says why. */
public class InputParseException extends Exception {

    public InputParseException(String message) {
        super(message);
    }
}
