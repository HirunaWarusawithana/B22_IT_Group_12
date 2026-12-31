package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.microsoft.playwright.options.AriaRole;

import java.net.URI;
import java.util.regex.Pattern;

public class AdminDashboardPage {

    private final Page page;
    private final Locator dashboardLink;
    private final Locator summaryCards;

    public AdminDashboardPage(Page page) {
        this.page = page;
        dashboardLink = page.locator("#admin-menu")
                .getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Dashboard").setExact(true));
        summaryCards = page.locator("#dashboard-cards");
    }

    public String currentPath() {
        return URI.create(page.url()).getPath();
    }

    public void open() {
        page.navigate("/admin/dashboard");
    }

    public void reload() {
        page.reload();
    }

    public boolean isDashboardSelected() {
        return "page".equals(dashboardLink.getAttribute("aria-current"))
                && dashboardLink.and(page.locator(".active")).isVisible();
    }

    public boolean showsSummaryCard(String title) {
        return summaryCards.getByRole(AriaRole.HEADING,
                new Locator.GetByRoleOptions().setName(title).setExact(true)).isVisible();
    }

    public String metric(String name) {
        Locator value = page.getByTestId("dashboard-" + name);
        value.filter(new Locator.FilterOptions().setHasText(Pattern.compile("[0-9]")))
                .waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return value.innerText();
    }

    public void openList(String name) {
        summaryCards.getByRole(AriaRole.LINK,
                new Locator.GetByRoleOptions().setName(name).setExact(true)).click();
        page.waitForURL(url -> !"/admin/dashboard".equals(URI.create(url).getPath()));
    }

    public int mainCategoriesInList() {
        return (int) listRows("categories").locator(".category-parent").allInnerTexts().stream()
                .filter("—"::equals).count();
    }

    public int listCount(String list) {
        return listRows(list).count();
    }

    public int clientsWithStatusInList(String status) {
        return listRows("users").locator(".user-status")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + status + "$"))).count();
    }

    public int lowStockPlantsInList() {
        return listRows("plants").filter(new Locator.FilterOptions().setHas(page.locator(".badge-low"))).count();
    }

    private Locator listRows(String list) {
        Locator records = page.locator("#" + list + "-body tr[data-id]");
        records.first().waitFor();
        return records;
    }
}
