package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.NavigationMenu;
import com.qa_training_app.pages.PlantsListPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Steps for the Plants list page. */
public class PlantsListSteps {

    private final SalesContext context;
    private final NavigationMenu menu;
    private final PlantsListPage plantsListPage;

    public PlantsListSteps(SalesContext context) {
        this.context = context;
        menu = new NavigationMenu(context.page());
        plantsListPage = new PlantsListPage(context.page());
    }

    @When("the Admin opens the Plants list page")
    public void openPlantsList() {
        menu.clickPlants();
        plantsListPage.waitUntilOpen();
    }

    @Then("{string} shows quantity {string} with a Low badge")
    public void checkLowBadge(String plant, String quantity) {
        findPlant(plant);
        Check.areEqual(quantity, plantsListPage.quantity(plant), "Quantity of " + plant);
        Check.isTrue(plantsListPage.hasLowBadge(plant), plant + " has no Low badge");
    }

    @Then("{string} shows quantity {string} without a Low badge")
    public void checkNoLowBadge(String plant, String quantity) {
        findPlant(plant);
        Check.areEqual(quantity, plantsListPage.quantity(plant), "Quantity of " + plant);
        Check.isTrue(!plantsListPage.hasLowBadge(plant), plant + " has a Low badge, but should not");
    }

    private void findPlant(String plant) {
        plantsListPage.find(plant);
        context.log(plant + ": quantity " + plantsListPage.quantity(plant)
                + ", Low badge: " + plantsListPage.hasLowBadge(plant));
    }
}
