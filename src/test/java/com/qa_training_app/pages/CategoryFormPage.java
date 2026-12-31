package com.qa_training_app.pages;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;

import java.util.List;

/** The Add Category and Edit Category pages. */
public class CategoryFormPage {

    private final Page page;

    public CategoryFormPage(Page page) {
        this.page = page;
    }

    public void open(String path) {
        page.navigate(path);
    }

    public void enterName(String name) {
        page.getByTestId("category-name").fill(name);
    }

    public void selectParent(String parent) {
        page.getByTestId("category-parent").selectOption(new SelectOption().setLabel(parent));
    }

    public void save() {
        page.getByTestId("category-save").click();
    }

    /** The parent names, without the "None (main category)" option. */
    public List<String> parentOptions() {
        page.getByTestId("category-name").waitFor(); // the form appears once the options are loaded
        return page.getByTestId("category-parent").locator("option:not([value=''])").allInnerTexts();
    }
}
