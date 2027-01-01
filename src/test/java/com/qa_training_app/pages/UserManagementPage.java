package com.qa_training_app.pages;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.List;
import java.util.regex.Pattern;

public class UserManagementPage {

    private final Page page;
    private final Locator body;
    private final Locator search;
    private final Locator status;
    private final Locator dialog;

    public UserManagementPage(Page page) {
        this.page = page;
        body = page.locator("#users-body");
        search = page.getByTestId("user-search");
        status = page.getByTestId("user-status-filter");
        dialog = page.getByTestId("confirm-dialog");
    }

    public void open() {
        open("/admin/users");
    }

    public void open(String path) {
        page.navigate(path);
        waitUntilLoaded();
    }

    public void reload() {
        page.reload();
        waitUntilLoaded();
    }

    public List<String> headings() {
        return page.getByTestId("users-table").getByRole(AriaRole.COLUMNHEADER).allInnerTexts().stream()
                .map(String::strip).toList();
    }

    public List<String> usernames() {
        return body.locator(".user-username").allInnerTexts();
    }

    public String summary() {
        return page.getByTestId("list-summary").innerText();
    }

    public void pageNumber(int number) {
        afterListRefresh(() -> button(page.getByTestId("pagination"), "Page " + number).click());
    }

    public String currentPage() {
        Locator current = page.getByTestId("pagination").locator("[aria-current=page]");
        return current.count() == 0 ? "1" : current.innerText();
    }

    public String searchPlaceholder() {
        return search.getAttribute("placeholder");
    }

    public String searchValue() {
        return search.inputValue();
    }

    public String selectedStatus() {
        return status.locator("option:checked").innerText();
    }

    public void search(String value, String action) {
        search.fill(value);
        if ("Enter".equals(action)) {
            afterListRefresh(() -> search.press("Enter"));
        } else {
            afterListRefresh(() -> page.getByTestId("user-search-button").click());
        }
    }

    public void selectStatus(String label) {
        afterListRefresh(() -> status.selectOption(new com.microsoft.playwright.options.SelectOption().setLabel(label)));
    }

    public void reset() {
        afterListRefresh(() -> page.getByTestId("user-reset-button").click());
    }

    public void sort(String column) {
        afterListRefresh(() -> header(column).click());
    }

    public String sortDirection(String column) {
        return header(column).getAttribute("aria-sort");
    }

    public boolean showsSortArrow(String column, String direction) {
        return header(column).locator(".bi-arrow-" + direction).isVisible();
    }

    public String emptyMessage() {
        return page.getByTestId("users-empty").innerText();
    }

    public String registeredDate(String username) {
        return row(username).locator(".user-registered").innerText();
    }

    public String statusBadge(String username) {
        return row(username).locator(".user-status .badge").innerText();
    }

    public boolean hasBadgeColor(String username, String color) {
        return row(username).locator(".user-status .text-bg-" + color).isVisible();
    }

    public List<String> rowActions(String username) {
        return row(username).locator("td:last-child :is(a, button)").allInnerTexts().stream()
                .map(String::trim).toList();
    }

    public void askToDeactivate(String username) {
        button(row(username), "Deactivate " + username).click();
        dialog.waitFor();
    }

    public String promptTitle() {
        return dialog.getByRole(AriaRole.HEADING).innerText();
    }

    public String promptMessage() {
        return dialog.getByTestId("confirm-message").innerText();
    }

    public boolean showsPromptButtons() {
        return button(dialog, "Cancel").isVisible() && button(dialog, "Deactivate").isVisible();
    }

    public void cancelDeactivation() {
        button(dialog, "Cancel").click();
        dialog.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
    }

    public boolean hasVisiblePrompt() {
        return dialog.isVisible();
    }

    public void confirmDeactivation() {
        afterListRefresh(() -> button(dialog, "Deactivate").click());
    }

    public void activate(String username) {
        button(row(username), "Activate " + username).click();
        page.waitForCondition(() -> hasVisiblePrompt() || page.locator("#page-alert .alert-text").isVisible());
    }

    public String message() {
        return page.locator("#page-alert .alert-text").innerText();
    }

    public void waitForRowStatus(String username, String expectedStatus) {
        row(username).locator(".user-status .badge")
                .filter(new Locator.FilterOptions().setHasText(Pattern.compile("^" + expectedStatus + "$"))).waitFor();
    }

    private Locator row(String username) {
        return body.locator("tr[data-id]").filter(new Locator.FilterOptions()
                .setHas(page.locator(".user-username").and(
                        page.getByText(username, new Page.GetByTextOptions().setExact(true)))));
    }

    private Locator header(String column) {
        return page.getByTestId("users-table").getByRole(AriaRole.COLUMNHEADER,
                new Locator.GetByRoleOptions().setName(column).setExact(true));
    }

    private Locator button(Locator container, String name) {
        return container.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName(name).setExact(true));
    }

    private void waitUntilLoaded() {
        body.locator("tr[data-id], [data-testid=users-empty]").first().waitFor();
    }

    private void afterListRefresh(Runnable action) {
        ElementHandle previousRow = body.locator("tr").first().elementHandle();
        try {
            action.run();
            page.waitForFunction("row => !row.isConnected", previousRow);
            waitUntilLoaded();
        } finally {
            previousRow.dispose();
        }
    }
}
