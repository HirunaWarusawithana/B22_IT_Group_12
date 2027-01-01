package com.qa_training_app.steps.ui;

import com.qa_training_app.config.Config;
import com.qa_training_app.pages.AdminCategoriesPage;
import com.qa_training_app.pages.AdminLoginPage;
import com.qa_training_app.pages.CategoryFormPage;
import com.qa_training_app.steps.api.CategoryApiSteps;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** The Java code behind ui/categories.feature. */
public class CategoryUiSteps {

    private final TestContext context;
    private final CategoryApiSteps apiSteps;
    private int rememberedCount;

    public CategoryUiSteps(TestContext context, CategoryApiSteps apiSteps) {
        this.context = context;
        this.apiSteps = apiSteps;
    }

    private AdminCategoriesPage list() {
        return new AdminCategoriesPage(context.page);
    }

    private CategoryFormPage form() {
        return new CategoryFormPage(context.page);
    }

    /** The screen updates a moment after a click, so read it again until it matches or time runs out. */
    private static void checkSoon(Object expected, Supplier<Object> actual, String what) {
        long end = System.currentTimeMillis() + Config.timeoutSeconds() * 1000L;
        Object last = actual.get();
        while (!Objects.equals(expected, last) && System.currentTimeMillis() < end) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            last = actual.get();
        }
        Check.areEqual(expected, last, what);
    }

    private String path() {
        return URI.create(context.page.url()).getPath();
    }

    @Given("the M1 admin is logged in to the Admin App")
    public void logIn() {
        AdminLoginPage loginPage = new AdminLoginPage(context.page);
        loginPage.open();
        loginPage.logIn(Config.adminUsername(), Config.adminPassword());
    }

    @Given("the current category count is noted")
    public void noteCategoryCount() {
        rememberedCount = apiSteps.totalCategoryCount();
    }

    @When("the admin opens the category list")
    public void openList() {
        list().open("");
        list().waitForList();
    }

    @When("a visitor opens the category list")
    public void openAsVisitor() {
        list().open("");
    }

    @When("the admin opens the category list with {string}")
    public void openWith(String query) {
        list().open(query);
        list().waitForList();
    }

    @When("the admin searches categories for {string}")
    public void search(String text) {
        list().search(text);
    }

    @When("the admin filters categories by parent {string}")
    public void filter(String parent) {
        list().filterByParent(parent);
    }

    @When("the admin resets the category filters")
    public void reset() {
        list().reset();
    }

    @When("the admin sorts categories by Parent")
    public void sort() {
        list().sortByParent();
    }

    @When("the admin goes to category page {int}")
    public void goToPage(int number) {
        list().goToPage(number);
    }

    @When("the admin clicks Add Category")
    public void clickAdd() {
        list().clickAdd();
    }

    @When("the admin clicks Edit on category {string}")
    public void clickEdit(String name) {
        list().clickEdit(name);
    }

    @When("the admin clicks Delete on category {string}")
    public void clickDelete(String name) {
        list().clickDelete(name);
    }

    @Then("the category delete prompt names {string}")
    public void prompt(String name) {
        checkSoon("Are you sure you want to delete the category \"" + name + "\"?",
                () -> list().deletePrompt(), "Delete prompt");
    }

    @When("the admin confirms the category delete")
    public void confirm() {
        list().confirmDelete();
    }

    @When("the admin opens the Add Category page")
    public void openAdd() {
        form().open("/admin/categories/add");
    }

    @When("the admin opens the Edit page of category {string}")
    public void openEdit(String name) {
        form().open("/admin/categories/edit/" + apiSteps.idOf(name));
    }

    @When("the admin opens the Edit page with id {string}")
    public void openEditById(String id) {
        form().open("/admin/categories/edit/" + id);
    }

    @When("the admin enters the category name {string}")
    public void enterName(String name) {
        form().enterName(name);
    }

    @When("the admin selects the parent category {string}")
    public void selectParent(String parent) {
        form().selectParent(parent);
    }

    @When("the admin saves the category")
    public void save() {
        form().save();
    }

    @Then("the category list shows page {int} in ascending ID order")
    public void showsPage(int page) {
        List<String> expected = apiSteps.pageNames(page);
        Check.isTrue(!expected.isEmpty(), "Expected categories on page " + page);
        checkSoon(expected, () -> list().names(), "Categories on page " + page);
    }

    @Then("the category list shows {int} rows")
    public void showsRowCount(int expected) {
        checkSoon(expected, () -> list().names().size(), "Number of listed categories");
    }

    @Then("the category list includes {string}")
    public void includes(String name) {
        checkSoon(true, () -> list().names().contains(name), name + " is listed");
    }

    @Then("the category list does not include {string}")
    public void excludes(String name) {
        list().waitForList();
        checkSoon(false, () -> list().names().contains(name), name + " is listed");
    }

    @Then("every listed category name contains {string}")
    public void everyNameContains(String text) {
        String lower = text.toLowerCase();
        checkSoon(true, () -> {
            List<String> names = list().names();
            return !names.isEmpty() && names.stream().allMatch(n -> n.toLowerCase().contains(lower));
        }, "Every listed category contains " + text);
    }

    @Then("every listed category has parent {string}")
    public void everyHasParent(String parent) {
        checkSoon(true, () -> {
            List<String> parents = list().parents();
            return !parents.isEmpty() && parents.stream().allMatch(parent::equals);
        }, "Every listed category has parent " + parent);
    }

    @Then("the listed categories are sorted by Parent ascending")
    public void sortedByParentAsc() {
        checkSoon(true, () -> isSortedByParentAscending(list().parents()),
                "Categories sorted by Parent ascending");
    }

    @Then("the listed categories are sorted by Parent descending")
    public void sortedByParentDesc() {
        checkSoon(true, () -> isSortedByParentDescending(list().parents()),
                "Categories sorted by Parent descending");
    }

    private static boolean isSortedByParentAscending(List<String> parents) {
        if (parents.isEmpty() || !parents.get(0).isEmpty()) {
            return false;
        }
        boolean seenSubCategory = false;
        String previousParent = "";
        for (String parent : parents) {
            if (parent.isEmpty()) {
                if (seenSubCategory) {
                    return false;
                }
            } else {
                if (seenSubCategory && previousParent.compareToIgnoreCase(parent) > 0) {
                    return false;
                }
                seenSubCategory = true;
                previousParent = parent;
            }
        }
        return true;
    }

    private static boolean isSortedByParentDescending(List<String> parents) {
        if (parents.isEmpty() || parents.get(0).isEmpty()) {
            return false;
        }
        boolean seenMainCategory = false;
        String previousParent = null;
        for (String parent : parents) {
            if (parent.isEmpty()) {
                seenMainCategory = true;
            } else {
                if (seenMainCategory) {
                    return false;
                }
                if (previousParent != null && previousParent.compareToIgnoreCase(parent) < 0) {
                    return false;
                }
                previousParent = parent;
            }
        }
        return true;
    }

    @Then("{string} is listed with no parent")
    public void noParent(String name) {
        checkSoon("", () -> list().parentOf(name), "Parent of " + name);
    }

    @Then("{string} is listed under {string}")
    public void under(String name, String parent) {
        checkSoon(parent, () -> list().parentOf(name), "Parent of " + name);
    }

    @Then("every category row has Edit and Delete actions")
    public void actions() {
        Check.isTrue(list().everyRowHasEditAndDelete(), "A row has no Edit or Delete action");
    }

    @Then("the category search box is empty")
    public void emptySearch() {
        checkSoon("", () -> list().searchText(), "Search box");
    }

    @Then("the parent category options include {string}")
    public void optionsInclude(String name) {
        checkSoon(true, () -> form().parentOptions().contains(name), "Parent options include " + name);
    }

    @Then("the parent category options exclude {string}")
    public void optionsExclude(String name) {
        checkSoon(false, () -> form().parentOptions().contains(name), "Parent options exclude " + name);
    }

    @Then("the category count is unchanged")
    public void countUnchanged() {
        Check.areEqual(rememberedCount, apiSteps.totalCategoryCount(), "Total category count");
    }

    @Then("the category page path is {string}")
    public void checkPath(String expected) {
        checkSoon(expected, this::path, "Page address");
    }

    @Then("the category page shows {string}")
    public void shows(String text) {
        checkSoon(true, () -> list().showsText(text), "Shown: " + text);
    }
}
