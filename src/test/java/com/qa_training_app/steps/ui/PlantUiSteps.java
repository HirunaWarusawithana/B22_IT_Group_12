package com.qa_training_app.steps.ui;

import com.qa_training_app.config.Config;
import com.qa_training_app.pages.AdminLoginPage;
import com.qa_training_app.pages.AdminMenu;
import com.qa_training_app.pages.PlantFormPage;
import com.qa_training_app.pages.PlantsPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.LinkedHashSet;
import java.util.Set;

/**(M2 - Plant Management). */
public class PlantUiSteps {

    private final TestContext context;
    private PlantsPage plantsPage;
    private PlantFormPage formPage;
    private final List<String> namesOnAllPages = new ArrayList<>();
    private int totalInSummary;

    public PlantUiSteps(TestContext context) {
        this.context = context;
    }

    private static List<String> splitList(String text) {
        return Arrays.asList(text.split(",\\s*"));
    }

    // ---------- Login and navigation ----------

    @Given("the admin is logged in to the Admin App")
    public void logInToAdminApp() {
        AdminLoginPage loginPage = new AdminLoginPage(context.page);
        loginPage.open();
        loginPage.logIn(Config.adminUsername(), Config.adminPassword());
    }

    @When("I open the Plants page from the navigation menu")
    public void openPlantsPage() {
        new AdminMenu(context.page).openPlants();
        plantsPage = new PlantsPage(context.page);
    }

    @Then("the Plants page is open at {string}")
    public void checkPlantsPath(String expected) {
        Check.areEqual(expected, plantsPage.getCurrentPath(), "Page address");
    }

    // ---------- Search and filter ----------

    @When("I search the plant list for {string}")
    public void searchPlants(String text) {
        plantsPage.search(text);
    }

    @When("I filter the plant list by the category {string}")
    public void filterByCategory(String option) {
        plantsPage.filterByCategory(option);
    }

    // ---------- The list ----------

    @Then("the plant list has the columns {string}")
    public void checkColumns(String expected) {
        Check.areEqual(splitList(expected), plantsPage.getColumnNames(), "Columns");
    }

    @Then("the plants on the page are listed in ascending order of name")
    public void checkAscendingOrder() {
        List<String> names = plantsPage.getPlantNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        Check.areEqual(sorted, names, "Order of the plants");
    }

    @Then("{string} is listed before {string}")
    public void checkListedBefore(String first, String second) {
        List<String> names = plantsPage.getPlantNames();
        Check.isTrue(names.contains(first), first + " is not on the page: " + names);
        Check.isTrue(names.contains(second), second + " is not on the page: " + names);
        Check.isTrue(names.indexOf(first) < names.indexOf(second),
                first + " should come before " + second + " in " + names);
    }

    @Then("the category filter shows {string}")
    public void checkSelectedCategory(String expected) {
        Check.areEqual(expected, plantsPage.getSelectedCategory(), "Selected category");
    }

    @Then("only plants whose name contains {string} are listed")
    public void checkOnlyMatchingNames(String text) {
        List<String> names = plantsPage.getPlantNames();
        Check.isTrue(!names.isEmpty(), "No plants are listed");
        for (String name : names) {
            Check.isTrue(name.toLowerCase().contains(text.toLowerCase()),
                    name + " does not contain " + text + ". Listed: " + names);
        }
    }

    @Then("the plant list includes {string}")
    public void checkListIncludes(String name) {
        List<String> names = plantsPage.getPlantNames();
        Check.isTrue(names.contains(name), name + " is not listed: " + names);
    }

    @Then("the plant list does not include {string}")
    public void checkListExcludes(String name) {
        List<String> names = plantsPage.getPlantNames();
        Check.isTrue(!names.contains(name), name + " should not be listed: " + names);
    }

    @Then("every plant on the page belongs to the main category {string}")
    public void checkMainCategories(String main) {
        for (String shown : plantsPage.getMainCategories()) {
            Check.areEqual(main, shown, "Main category");
        }
    }

    @Then("the plant list shows the message {string}")
    public void checkEmptyMessage(String text) {
        Check.isTrue(plantsPage.showsEmptyMessage(text), "Message not shown: " + text);
    }

    @Then("no plant rows are shown")
    public void checkNoRows() {
        Check.areEqual(0, plantsPage.countPlantRows(), "Number of plant rows");
    }

    @Then("the plant list summary is empty")
    public void checkSummaryEmpty() {
        Check.areEqual("", plantsPage.getSummaryText(), "Summary line");
    }

    // ---------- One row ----------

    @Then("the row for {string} shows category {string} under {string}, price {string} and quantity {string}")
    public void checkRow(String name, String sub, String main, String price, String quantity) {
        Check.areEqual(sub, plantsPage.subCategoryOf(name), "Sub-category of " + name);
        Check.areEqual(main, plantsPage.mainCategoryOf(name), "Main category of " + name);
        Check.areEqual(price, plantsPage.priceOf(name), "Price of " + name);
        Check.areEqual(quantity, plantsPage.quantityOf(name), "Quantity of " + name);
    }

    @Then("the row for {string} has Edit and Delete actions")
    public void checkActions(String name) {
        Check.isTrue(plantsPage.hasEditAndDeleteActions(name), "Edit or Delete is missing on " + name);
    }

    @Then("the row for {string} shows price {string}")
    public void checkPrice(String name, String expected) {
        Check.areEqual(expected, plantsPage.priceOf(name), "Price of " + name);
    }

    @Then("the row for {string} shows quantity {string} with a Low badge")
    public void checkLowBadgeShown(String name, String quantity) {
        Check.areEqual(quantity, plantsPage.quantityOf(name), "Quantity of " + name);
        Check.isTrue(plantsPage.hasLowBadge(name), "No Low badge next to " + name);
    }

    @Then("the row for {string} shows quantity {string} without a Low badge")
    public void checkLowBadgeNotShown(String name, String quantity) {
        Check.areEqual(quantity, plantsPage.quantityOf(name), "Quantity of " + name);
        Check.isTrue(!plantsPage.hasLowBadge(name), "A Low badge is shown next to " + name);
    }

    // ---------- Add Plant form ----------

    @When("I click the Add Plant button")
    public void clickAddPlant() {
        plantsPage.clickAddPlant();
        formPage = new PlantFormPage(context.page);
    }

    @Then("the Add Plant page is open at {string}")
    public void checkFormPath(String expected) {
        Check.areEqual(expected, formPage.getCurrentPath(), "Page address");
    }

    @Then("the form title is {string}")
    public void checkFormTitle(String expected) {
        Check.areEqual(expected, formPage.getTitle(), "Page title");
    }

    @Then("the form has the fields {string}")
    public void checkFormFields(String expected) {
        Check.areEqual(splitList(expected), formPage.getFieldLabels(), "Form fields");
    }

    @Then("all form fields are empty")
    public void checkFormEmpty() {
        Check.isTrue(formPage.allFieldsEmpty(), "A form field is not empty");
    }

    @Then("the category dropdown lists {string}")
    public void checkCategoryOptionsListed(String expected) {
        List<String> options = formPage.getCategoryOptions();
        for (String option : splitList(expected)) {
            Check.isTrue(options.contains(option), option + " is not in the dropdown: " + options);
        }
    }

    @Then("the category dropdown does not list {string}")
    public void checkCategoryOptionsNotListed(String expected) {
        List<String> options = formPage.getCategoryOptions();
        for (String option : splitList(expected)) {
            Check.isTrue(!options.contains(option), option + " should not be in the dropdown: " + options);
        }
    }

    @When("I enter plant name {string}, category {string}, price {string} and quantity {string}")
    public void fillForm(String name, String category, String price, String quantity) {
        formPage.fillIn(name, category, price, quantity);
    }

    @When("I save the plant")
    public void savePlant() {
        formPage.save();
    }

    @Then("I am taken back to the Plants page")
    public void checkBackOnPlantsPage() {
        plantsPage = new PlantsPage(context.page);
        plantsPage.waitUntilOpen();
        Check.areEqual("/admin/plants", plantsPage.getCurrentPath(), "Page address");
    }

    @Then("the error {string} is shown below the {string} field")
    public void checkFieldError(String expected, String field) {
        Check.areEqual(expected, formPage.errorBelow(field), "Error below " + field);
    }

    @Then("I stay on the Add Plant page")
    public void checkStillOnAddPage() {
        Check.areEqual("/admin/plants/add", formPage.getCurrentPath(), "Page address");
    }

    // ---------- Messages and Delete ----------

    @Then("the Plants page shows the message {string}")
    public void checkAlert(String message) {
        Check.isTrue(plantsPage.showsAlert(message), "Message not shown: " + message);
    }

    @When("I click Delete on the row for {string}")
    public void clickDelete(String name) {
        plantsPage.clickDelete(name);
    }

    @Then("a confirmation prompt asks {string}")
    public void checkConfirmMessage(String expected) {
        Check.areEqual(expected, plantsPage.getConfirmMessage(), "Confirmation message");
    }

    @When("I confirm the delete")
    public void confirmDelete() {
        plantsPage.confirmDelete();
    }

        // ---------- Pagination ----------

    @When("I go through every page of the plant list")
    public void readEveryPage() {
        totalInSummary = plantsPage.getTotalFromSummary();
        namesOnAllPages.addAll(plantsPage.getPlantNames());
        for (int pages = 1; pages < 50 && plantsPage.goToNextPage(); pages++) {
            namesOnAllPages.addAll(plantsPage.getPlantNames());
        }
    }

    @Then("every plant in the summary total is shown on exactly one page")
    public void checkEveryPlantShownOnce() {
        Set<String> unique = new LinkedHashSet<>(namesOnAllPages);
        Check.areEqual(namesOnAllPages.size(), unique.size(), "Plants shown on more than one page: " + namesOnAllPages);
        Check.areEqual(totalInSummary, unique.size(), "Plants shown across all pages " + namesOnAllPages);
    }
}