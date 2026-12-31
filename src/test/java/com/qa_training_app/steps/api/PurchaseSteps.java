package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.PurchaseApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.time.Instant;

/** The Java code behind buy_info.feature and purchase.feature. */
public class PurchaseSteps {

    private final TestContext context;
    private final TestPlants plants;
    private APIResponse response;
    private int purchasesBefore;
    private int salesBefore;

    public PurchaseSteps(TestContext context, TestPlants plants) {
        this.context = context;
        this.plants = plants;
    }

    @Given("the shop sells {string} at {string} with a stock of {int}")
    public void preparePlant(String name, String price, int stock) {
        plants.prepare(name, price, stock);
    }

    @When("I request the buy-info of {string}")
    public void requestBuyInfo(String name) {
        response = new PurchaseApi(context.request).buyInfo(plants.idOf(name));
    }

    @When("I request the buy-info of the plant with ID {long}")
    public void requestBuyInfoById(long id) {
        response = new PurchaseApi(context.request).buyInfo(id);
    }

    @Then("the purchase response has status {int} and the message {string}")
    public void checkResponse(int status, String message) {
        Check.areEqual(status, response.status(), "Status code");
        Check.areEqual(status < 400, Json.body(response).get("success").getAsBoolean(), "Success");
        Check.areEqual(message, Json.body(response).get("message").getAsString(), "Message");
    }

    @Then("the buy-info shows {string} at {string} with a stock of {int}")
    public void checkBuyInfo(String name, String price, int stock) {
        JsonObject data = Json.body(response).getAsJsonObject("data");
        Check.areEqual(name, data.get("plantName").getAsString(), "Plant name");
        Check.isTrue(new BigDecimal(price).compareTo(data.get("unitPrice").getAsBigDecimal()) == 0,
                "Unit price: expected <" + price + "> but was <" + data.get("unitPrice") + ">");
        Check.areEqual(stock, data.get("availableStock").getAsInt(), "Available stock");
        Check.areEqual(stock == 0, data.get("outOfStock").getAsBoolean(), "Out of stock");
    }

    @Then("the purchase response contains no data")
    public void checkNoData() {
        JsonObject body = Json.body(response);
        Check.isTrue(!body.has("data") || body.get("data").isJsonNull(),
                "The rejected request returned data: " + response.text());
    }

    @When("I buy {int} of {string}")
    public void buy(int quantity, String name) {
        rememberCounts();
        response = new PurchaseApi(context.request).buy(plants.idOf(name), quantity);
    }

    @When("I try to buy {string} without a quantity")
    public void buyWithoutQuantity(String name) {
        rememberCounts();
        response = new PurchaseApi(context.request).buyWithoutQuantity(plants.idOf(name));
    }

    @Then("the purchase shows {int} of {string} at {string} for a total of {string}")
    public void checkPurchase(int quantity, String name, String price, String total) {
        JsonObject data = Json.body(response).getAsJsonObject("data");
        Check.areEqual(name, data.get("plantName").getAsString(), "Plant name");
        Check.areEqual(quantity, data.get("quantity").getAsInt(), "Quantity");
        checkAmount(price, data.get("unitPrice").getAsBigDecimal(), "Unit price");
        checkAmount(total, data.get("totalPrice").getAsBigDecimal(), "Total price");
    }

    @Then("the purchase date is in UTC")
    public void checkPurchaseDate() {
        String date = Json.body(response).getAsJsonObject("data").get("purchaseDate").getAsString();
        Check.isTrue(date.endsWith("Z"), "The purchase date does not end in Z: " + date);
        Instant.parse(date); // fails if the date is not in ISO 8601 format
    }

    @Then("the purchase error for the quantity is {string}")
    public void checkQuantityError(String message) {
        JsonObject errors = Json.body(response).getAsJsonObject("errors");
        Check.isTrue(errors != null && errors.has("quantity"),
                "No error was returned for the quantity: " + response.text());
        Check.areEqual(message, errors.get("quantity").getAsString(), "Quantity error");
    }

    @Then("the remaining stock of {string} is {int}")
    public void checkRemainingStock(String name, int stock) {
        APIResponse buyInfo = new PurchaseApi(context.request).buyInfo(plants.idOf(name));
        Check.areEqual(200, buyInfo.status(), "Buy-info status");
        JsonObject data = Json.body(buyInfo).getAsJsonObject("data");
        Check.areEqual(stock, data.get("availableStock").getAsInt(), "Available stock of " + name);
        Check.areEqual(stock == 0, data.get("outOfStock").getAsBoolean(), "Out of stock");
    }

    @Then("no purchase or sale was created")
    public void checkNothingCreated() {
        Check.areEqual(purchasesBefore, countPurchases(), "Number of purchases");
        Check.areEqual(salesBefore, plants.countSales(), "Number of sales");
    }

    private void rememberCounts() {
        purchasesBefore = countPurchases();
        salesBefore = plants.countSales();
    }

    private int countPurchases() {
        APIResponse list = new PurchaseApi(context.request).list();
        Check.areEqual(200, list.status(), "Purchase list status");
        return Json.body(list).getAsJsonObject("data").get("totalElements").getAsInt();
    }

    /** Compares amounts by value, so that 8 and 8.00 are equal. */
    private static void checkAmount(String expected, BigDecimal actual, String what) {
        Check.isTrue(new BigDecimal(expected).compareTo(actual) == 0,
                what + ": expected <" + expected + "> but was <" + actual + ">");
    }
}