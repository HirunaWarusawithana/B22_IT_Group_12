package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The menu on the left side of every Admin page. */
public class NavigationMenu {

    private final Locator salesLink;

    public NavigationMenu(Page page) {
        salesLink = page.locator("#admin-menu a[href='/admin/sales']");
    }

    public void clickSales() {
        salesLink.click();
    }
}
