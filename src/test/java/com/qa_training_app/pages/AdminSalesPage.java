package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AdminSalesPage {

    private final Page page;

    public AdminSalesPage(Page page) {
        this.page = page;
    }

    public void sellPlant(long plantId, int quantity) {
        page.navigate("/admin/sales/new");
        page.getByTestId("sell-plant-select").selectOption(Long.toString(plantId));
        page.getByTestId("sell-quantity").fill(Integer.toString(quantity));
        page.getByTestId("sell-submit").click();
        page.waitForURL("**/admin/sales");
    }

    public void searchForCustomer(String username) {
        page.navigate("/admin/sales");
        rows().first().waitFor();
        page.getByTestId("sale-search").fill(username);
        page.waitForResponse(
                response -> response.url().contains("/api/admin/sales?") && response.url().contains("search=" + username),
                () -> page.getByTestId("sale-search-button").click());
        page.waitForCondition(() -> {
            Locator rows = rows();
            Locator matching = rows.locator(".customer-client").and(exactText(username));
            return rows.count() > 0 && matching.count() == rows.count();
        });
    }

    public Sale saleFor(String plant) {
        Locator row = rows().filter(new Locator.FilterOptions().setHas(page.locator(".sale-plant").and(exactText(plant))));
        return new Sale(row.getAttribute("data-id"), row.locator(".sale-customer").innerText(),
                row.locator(".sale-plant").innerText(), row.locator(".sale-quantity").innerText(),
                row.locator(".sale-total").innerText(), row.locator(".sale-date").innerText());
    }

    private Locator rows() {
        return page.locator("#sales-body tr[data-id]");
    }

    private Locator exactText(String text) {
        return page.getByText(text, new Page.GetByTextOptions().setExact(true));
    }

    public record Sale(String id, String customer, String plant, String quantity, String total, String date) {}
}
