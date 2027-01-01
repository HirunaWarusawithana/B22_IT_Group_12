package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.PlantCatalogPage;
import com.qa_training_app.pages.PlantDetailsPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Step definitions for the Plant Details page (SRS 7.4). */
public class PlantDetailsSteps {

    private final TestContext context;
    private PlantDetailsPage detailsPage;

    public PlantDetailsSteps(TestContext context) {
        this.context = context;
    }

    @When("I open the plant details page with the id {int}")
    public void openDetailsById(int plantId) {
        detailsPage = new PlantDetailsPage(context.page);
        detailsPage.open(String.valueOf(plantId));
    }

    @When("I open the details of the plant {string}")
    public void openDetailsFromCatalog(String plant) {
        new PlantCatalogPage(context.page).openDetails(plant);
        detailsPage = new PlantDetailsPage(context.page);
        Check.isTrue(detailsPage.showsPlant(plant), "The details page did not open for: " + plant);
    }

    @Then("the details page shows {string} and no plant details")
    public void checkNotFound(String message) {
        Check.isTrue(detailsPage.showsMessage(message), "Message not shown: " + message);
        Check.isTrue(!detailsPage.showsPlantDetails(), "The page still shows plant details");
    }

    @Then("the details page shows the text {string}")
    public void checkText(String text) {
        Check.isTrue(detailsPage.showsMessage(text), "Text not shown: " + text);
    }

    @Then("the details page shows the {word} badge {string}")
    public void checkBadge(String colour, String badge) {
        Check.isTrue(detailsPage.showsBadge(badge), "The details page has no badge with the text: " + badge);
        Check.areEqual(colour, detailsPage.getBadgeColour(badge), "Badge colour");
    }

    @Then("the Buy button on the details page is {word}")
    public void checkBuyButton(String state) {
        Check.areEqual(state, detailsPage.getBuyButtonState(), "Buy button on the details page");
    }
}
