package com.qa_training_app.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/** The navigation panel on the left of every Admin App page. */
public class AdminMenu {

    private final Page page;

    public AdminMenu(Page page) {
        this.page = page;
    }

    public void openPlants() {
        page.locator("#admin-menu")
                .getByRole(AriaRole.LINK, new com.microsoft.playwright.Locator.GetByRoleOptions()
                        .setName("Plants").setExact(true))
                .click();
        page.waitForURL("**/admin/plants*");
    }
}