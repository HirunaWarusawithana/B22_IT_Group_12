package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The Admin App login page. Used only to sign in before the Admin UI tests. */
public class AdminLoginPage {

    private static final String PATH = "/admin/login";

    private final Page page;
    private final Locator username;
    private final Locator password;
    private final Locator loginButton;

    public AdminLoginPage(Page page) {
        this.page = page;
        username = page.getByTestId("login-username");
        password = page.getByTestId("login-password");
        loginButton = page.getByTestId("login-submit");
    }

    public void open() {
        page.navigate(PATH);
    }

    /** Signs in and waits until the Dashboard has opened. */
    public void logIn(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        loginButton.click();
        page.waitForURL("**/admin/dashboard*");
    }
}