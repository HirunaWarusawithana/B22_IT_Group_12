package com.qa_training_app.utils;

import java.util.Objects;

/** Our own assertions, because built-in assertions are not allowed. */
public final class Check {

    private Check() {
    }

    public static void areEqual(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
