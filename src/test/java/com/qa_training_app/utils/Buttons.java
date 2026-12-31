package com.qa_training_app.utils;

import com.microsoft.playwright.Locator;

import java.util.regex.Pattern;

/** Things that several pages need to know about buttons. */
public final class Buttons {

    /** The text of a Buy button. */
    public static final Pattern BUY = Pattern.compile("^\\s*Buy");

    private Buttons() {
    }

    /** Returns "enabled" or "disabled". */
    public static String stateOf(Locator button) {
        Object disabled = button.evaluate("e => e.disabled === true"
                + " || e.getAttribute('aria-disabled') === 'true' || e.classList.contains('disabled')");
        return Boolean.TRUE.equals(disabled) ? "disabled" : "enabled";
    }
}
