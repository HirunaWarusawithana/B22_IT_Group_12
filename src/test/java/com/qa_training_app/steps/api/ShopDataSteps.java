package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.ShopData;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.Map;

/** Steps that prepare the plants and check them on the server. The UI features use them too. */
public class ShopDataSteps {

    private final SalesContext context;
    private final ShopData shop;

    public ShopDataSteps(SalesContext context, ShopData shop) {
        this.context = context;
        this.shop = shop;
    }

    @Given("these plants are in the shop:")
    public void setPlants(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            shop.setPlant(row.get("plant"), new BigDecimal(row.get("price")), Integer.parseInt(row.get("quantity")));
        }
    }

    @When("the Admin changes the price of {string} to {bigdecimal}")
    public void changePrice(String plant, BigDecimal newPrice) {
        shop.changePrice(plant, newPrice);
    }

    @Then("the stock of {string} is {int}")
    public void checkStock(String name, int expected) {
        JsonObject plant = shop.plant(name);
        context.log("The server returns quantity " + plant.get("quantity") + " for " + name);
        Check.areEqual(expected, plant.get("quantity").getAsInt(), "Stock of " + name);
    }

    @Then("the price of {string} is {bigdecimal}")
    public void checkPrice(String name, BigDecimal expected) {
        JsonObject plant = shop.plant(name);
        context.log("The server returns price " + plant.get("price") + " for " + name);
        BigDecimal actual = plant.get("price").getAsBigDecimal();
        Check.isTrue(expected.compareTo(actual) == 0,
                "Price of " + name + ": expected <" + expected + "> but was <" + actual + ">");
    }

    @Then("no sale is created")
    public void checkNoSaleCreated() {
        int before = shop.numberOfSalesAtStart();
        int after = shop.numberOfSales();
        context.log("Number of sales before and after: " + before + " and " + after);
        Check.areEqual(before, after, "Number of sales");
    }
}
