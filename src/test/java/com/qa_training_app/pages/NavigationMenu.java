package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The menu on the left side of every Admin page. */
public class NavigationMenu {

    private final Locator salesLink;
    private final Locator plantsLink;

    public NavigationMenu(Page page) {
        salesLink = page.locator("#admin-menu a[href='/admin/sales']");
        plantsLink = page.locator("#admin-menu a[href='/admin/plants']");
    }

    public void clickSales() {
        salesLink.click();
    }

    public void clickPlants() {
        plantsLink.click();
    }
}
