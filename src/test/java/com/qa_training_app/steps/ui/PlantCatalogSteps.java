package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.PlantCatalogPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Step definitions for the Plant Catalog page (SRS 7.3). */
public class PlantCatalogSteps {

    private final TestContext context;
    private PlantCatalogPage catalogPage;

    public PlantCatalogSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the plant catalog as a guest")
    public void openCatalog() {
        catalogPage = new PlantCatalogPage(context.page);
        catalogPage.open();
    }

    @When("I search for the plant {string}")
    public void searchForPlant(String plant) {
        catalogPage.search(plant);
    }

    @When("I filter by the category {string}")
    public void filterByCategory(String category) {
        catalogPage.filterByCategory(category);
    }

    @When("I sort by {string}")
    public void sortBy(String option) {
        catalogPage.sortBy(option);
    }

    @Then("the plants displayed include {string}")
    public void checkPlantsIncluded(String names) {
        List<String> displayed = catalogPage.getPlantNames();
        for (String name : names.split(",")) {
            Check.isTrue(displayed.contains(name.strip()), name.strip() + " is not displayed. Displayed: " + displayed);
        }
    }

    @Then("every displayed plant has {string} in its name")
    public void checkEveryName(String text) {
        for (String name : catalogPage.getPlantNames()) {
            Check.isTrue(name.toLowerCase().contains(text.toLowerCase()), name + " does not contain " + text);
        }
    }

    @Then("the category filter lists {string} with its sub-category {string}")
    public void checkCategoryFilter(String mainCategory, String subCategory) {
        Check.isTrue(catalogPage.categoryFilterLists(mainCategory, subCategory),
                "The filter does not list " + mainCategory + " with " + subCategory);
    }

    @Then("the catalog shows the message {string}")
    public void checkMessage(String expected) {
        Check.isTrue(catalogPage.showsMessage(expected), "Message not shown: " + expected);
    }

    @Then("the prices of at least {int} plants go from highest to lowest")
    public void checkPricesDescending(int minimum) {
        List<BigDecimal> actual = catalogPage.getAllPrices();
        Check.isTrue(actual.size() >= minimum, "Only " + actual.size() + " prices were found");

        List<BigDecimal> expected = new ArrayList<>(actual);
        expected.sort(Comparator.reverseOrder());
        Check.areEqual(expected, actual, "Order of the prices");
    }

    @Then("the plant {string} has the {word} badge {string}")
    public void checkBadge(String plant, String colour, String badge) {
        Check.isTrue(catalogPage.showsPlant(plant), "Plant not found in the catalog: " + plant);
        Check.isTrue(catalogPage.showsBadge(plant, badge), plant + " has no badge with the text: " + badge);
        Check.areEqual(colour, catalogPage.getBadgeColour(plant, badge), "Badge colour of " + plant);
    }

    @Then("the Buy button of {string} is {word}")
    public void checkBuyButton(String plant, String state) {
        Check.areEqual(state, catalogPage.getBuyButtonState(plant), "Buy button of " + plant);
    }
}
