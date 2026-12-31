package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** The Client App "My Purchases" page. */
public class MyPurchasesPage {

    public static final String PATH = "/client/purchases";

    private final Page page;
    private final Locator table;
    private final Locator rows;
    private final Locator emptyMessage;
    private final Locator browsePlants;
    private final Locator alert;

    public MyPurchasesPage(Page page) {
        this.page = page;
        table = page.getByTestId("purchases-table");
        rows = page.locator("#purchases-body tr[data-id]");
        emptyMessage = page.getByTestId("purchases-empty");
        browsePlants = page.getByTestId("browse-plants");
        alert = page.getByTestId("page-alert").locator(".alert-text");
    }

    public void open() {
        page.navigate(PATH);
    }

    /** Waits for the page, then returns the path of the page that is really open. */
    public String getCurrentPath() {
        try {
            table.waitFor();
        } catch (TimeoutError e) {
            // The step compares the path and reports the difference
        }
        return URI.create(page.url()).getPath();
    }

    public boolean showsPurchaseTable() {
        return table.isVisible();
    }

    /** The message at the top of the page. Returns an empty text if none appears. */
    public String getMessage() {
        try {
            alert.waitFor();
            return alert.innerText().trim();
        } catch (TimeoutError e) {
            return "";
        }
    }

    /** The purchases on this page, from top to bottom. */
    public List<Purchase> getPurchases() {
        waitForList();
        List<Purchase> purchases = new ArrayList<>();
        for (int i = 0; i < rows.count(); i++) {
            Locator row = rows.nth(i);
            purchases.add(new Purchase(textOf(row, ".purchase-plant"), textOf(row, ".purchase-quantity"),
                    textOf(row, ".purchase-unit-price"), textOf(row, ".purchase-total"),
                    textOf(row, ".purchase-date")));
        }
        return purchases;
    }

    /** Returns an empty text if the page does not show the message. */
    public String getEmptyMessage() {
        waitForList();
        return emptyMessage.isVisible() ? emptyMessage.innerText().trim() : "";
    }

    public String getBrowseButton() {
        return browsePlants.isVisible() ? browsePlants.innerText().trim() : "";
    }

    /** Waits until the list has loaded: with purchases, or with the empty message. */
    private void waitForList() {
        page.locator("#purchases-body tr[data-id], [data-testid='purchases-empty']").first().waitFor();
    }

    private static String textOf(Locator row, String cell) {
        return row.locator(cell).innerText().trim();
    }

    /** One row of the table, exactly as the page shows it. */
    public record Purchase(String plant, String quantity, String unitPrice, String total, String date) {
    }
}