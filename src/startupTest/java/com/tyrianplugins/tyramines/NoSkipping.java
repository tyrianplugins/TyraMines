package com.tyrianplugins.tyramines;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.opentest4j.TestAbortedException;

/** The simulation skips a test that needs something it lacks. A skipped test proves nothing, so it fails instead. */
public final class NoSkipping implements TestExecutionExceptionHandler {

    @Override
    public void handleTestExecutionException(ExtensionContext context, Throwable thrown) throws Throwable {
        throw thrown instanceof TestAbortedException ? new AssertionError("Not simulated", thrown) : thrown;
    }
}
