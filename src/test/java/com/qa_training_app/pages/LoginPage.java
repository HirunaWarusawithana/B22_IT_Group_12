package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.net.URI;

/** The Client login page. */
public class LoginPage {

    private static final String PATH = "/client/login";

    private final Page page;
    private final Locator header;

    public LoginPage(Page page) {
        this.page = page;
        header = page.locator("nav, header").first();
    }

    /** Waits for the login page, then returns the path of the page that is really open. */
    public String getCurrentPath() {
        try {
            page.waitForURL("**" + PATH + "*");
        } catch (TimeoutError e) {
            // The step compares the path and reports the difference
        }
        return URI.create(page.url()).getPath();
    }

    /** Waits for the message. Returns false if it never appears. */
    public boolean showsMessage(String text) {
        try {
            page.getByText(text).first().waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    public boolean headerShows(String linkText) {
        return header.getByText(linkText, new Locator.GetByTextOptions().setExact(true))
                .first().isVisible();
    }
}
