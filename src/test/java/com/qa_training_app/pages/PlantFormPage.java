package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** The Admin App "Add Plant" and "Edit Plant" form. */
public class PlantFormPage {

    private final Page page;
    private final Locator title;
    private final Locator labels;
    private final Locator name;
    private final Locator category;
    private final Locator categoryOptions;
    private final Locator price;
    private final Locator quantity;
    private final Locator saveButton;

    public PlantFormPage(Page page) {
        this.page = page;
        title = page.getByTestId("page-title");
        labels = page.locator("[data-testid='plant-form'] label");
        name = page.getByTestId("plant-name");
        category = page.getByTestId("plant-category");
        categoryOptions = category.locator("option:not([value=''])");
        price = page.getByTestId("plant-price");
        quantity = page.getByTestId("plant-quantity");
        saveButton = page.getByTestId("plant-save");
    }

    /** The form stays hidden until its categories have loaded, so wait for it. */
    private void waitForForm() {
        name.waitFor();
    }

    public String getCurrentPath() {
        waitForForm();
        return URI.create(page.url()).getPath();
    }

    public String getTitle() {
        waitForForm();
        return title.innerText().trim();
    }

    /** The field labels without the "*" that marks a required field. */
    public List<String> getFieldLabels() {
        waitForForm();
        List<String> texts = new ArrayList<>();
        for (String text : labels.allInnerTexts()) {
            texts.add(text.replace("*", "").trim());
        }
        return texts;
    }

    public boolean allFieldsEmpty() {
        waitForForm();
        return name.inputValue().isEmpty() && category.inputValue().isEmpty()
                && price.inputValue().isEmpty() && quantity.inputValue().isEmpty();
    }

    /** The names in the Category dropdown, without the "Select a category" placeholder. */
    public List<String> getCategoryOptions() {
        waitForForm();
        categoryOptions.first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        List<String> options = new ArrayList<>();
        for (String text : categoryOptions.allTextContents()) {
            options.add(text.trim());
        }
        return options;
    }

    /** Fills the form. An empty category leaves "Select a category" selected. */
    public void fillIn(String plantName, String categoryName, String priceText, String quantityText) {
        waitForForm();
        name.fill(plantName);
        if (!categoryName.isEmpty()) {
            category.selectOption(new SelectOption().setLabel(categoryName));
        }
        price.fill(priceText);
        quantity.fill(quantityText);
    }

    public void save() {
        saveButton.click();
    }

    public void openEdit(long plantId) {
        page.navigate("/admin/plants/edit/" + plantId);
        waitForForm();
    }

    /** Changes only the price, saves, and waits until the Plants list opens. */
    public void changePrice(String newPrice) {
        price.fill(newPrice);
        save();
        page.waitForURL("**/admin/plants");
    }

    /** The error shown below a field: "Plant Name", "Category", "Price" or "Quantity". Empty if none appears. */
    public String errorBelow(String field) {
        String testId = switch (field) {
            case "Plant Name" -> "plant-name-error";
            case "Category" -> "plant-category-error";
            case "Price" -> "plant-price-error";
            case "Quantity" -> "plant-quantity-error";
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
        Locator error = page.getByTestId(testId);
        try {
            error.waitFor();
            return error.innerText().trim();
        } catch (TimeoutError e) {
            return "";
        }
    }
}