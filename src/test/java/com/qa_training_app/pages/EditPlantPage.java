package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** The Admin App "Edit Plant" page. */
public class EditPlantPage {

    private final Page page;
    private final Locator price;
    private final Locator saveButton;

    public EditPlantPage(Page page) {
        this.page = page;
        price = page.getByTestId("plant-price");
        saveButton = page.getByTestId("plant-save");
    }

    public void open(long plantId) {
        page.navigate("/admin/plants/edit/" + plantId);
    }

    /** Changes only the price, saves, and waits until the Plants list opens. */
    public void changePrice(String newPrice) {
        price.fill(newPrice);
        saveButton.click();
        page.waitForURL("**/admin/plants");
    }
}