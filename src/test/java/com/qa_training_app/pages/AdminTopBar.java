package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The bar at the top of every Admin App page. */
public class AdminTopBar {

    private final Locator applicationName;

    public AdminTopBar(Page page) {
        applicationName = page.locator(".admin-topbar .navbar-brand");
    }

    public String applicationName() {
        return applicationName.innerText().trim();
    }
}
