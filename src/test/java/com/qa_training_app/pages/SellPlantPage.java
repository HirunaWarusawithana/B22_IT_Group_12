package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.qa_training_app.utils.Wait;

import java.util.List;

/** The Sell Plant page of the Admin App. */
public class SellPlantPage {

    private static final String ADDRESS = "/admin/sales/new";

    private final Page page;
    private final Locator form;
    private final Locator plantSelect;
    private final Locator plantOptions;
    private final Locator plantError;
    private final Locator quantityInput;
    private final Locator quantityError;
    private final Locator sellButton;

    public SellPlantPage(Page page) {
        this.page = page;
        form = page.locator("#sell-form");
        plantSelect = page.locator("#plantId");
        plantOptions = page.locator("#plantId option:not([value=''])");
        plantError = page.locator("#plantId-error");
        quantityInput = page.locator("#quantity");
        quantityError = page.locator("#quantity-error");
        sellButton = page.locator("#sell-button");
    }

    /** Waits until the page is open and the plants are in the dropdown. */
    public void waitUntilOpen() {
        Wait.until(this::isOpen, "the Sell Plant page to open");
    }

    /** We look at the form before the address, because Playwright learns the new address only when it talks to the browser. */
    public boolean isOpen() {
        return form.isVisible() && page.url().endsWith(ADDRESS);
    }

    public void reload() {
        page.reload();
        waitUntilOpen();
    }

    /** The plants in the dropdown, for example "Basil (Stock: 5)". */
    public List<String> plants() {
        return plantOptions.allTextContents();
    }

    /** Selects a plant by the text in the dropdown, for example "Basil (Stock: 5)". */
    public void selectPlant(String text) {
        plantSelect.selectOption(new SelectOption().setLabel(text));
    }

    public void enterQuantity(String quantity) {
        quantityInput.fill(quantity);
    }

    public void clickSell() {
        sellButton.click();
    }

    /** The error below the Plant field, or an empty text when none is visible. */
    public String plantError() {
        return plantError.isVisible() ? plantError.innerText() : "";
    }

    /** The error below the Quantity field, or an empty text when none is visible. */
    public String quantityError() {
        return quantityError.isVisible() ? quantityError.innerText() : "";
    }

    public void waitForError() {
        Wait.until(() -> !(plantError() + quantityError()).isEmpty(), "an error on the Sell Plant form");
    }
}
