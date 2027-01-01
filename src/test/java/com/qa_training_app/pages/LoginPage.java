package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/** Page object for the Client login page ({@code /client/login}). */
public class LoginPage {

    private static final String PATH = "/client/login";

    private final Page page;
    private final Locator header;
    private final Locator username;
    private final Locator password;
    private final Locator loginButton;

    public LoginPage(Page page) {
        this.page = page;
        header = page.locator("nav, header").first();
        username = page.getByTestId("login-username");
        password = page.getByTestId("login-password");
        loginButton = page.getByTestId("login-submit");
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

    public void open() {
        page.navigate(PATH);
    }

    /** Logs in and waits until the browser has left the login page. */
    public void logIn(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
        page.waitForURL(url -> !PATH.equals(URI.create(url).getPath()));
    }

    /** The page that opens after the login (the returnTo part of the address). Empty if there is none. */
    public String getReturnPage() {
        String query = URI.create(page.url()).getRawQuery();
        if (query == null || !query.startsWith("returnTo=")) {
            return "";
        }
        return URLDecoder.decode(query.substring("returnTo=".length()), StandardCharsets.UTF_8);
    }
}
