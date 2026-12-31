package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.AriaRole;
import com.qa_training_app.utils.Buttons;
import com.qa_training_app.utils.Colours;

import java.util.regex.Pattern;

/** The Plant Details page. */
public class PlantDetailsPage {

    private static final String PATH = "/client/plants/";
    private static final Pattern ANY_BADGE = Pattern.compile("^\\s*(Out of Stock|Only \\d+ left|In Stock)\\s*$");

    private final Page page;

    public PlantDetailsPage(Page page) {
        this.page = page;
    }

    public void open(String plantId) {
        page.navigate(PATH + plantId);
    }

    /** Waits for the plant's name in the heading. Returns false if it never appears. */
    public boolean showsPlant(String plantName) {
        return appears(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName(plantName).setExact(true)));
    }

    /** Waits for a message. Returns false if it never appears. */
    public boolean showsMessage(String text) {
        return appears(page.getByText(text));
    }

    /** True if the page shows a stock badge or a Buy button. */
    public boolean showsPlantDetails() {
        return page.getByText(ANY_BADGE).count() > 0 || buyButton().count() > 0;
    }

    /** True if the page has a badge with exactly this text. */
    public boolean showsBadge(String badgeText) {
        return badge(badgeText).count() > 0;
    }

    public String getBadgeColour(String badgeText) {
        return Colours.nameOf(badge(badgeText).first());
    }

    /** Returns "enabled" or "disabled". */
    public String getBuyButtonState() {
        return Buttons.stateOf(buyButton());
    }

    private boolean appears(Locator element) {
        try {
            element.first().waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    private Locator badge(String badgeText) {
        return page.getByText(badgeText, new Page.GetByTextOptions().setExact(true));
    }

    private Locator buyButton() {
        return page.locator("button, a")
                .filter(new Locator.FilterOptions().setHasText(Buttons.BUY));
    }
}
