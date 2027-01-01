package com.qa_training_app.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.SelectOption;

import java.util.List;
import java.util.regex.Pattern;

/** The Admin Category List page. */
public class AdminCategoriesPage {

    private static final String PATH = "/admin/categories";

    private final Page page;

    public AdminCategoriesPage(Page page) {
        this.page = page;
    }

    public void open(String query) {
        page.navigate(PATH + query);
    }

    /** The rows are loaded after the page opens, so wait for them before using a filter. */
    public void waitForList() {
        page.locator("#categories-body tr[data-id], [data-testid=categories-empty]").first().waitFor();
    }

    private Locator row(String name) {
        String escaped = name.replaceAll("([\\\\.^$|?*+()\\[\\]{}])", "\\\\$1");
        return page.locator("#categories-body tr[data-id]").filter(new Locator.FilterOptions()
                .setHas(page.locator("td.category-name",
                        new Page.LocatorOptions().setHasText(Pattern.compile("^" + escaped + "$")))));
    }

    public List<String> names() {
        return page.locator("#categories-body td.category-name").allInnerTexts();
    }

    /** Parent names in row order; an empty string means the table shows a dash (no parent). */
    public List<String> parents() {
        return page.locator("#categories-body td.category-parent").allInnerTexts().stream()
                .map(text -> {
                    String trimmed = text.trim();
                    return trimmed.equals("—") ? "" : trimmed;
                })
                .toList();
    }

    /** An empty string means the table shows a dash (no parent). */
    public String parentOf(String name) {
        String text = row(name).locator("td.category-parent").innerText().trim();
        return text.equals("—") ? "" : text;
    }

    public boolean everyRowHasEditAndDelete() {
        int rows = page.locator("#categories-body tr[data-id]").count();
        return rows > 0 && page.locator("#categories-body .btn-edit").count() == rows
                && page.locator("#categories-body .btn-delete").count() == rows;
    }

    public void search(String text) {
        waitForList();
        page.getByTestId("category-search").fill(text);
        page.getByTestId("category-search-button").click();
    }

    /** Choosing a parent applies the filter straight away. */
    public void filterByParent(String parent) {
        waitForList();
        page.getByTestId("category-parent-filter").selectOption(new SelectOption().setLabel(parent));
    }

    public void reset() {
        page.getByTestId("category-reset-button").click();
    }

    public String searchText() {
        return page.getByTestId("category-search").inputValue();
    }

    public void sortByParent() {
        waitForList();
        page.locator("th[data-sort=parent] button").click();
    }

    public void goToPage(int number) {
        page.getByTestId("pagination").getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Page " + number).setExact(true)).click();
    }

    public void clickAdd() {
        page.getByTestId("add-category").click();
    }

    public void clickEdit(String name) {
        row(name).locator(".btn-edit").click();
    }

    public void clickDelete(String name) {
        row(name).locator(".btn-delete").click();
    }

    public String deletePrompt() {
        return page.getByTestId("confirm-message").innerText();
    }

    public void confirmDelete() {
        page.getByTestId("confirm-ok").click();
    }

    public boolean showsText(String text) {
        return page.getByText(text).first().isVisible();
    }
}
