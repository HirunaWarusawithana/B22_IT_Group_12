package com.qa_training_app.utils;

import com.qa_training_app.config.Config;

import java.util.function.BooleanSupplier;

/** Our own wait. It looks again and again until the condition is true, and gives up after the timeout. */
public final class Wait {

    private static final int PAUSE_BETWEEN_LOOKS = 100;

    private Wait() {
    }

    public static void until(BooleanSupplier condition, String what) {
        until(condition, what, Config.timeoutSeconds() * 1000);
    }

    public static void until(BooleanSupplier condition, String what, int timeout) {
        long end = System.currentTimeMillis() + timeout;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) {
                throw new AssertionError("Waited " + timeout + " ms for " + what + ", but it did not happen");
            }
            pause();
        }
    }

    private static void pause() {
        try {
            Thread.sleep(PAUSE_BETWEEN_LOOKS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("The wait was interrupted", e);
        }
    }
}
