package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.util.List;

public class ClientPurchasesPage {

    private final Page page;

    public ClientPurchasesPage(Page page) {
        this.page = page;
    }

    public void signInAndOpen(String username, String password) {
        page.navigate("/client/login?returnTo=/client/purchases");
        page.getByTestId("login-username").fill(username);
        page.getByTestId("login-password").fill(password);
        page.getByTestId("login-submit").click();
        page.waitForURL("**/client/purchases");
        page.locator("#purchases-body tr[data-id]").first().waitFor();
    }

    public List<String> plants() {
        return page.locator("#purchases-body .purchase-plant").allInnerTexts();
    }

    public Purchase purchaseOf(String plant) {
        Locator row = page.locator("#purchases-body tr[data-id]")
                .filter(new Locator.FilterOptions().setHas(plantLink(plant)));
        return new Purchase(row.locator(".purchase-quantity").innerText(),
                row.locator(".purchase-unit-price").innerText(), row.locator(".purchase-total").innerText(),
                row.locator(".purchase-date").innerText());
    }

    public String openPlantDetails(String plant) {
        plantLink(plant).click();
        Locator plantName = page.getByTestId("plant-name");
        plantName.waitFor();
        return plantName.innerText();
    }

    public void returnToPurchases() {
        page.goBack();
        page.locator("#purchases-body tr[data-id]").first().waitFor();
    }

    private Locator plantLink(String plant) {
        return page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(plant).setExact(true));
    }

    public record Purchase(String quantity, String unitPrice, String total, String date) {}
}
