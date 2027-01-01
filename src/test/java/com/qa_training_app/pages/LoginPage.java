package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.net.URI;

/** Page object for the Client login page ({@code /client/login}). */
public class LoginPage {

    private static final String PATH = "/client/login";

    private final Page page;
    private final Locator header;

    public LoginPage(Page page) {
        this.page = page;
        header = page.locator("nav, header").first();
    }

    /**
     * Waits for the redirect to the login page.
     *
     * @return the path of the current page, even if the redirect did not happen
     */
    public String getCurrentPath() {
        try {
            page.waitForURL("**" + PATH + "*");
        } catch (TimeoutError e) {
            // The caller compares the returned path
        }
        return URI.create(page.url()).getPath();
    }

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
