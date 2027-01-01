package com.qa_training_app.utils;

import com.microsoft.playwright.Locator;

import java.awt.Color;

/** Maps an element's computed colour to the colour names used in the SRS. */
public final class Colours {

    // Falls back to the text colour when the background is transparent
    private static final String READ_COLOUR = "e => { const s = getComputedStyle(e);"
            + " return s.backgroundColor === 'rgba(0, 0, 0, 0)' ? s.color : s.backgroundColor; }";

    private Colours() {
    }

    public static String nameOf(Locator element) {
        String css = (String) element.evaluate(READ_COLOUR);
        String[] rgb = css.replaceAll("[^0-9,]", "").split(",");
        float[] hsb = Color.RGBtoHSB(Integer.parseInt(rgb[0]), Integer.parseInt(rgb[1]),
                Integer.parseInt(rgb[2]), null);
        float hue = hsb[0] * 360; // degrees

        if (hsb[1] < 0.1) {
            return "grey";
        }
        if (hue < 15 || hue >= 340) {
            return "red";
        }
        if (hue < 50) {
            return "orange";
        }
        if (hue >= 80 && hue < 170) {
            return "green";
        }
        return "another colour: " + css;
    }
}
