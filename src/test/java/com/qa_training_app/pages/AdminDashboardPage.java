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

    public ListCounts listCounts(String list, String matchingCell) {
        Locator rows = page.locator("#" + list + "-body tr[data-id]");
        Locator pagination = page.locator("#pagination");
        Locator next = pagination.getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Next page").setExact(true));
        int total = 0;
        int matching = 0;
        int currentPage = 1;
        while (true) {
            rows.first().waitFor();
            total += rows.count();
            if (matchingCell != null) {
                matching += rows.filter(new Locator.FilterOptions().setHas(page.locator(matchingCell))).count();
            }
            if (next.count() == 0 || next.isDisabled()) {
                return new ListCounts(total, matching);
            }
            next.click();
            pagination.locator("[aria-current=page]").filter(new Locator.FilterOptions()
                    .setHasText(Pattern.compile("^" + (++currentPage) + "$"))).waitFor();
        }
    }

    public record ListCounts(int total, int matching) {}
}
