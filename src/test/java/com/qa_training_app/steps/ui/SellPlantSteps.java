package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.NavigationMenu;
import com.qa_training_app.pages.SalesListPage;
import com.qa_training_app.pages.SellPlantPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;

/** Steps for the Sell Plant page. */
public class SellPlantSteps {

    private final SalesContext context;
    private final NavigationMenu menu;
    private final SalesListPage salesListPage;
    private final SellPlantPage sellPlantPage;

    public SellPlantSteps(SalesContext context) {
        this.context = context;
        menu = new NavigationMenu(context.page());
        salesListPage = new SalesListPage(context.page());
        sellPlantPage = new SellPlantPage(context.page());
    }

    @When("the Admin opens the Sell Plant page")
    public void openSellPlantPage() {
        menu.clickSales();
        salesListPage.waitUntilOpen();
        salesListPage.clickSellPlant();
        sellPlantPage.waitUntilOpen();
        context.log("Sell Plant page opened. Plant dropdown: " + sellPlantPage.plants());
    }

    @When("the Admin reloads the Sell Plant page")
    public void reloadSellPlantPage() {
        sellPlantPage.reload();
        context.log("Sell Plant page reloaded. Plant dropdown: " + sellPlantPage.plants());
    }

    @When("the Admin sells {string} with quantity {string} on the page")
    public void sell(String plant, String quantity) {
        sellPlantPage.selectPlant(plant);
        sellPlantPage.enterQuantity(quantity);
        sellPlantPage.clickSell();
    }

    @When("the Admin tries to sell {string} with quantity {string}")
    public void tryToSell(String plant, String quantity) {
        sell(plant, quantity);
        waitForErrors();
    }

    @When("the Admin tries to sell no plant with quantity {string}")
    public void tryToSellNoPlant(String quantity) {
        sellPlantPage.enterQuantity(quantity);
        sellPlantPage.clickSell();
        waitForErrors();
    }

    private void waitForErrors() {
        sellPlantPage.waitForError();
        context.log("Error below Plant: \"" + sellPlantPage.plantError()
                + "\". Error below Quantity: \"" + sellPlantPage.quantityError() + "\"");
    }

    /** The database can hold more plants than the test needs, so we look only at the expected ones. */
    @Then("the Plant dropdown lists these plants in this order:")
    public void checkPlantsInOrder(List<String> expected) {
        List<String> shown = new ArrayList<>(sellPlantPage.plants());
        shown.retainAll(expected);
        Check.areEqual(expected, shown, "Plants in the dropdown");
    }

    @Then("the Plant dropdown does not list {string}")
    public void checkPlantNotListed(String plant) {
        for (String listed : sellPlantPage.plants()) {
            String name = listed;
            int stock = listed.indexOf(" (Stock:");
            if (stock >= 0) {
                name = listed.substring(0, stock);
            }
            Check.isTrue(!name.equalsIgnoreCase(plant), "The dropdown lists " + plant);
        }
    }

    @Then("the error below the Plant field is {string}")
    public void checkPlantError(String expected) {
        Check.areEqual(expected, sellPlantPage.plantError(), "Error below the Plant field");
    }

    @Then("the error below the Quantity field is {string}")
    public void checkQuantityError(String expected) {
        Check.areEqual(expected, sellPlantPage.quantityError(), "Error below the Quantity field");
    }

    @Then("there is no error below the Plant field")
    public void checkNoPlantError() {
        Check.areEqual("", sellPlantPage.plantError(), "Error below the Plant field");
    }

    @Then("there is no error below the Quantity field")
    public void checkNoQuantityError() {
        Check.areEqual("", sellPlantPage.quantityError(), "Error below the Quantity field");
    }

    @Then("the Admin is still on the Sell Plant page")
    public void checkStillOnSellPlantPage() {
        Check.isTrue(sellPlantPage.isOpen(), "The Sell Plant page is no longer open");
    }
}
