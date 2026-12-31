package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The green header at the top of every Client App page. */
public class ClientHeader {

    private final Page page;
    private final Locator username;
    private final Locator myPurchases;
    private final Locator logout;
    private final Locator login;
    private final Locator register;

    public ClientHeader(Page page) {
        this.page = page;
        username = page.getByTestId("header-username");
        myPurchases = page.getByTestId("header-my-purchases");
        logout = page.getByTestId("header-logout");
        login = page.getByTestId("header-login");
        register = page.getByTestId("header-register");
    }

    public void openPlants() {
        page.navigate("/client/plants");
    }

    public void clickMyPurchases() {
        myPurchases.click();
    }

    /** Logs out and waits until the header shows Login again. */
    public void logOut() {
        logout.click();
        login.waitFor();
    }

    /** The page draws the header after it has checked the login, so wait for it. */
    public String getUsername() {
        username.waitFor();
        return username.innerText().trim();
    }

    public boolean showsMyPurchasesAndLogout() {
        return myPurchases.isVisible() && logout.isVisible();
    }

    public boolean showsLoginOrRegister() {
        return login.isVisible() || register.isVisible();
    }

    public boolean highlightsMyPurchases() {
        return "page".equals(myPurchases.getAttribute("aria-current"));
    }
}