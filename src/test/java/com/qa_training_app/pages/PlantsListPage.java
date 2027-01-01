package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.qa_training_app.utils.Wait;

/** The Plants list page of the Admin App. */
public class PlantsListPage {

    private static final String ADDRESS = "/admin/plants";

    private final Page page;
    private final Locator plantRows;
    private final Locator searchInput;
    private final Locator searchButton;

    public PlantsListPage(Page page) {
        this.page = page;
        plantRows = page.locator("#plants-body tr[data-id]");
        searchInput = page.locator("#search");
        searchButton = page.getByTestId("plant-search-button");
    }

    public void waitUntilOpen() {
        Wait.until(() -> plantRows.count() > 0 && page.url().endsWith(ADDRESS), "the Plants list page to open");
    }

    /** Searches for the plant, so that it is also found when it is not on the first page. */
    public void find(String plant) {
        searchInput.fill(plant);
        searchButton.click();
        Wait.until(() -> plantRows.count() == 1 && row(plant).count() == 1, "the row of " + plant);
    }

    public String quantity(String plant) {
        return row(plant).locator(".quantity-value").innerText();
    }

    public boolean hasLowBadge(String plant) {
        return row(plant).locator(".badge-low").isVisible();
    }

    private Locator row(String plant) {
        return plantRows.filter(new Locator.FilterOptions().setHasText(plant));
    }
}
