package com.qa_training_app.utils;

import com.microsoft.playwright.Locator;

import java.util.regex.Pattern;

/** Button helpers shared by the plant pages. */
public final class Buttons {

    public static final Pattern BUY = Pattern.compile("^\\s*Buy");

    private Buttons() {
    }

    /**
     * Covers links styled as buttons, which are disabled by a class or ARIA attribute.
     *
     * @return "enabled" or "disabled"
     */
    public static String stateOf(Locator button) {
        Object disabled = button.evaluate("e => e.disabled === true"
                + " || e.getAttribute('aria-disabled') === 'true' || e.classList.contains('disabled')");
        return Boolean.TRUE.equals(disabled) ? "disabled" : "enabled";
    }
}
