package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.SelectOption;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** The Admin App "Plants" list page. */
public class PlantsPage {

    private final Page page;
    private final Locator table;
    private final Locator headers;
    private final Locator searchBox;
    private final Locator searchButton;
    private final Locator nameCells;
    private final Locator categoryFilter;
    private final Locator emptyMessage;
    private final Locator summary;
    private final Locator addPlantButton;
    private final Locator alertBox;
    private final Locator confirmDialog;
    private final Locator confirmMessage;
    private final Locator confirmOk;
    private final Locator pagination;

    public PlantsPage(Page page) {
        this.page = page;
        table = page.getByTestId("plants-table");
        headers = table.locator("thead th");
        searchBox = page.getByTestId("plant-search");
        searchButton = page.getByTestId("plant-search-button");
        nameCells = table.locator("tbody td.plant-name");
        categoryFilter = page.getByTestId("plant-category-filter");
        emptyMessage = page.getByTestId("plants-empty");
        summary = page.getByTestId("list-summary");
        addPlantButton = page.getByTestId("add-plant");
        alertBox = page.getByTestId("page-alert");
        confirmDialog = page.getByTestId("confirm-dialog");
        confirmMessage = page.getByTestId("confirm-message");
        confirmOk = page.getByTestId("confirm-ok");
        pagination = page.getByTestId("pagination");
    }

    /** Waits until the browser is on the Plants list, for example after saving a plant. */
    public void waitUntilOpen() {
        try {
            page.waitForURL("**/admin/plants*");
        } catch (TimeoutError e) {
            // The step compares the address and reports the difference
        }
    }

    public String getCurrentPath() {
        return URI.create(page.url()).getPath();
    }

    public List<String> getColumnNames() {
        headers.first().waitFor();
        List<String> names = new ArrayList<>();
        for (String text : headers.allInnerTexts()) {
            names.add(text.trim());
        }
        return names;
    }

    /** The table row whose Name cell is exactly this name. Waits for the list to load. */
    private Locator rowFor(String name) {
        // Escape characters that have a special meaning in a regular expression (JavaScript style)
        String escaped = name.replaceAll("[\\\\^$.|?*+()\\[\\]{}]", "\\\\$0");
        Pattern exactName = Pattern.compile("^" + escaped + "$");
        Locator row = table.locator("tbody tr").filter(new Locator.FilterOptions()
                .setHas(page.locator("td.plant-name", new Page.LocatorOptions().setHasText(exactName))));
        try {
            row.waitFor();
        } catch (TimeoutError e) {
            throw new IllegalStateException("No row for \"" + name + "\" on this page of the Plant list");
        }
        return row;
    }

    public String subCategoryOf(String name) {
        return rowFor(name).locator(".category-sub").innerText().trim();
    }

    public String mainCategoryOf(String name) {
        return rowFor(name).locator(".category-main").innerText().trim();
    }

    public String priceOf(String name) {
        return rowFor(name).locator(".plant-price").innerText().trim();
    }

    public String quantityOf(String name) {
        return rowFor(name).locator(".quantity-value").innerText().trim();
    }

    public boolean hasLowBadge(String name) {
        return rowFor(name).locator(".badge-low").count() > 0;
    }

    public boolean hasEditAndDeleteActions(String name) {
        Locator row = rowFor(name);
        Locator edit = row.locator(".btn-edit");
        Locator delete = row.locator(".btn-delete");
        return edit.isVisible() && edit.innerText().contains("Edit")
                && delete.isVisible() && delete.innerText().contains("Delete");
    }

    /** The plant names in the order they appear on the current page (empty if there are none). */
    public List<String> getPlantNames() {
        waitForList();
        List<String> names = new ArrayList<>();
        for (String text : nameCells.allInnerTexts()) {
            names.add(text.trim());
        }
        return names;
    }

    /** Waits until the list shows plant rows or the "No plants found" message. */
    private void waitForList() {
        table.locator("td.plant-name, [data-testid='plants-empty']").first().waitFor();
    }

    /** Runs an action that reloads the list, then waits until the new rows are drawn. */
    private void reloadList(Runnable action) {
        waitForList();
        page.evaluate("document.querySelectorAll('[data-testid=\"plants-table\"] tbody tr')"
                + ".forEach(row => row.setAttribute('data-old', ''))");
        action.run();
        table.locator("tbody tr:not([data-old])").first().waitFor();
    }

    public void search(String text) {
        reloadList(() -> {
            searchBox.fill(text);
            searchButton.click();
        });
    }

    public void filterByCategory(String optionText) {
        reloadList(() -> categoryFilter.selectOption(new SelectOption().setLabel(optionText)));
    }

    public String getSelectedCategory() {
        return ((String) categoryFilter.evaluate("select => select.options[select.selectedIndex].text")).trim();
    }

    /** The main category shown under each plant on the current page. */
    public List<String> getMainCategories() {
        List<String> mains = new ArrayList<>();
        for (String text : table.locator("tbody .category-main").allInnerTexts()) {
            mains.add(text.trim());
        }
        return mains;
    }

    public boolean showsEmptyMessage(String text) {
        waitForList();
        return emptyMessage.isVisible() && emptyMessage.innerText().trim().equals(text);
    }

    public int countPlantRows() {
        waitForList();
        return nameCells.count();
    }

    public String getSummaryText() {
        return summary.innerText().trim();
    }

    public void clickAddPlant() {
        addPlantButton.click();
        page.waitForURL("**/admin/plants/add");
    }

    /** Waits for a message in the alert area at the top of the page. Returns false if it never appears. */
    public boolean showsAlert(String message) {
        try {
            alertBox.getByText(message).first().waitFor();
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /** Clicks Delete on a row and waits for the confirmation prompt. */
    public void clickDelete(String name) {
        rowFor(name).locator(".btn-delete").click();
        confirmDialog.waitFor();
    }

    public String getConfirmMessage() {
        return confirmMessage.innerText().trim();
    }

    /** Clicks Delete in the prompt and waits for the list to reload. */
    public void confirmDelete() {
        reloadList(confirmOk::click);
    }

    /** The total from the summary line, for example 17 from "Showing 1–10 of 17 plants". */
    public int getTotalFromSummary() {
        waitForList();
        java.util.regex.Matcher total = Pattern.compile("of (\\d+)").matcher(getSummaryText());
        if (!total.find()) {
            throw new IllegalStateException("No total in the summary line: " + getSummaryText());
        }
        return Integer.parseInt(total.group(1));
    }

    /** Clicks Next below the list. Returns false when there is no next page. */
    public boolean goToNextPage() {
        Locator next = pagination.locator("button[aria-label='Next page']");
        if (next.count() == 0 || next.isDisabled()) {
            return false;
        }
        reloadList(next::click);
        return true;
    }
}