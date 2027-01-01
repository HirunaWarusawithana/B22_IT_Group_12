package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.qa_training_app.utils.Wait;

import java.util.ArrayList;
import java.util.List;

/** The Sales list page of the Admin App. */
public class SalesListPage {

    private static final String ADDRESS = "/admin/sales";

    private final Page page;
    private final Locator sellPlantButton;
    private final Locator searchInput;
    private final Locator customerTypeSelect;
    private final Locator soldFromInput;
    private final Locator soldToInput;
    private final Locator soldToError;
    private final Locator searchButton;
    private final Locator table;
    private final Locator tableRows;
    private final Locator oldRows;
    private final Locator saleRows;
    private final Locator totalPriceHeader;
    private final Locator nextPageButton;
    private final Locator message;
    private final Locator deletePrompt;
    private final Locator deletePromptText;
    private final Locator deletePromptCancel;
    private final Locator deletePromptConfirm;

    public SalesListPage(Page page) {
        this.page = page;
        sellPlantButton = page.getByTestId("sell-plant");
        searchInput = page.locator("#search");
        customerTypeSelect = page.locator("#customerType");
        soldFromInput = page.locator("#soldFrom");
        soldToInput = page.locator("#soldTo");
        soldToError = page.locator("#soldTo-error");
        searchButton = page.getByTestId("sale-search-button");
        table = page.locator("#sales-table");
        tableRows = page.locator("#sales-body tr");
        oldRows = page.locator("#sales-body tr[data-old]");
        saleRows = page.locator("#sales-body tr[data-id]");
        totalPriceHeader = page.locator("#sales-table th[data-sort='totalPrice'] button");
        nextPageButton = page.locator("#pagination button[aria-label='Next page']");
        message = page.locator("#page-alert .alert-text");
        deletePrompt = page.locator("#confirm-dialog");
        deletePromptText = page.getByTestId("confirm-message");
        deletePromptCancel = page.getByTestId("confirm-cancel");
        deletePromptConfirm = page.getByTestId("confirm-ok");
    }

    /**
     * Waits until the page is open and the list is loaded. We look at the table before the address,
     * because Playwright learns the new address only when it talks to the browser.
     */
    public void waitUntilOpen() {
        Wait.until(() -> table.isVisible() && isOpen(), "the Sales list page to open");
        Wait.until(() -> tableRows.count() > 0 && !tableText().contains("Loading"), "the Sales list to load");
    }

    private boolean isOpen() {
        return page.url().split("\\?")[0].endsWith(ADDRESS);
    }

    /** Opens the page with a Sold from date in the address, as if the user typed it in the address bar. */
    public void openWithSoldFromInAddress(String soldFrom) {
        page.navigate(ADDRESS + "?soldFrom=" + soldFrom);
        waitUntilOpen();
    }

    public void clickSellPlant() {
        sellPlantButton.click();
    }

    // Search, filter and sort

    public void search(String text) {
        searchInput.fill(text);
        waitForNewRows(searchButton::click);
    }

    public String selectedCustomerType() {
        return customerTypeSelect.locator("option:checked").innerText();
    }

    public void selectCustomerType(String type) {
        waitForNewRows(() -> customerTypeSelect.selectOption(type.toUpperCase()));
    }

    public void filterByDates(String from, String to) {
        enterDates(from, to);
        waitForNewRows(searchButton::click);
    }

    /** Use this for dates the page rejects, because then the list does not load again. */
    public void filterByWrongDates(String from, String to) {
        enterDates(from, to);
        searchButton.click();
        Wait.until(() -> !soldToError().isEmpty(), "the error below the Sold to field");
    }

    private void enterDates(String from, String to) {
        soldFromInput.fill(from);
        soldToInput.fill(to);
    }

    public String soldFrom() {
        return soldFromInput.inputValue();
    }

    public String soldTo() {
        return soldToInput.inputValue();
    }

    /** The error below the Sold to field, or an empty text when none is visible. */
    public String soldToError() {
        return soldToError.isVisible() ? soldToError.innerText() : "";
    }

    public void clickTotalPriceHeader() {
        waitForNewRows(totalPriceHeader::click);
    }

    // Read the list

    public List<SaleRow> rows() {
        List<SaleRow> rows = new ArrayList<>();
        for (Locator row : saleRows.all()) {
            rows.add(new SaleRow(
                    row.getAttribute("data-id"),
                    row.locator(".sale-plant").innerText(),
                    row.locator(".sale-quantity").innerText(),
                    row.locator(".sale-total").innerText(),
                    row.locator(".sale-customer").innerText()));
        }
        return rows;
    }

    /** Goes through the pages with the Next button and reads every row. */
    public List<SaleRow> rowsOfAllPages() {
        List<SaleRow> rows = new ArrayList<>(rows());
        while (nextPageButton.count() > 0 && nextPageButton.isEnabled()) {
            waitForNewRows(nextPageButton::click);
            rows.addAll(rows());
        }
        return rows;
    }

    /** All the text in the table, for example "No sales found". */
    public String tableText() {
        return String.join(" ", tableRows.allInnerTexts()).trim();
    }

    /** The message at the top of the page, or an empty text when there is none. */
    public String message() {
        return String.join(" ", message.allInnerTexts());
    }

    // Delete

    public void clickDelete(SaleRow sale) {
        page.locator("#sales-body tr[data-id='" + sale.id() + "'] .btn-delete").click();
        Wait.until(deletePrompt::isVisible, "the delete prompt");
    }

    public String deletePromptText() {
        return deletePromptText.innerText();
    }

    public void cancelDelete() {
        deletePromptCancel.click();
        Wait.until(() -> !deletePrompt.isVisible(), "the delete prompt to close");
    }

    public void confirmDelete() {
        waitForNewRows(deletePromptConfirm::click);
    }

    /**
     * The page changes the list a moment after the click. We mark the first row, click, and wait
     * until the marked row is gone. Then we know that we are reading the new list.
     */
    private void waitForNewRows(Runnable click) {
        tableRows.first().evaluate("row => row.setAttribute('data-old', 'true')");
        click.run();
        Wait.until(() -> oldRows.count() == 0, "the Sales list to load again");
    }
}
