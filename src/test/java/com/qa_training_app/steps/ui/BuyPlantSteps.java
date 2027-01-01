package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.BuyPlantPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** The Java code behind buy_plant.feature. */
public class BuyPlantSteps {

    private final TestContext context;
    private final TestPlants plants;
    private BuyPlantPage buyPlantPage;

    public BuyPlantSteps(TestContext context, TestPlants plants) {
        this.context = context;
        this.plants = plants;
    }

    /** One object for the whole scenario, because it counts the purchases that are sent. */
    private BuyPlantPage page() {
        if (buyPlantPage == null) {
            buyPlantPage = new BuyPlantPage(context.page);
        }
        return buyPlantPage;
    }

    @When("I enter the purchase quantity {string}")
    public void enterQuantity(String quantity) {
        page().enterQuantity(quantity);
        Check.areEqual(quantity, page().getQuantity(), "Quantity field");
    }

    @When("I click Confirm Purchase")
    public void confirm() {
        page().confirmPurchase();
    }

    @Then("the unit price is {string} and the available stock is {string}")
    public void checkPriceAndStock(String price, String stock) {
        Check.areEqual(price, page().getUnitPrice(), "Unit price");
        Check.areEqual(stock, page().getAvailableStock(), "Available stock");
    }

    @Then("the page now shows an available stock of {string}")
    public void checkNewStock(String stock) {
        page().waitForAvailableStock(stock);
        Check.areEqual(stock, page().getAvailableStock(), "Available stock");
    }

    @Then("the purchase quantity is {string}")
    public void checkQuantity(String quantity) {
        Check.areEqual(quantity, page().getQuantity(), "Quantity field");
    }

    @Then("the total price is {string}")
    public void checkTotal(String total) {
        Check.areEqual(total, page().getTotalPrice(), "Total price");
    }

    @Then("I can confirm the purchase")
    public void checkCanConfirm() {
        Check.isTrue(page().canConfirm(), "Confirm Purchase is disabled");
    }

    @Then("I cannot confirm the purchase")
    public void checkCannotConfirm() {
        Check.isTrue(!page().canConfirm(), "Confirm Purchase is enabled");
    }

    @Then("the error below the purchase quantity is {string}, shown in red")
    public void checkQuantityError(String message) {
        Check.areEqual(message, page().getQuantityError(), "Error below the Quantity field");
        Check.isTrue(page().showsQuantityErrorInRed(), "The error is not red");
    }

    @Then("a yellow banner in the card says {string}")
    public void checkBanner(String message) {
        Check.areEqual(message, page().getOutOfStockBanner(), "Out-of-stock banner");
        Check.isTrue(page().showsYellowBanner(), "The banner is not yellow");
    }

    @Then("no purchase was sent to the server")
    public void checkNothingSent() {
        Check.areEqual(0, page().getPurchaseRequests(), "Purchases sent by the page");
    }

    @Then("the shop still/now has {int} of {string}")
    public void checkShopStock(int stock, String plant) {
        Check.areEqual(stock, plants.stockOf(plant), "Stock of " + plant);
    }
}