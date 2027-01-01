package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;

import java.net.URI;

/** The Client App "Buy Plant" page. */
public class BuyPlantPage {

    private static final String RED = "rgb(220, 53, 69)";
    private static final String YELLOW = "rgb(255, 243, 205)";

    private final Page page;
    private final Locator card;
    private final Locator plantName;
    private final Locator unitPrice;
    private final Locator availableStock;
    private final Locator quantity;
    private final Locator quantityError;
    private final Locator totalPrice;
    private final Locator confirmButton;
    private final Locator outOfStockBanner;
    private int purchaseRequests;

    public BuyPlantPage(Page page) {
        this.page = page;
        card = page.getByTestId("buy-card");
        plantName = page.getByTestId("buy-plant-name");
        unitPrice = page.getByTestId("buy-unit-price");
        availableStock = page.getByTestId("buy-available-stock");
        quantity = page.getByTestId("buy-quantity");
        quantityError = page.getByTestId("buy-quantity-error");
        totalPrice = page.getByTestId("buy-total-price");
        confirmButton = page.getByTestId("confirm-purchase");
        outOfStockBanner = card.getByTestId("out-of-stock-message");

        // Counts the purchases that the page sends to the server
        page.onRequest(request -> {
            if (request.method().equals("POST") && request.url().endsWith("/api/client/purchases")) {
                purchaseRequests++;
            }
        });
    }

    public static String pathOf(long plantId) {
        return "/client/plants/" + plantId + "/buy";
    }

    public void open(long plantId) {
        page.navigate(pathOf(plantId));
    }

    /** Waits for the plant to load, then returns the path of the page that is really open. */
    public String getCurrentPath() {
        try {
            card.waitFor();
        } catch (TimeoutError e) {
            // The step compares the path and reports the difference
        }
        return URI.create(page.url()).getPath();
    }

    public boolean showsPlantData() {
        return card.isVisible();
    }

    public String getPlantName() {
        return plantName.innerText().trim();
    }

    public String getUnitPrice() {
        return unitPrice.innerText().trim();
    }

    public String getAvailableStock() {
        return availableStock.innerText().trim();
    }

    /** After a rejected purchase the page loads the plant again, so wait for the new stock. */
    public void waitForAvailableStock(String stock) {
        try {
            page.locator("[data-testid='buy-card'][data-available-stock='" + stock + "']").waitFor();
        } catch (TimeoutError e) {
            // The step compares the stock and reports the difference
        }
    }

    public void enterQuantity(String text) {
        quantity.fill(text);
    }

    public String getQuantity() {
        return quantity.inputValue();
    }

    public String getTotalPrice() {
        return totalPrice.innerText().trim();
    }

    public void confirmPurchase() {
        confirmButton.click();
    }

    public boolean canConfirm() {
        return confirmButton.isEnabled();
    }

    /** Waits for the error below the Quantity field. Returns an empty text if none appears. */
    public String getQuantityError() {
        try {
            quantityError.waitFor();
            return quantityError.innerText().trim();
        } catch (TimeoutError e) {
            return "";
        }
    }

    public boolean showsQuantityErrorInRed() {
        return RED.equals(quantityError.evaluate("element => getComputedStyle(element).color"));
    }

    /** The banner inside the card. Returns an empty text if it is not shown. */
    public String getOutOfStockBanner() {
        return outOfStockBanner.isVisible() ? outOfStockBanner.innerText().trim() : "";
    }

    public boolean showsYellowBanner() {
        return YELLOW.equals(outOfStockBanner.evaluate("element => getComputedStyle(element).backgroundColor"));
    }

    /** How many purchases this page has sent since this object was created. */
    public int getPurchaseRequests() {
        return purchaseRequests;
    }
}