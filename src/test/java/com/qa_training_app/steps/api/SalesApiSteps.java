package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.qa_training_app.api.PurchasesApi;
import com.qa_training_app.api.SalesApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.SalesJson;
import com.qa_training_app.utils.ShopData;
import com.qa_training_app.utils.SriLankaDate;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/** Steps that sell, buy, list and delete sales through the API. */
public class SalesApiSteps {

    private final SalesContext context;
    private final ShopData shop;
    private final SalesApi salesApi;

    /** The IDs of the sales this scenario made, by plant name. */
    private final Map<String, Long> saleIds = new HashMap<>();

    public SalesApiSteps(SalesContext context, ShopData shop) {
        this.context = context;
        this.shop = shop;
        this.salesApi = new SalesApi(context.adminRequest());
    }

    // Sell and buy

    @When("the Admin sells {bigdecimal} of {string}")
    public void sell(BigDecimal quantity, String plant) {
        context.setResponse(salesApi.createSale(shop.plantId(plant), quantity));
    }

    @When("the Admin sells {bigdecimal} of the plant with ID {long}")
    public void sellById(BigDecimal quantity, long plantId) {
        context.setResponse(salesApi.createSale(plantId, quantity));
    }

    @When("the Client buys {int} of {string}")
    public void buy(int quantity, String plant) {
        context.setResponse(new PurchasesApi(context.clientRequest()).buyPlant(shop.plantId(plant), quantity));
    }

    @Given("the Admin sold {int} of {string}")
    public void sellBeforeTheTest(int quantity, String plant) {
        sell(BigDecimal.valueOf(quantity), plant);
        rememberNewSale(plant);
    }

    @Given("the Client bought {int} of {string}")
    public void buyBeforeTheTest(int quantity, String plant) {
        buy(quantity, plant);
        rememberNewSale(plant);
    }

    private void rememberNewSale(String plant) {
        checkStatusCode(201);
        saleIds.put(plant, SalesJson.data(context.response()).get("id").getAsLong());
    }

    // List and delete

    @When("the Admin searches the sales for {string}")
    public void search(String text) {
        context.setResponse(salesApi.searchSales(text));
    }

    @When("the Admin filters the sales from today to today")
    public void filterToday() {
        filter(SriLankaDate.today(), SriLankaDate.today());
    }

    @When("the Admin filters the sales from {string} to {string}")
    public void filter(String from, String to) {
        context.log("Filter: soldFrom " + from + ", soldTo " + to);
        context.setResponse(salesApi.salesBetween(from, to));
    }

    @When("the Admin deletes the sale of {string}")
    public void delete(String plant) {
        context.setResponse(salesApi.deleteSale(saleIds.get(plant)));
    }

    // Check the response

    @Then("the status code is {int}")
    public void checkStatusCode(int expected) {
        Check.areEqual(expected, context.response().status(), "Status code");
    }

    @Then("the message is {string}")
    public void checkMessage(String expected) {
        Check.areEqual(expected, SalesJson.message(context.response()), "Message");
    }

    @Then("the error for {string} is {string}")
    public void checkFieldError(String field, String expected) {
        JsonObject errors = Json.body(context.response()).getAsJsonObject("errors");
        Check.isTrue(errors != null && errors.has(field), "The response has no error for " + field);
        Check.areEqual(expected, errors.get(field).getAsString(), "Error for " + field);
    }

    @Then("the new sale has these values:")
    public void checkNewSale(DataTable expected) {
        checkSale(expected.asMaps().get(0), SalesJson.data(context.response()));
    }

    @Then("the sold date is in UTC")
    public void checkSoldDateIsUtc() {
        String soldDate = SalesJson.data(context.response()).get("soldDate").getAsString();
        Check.isTrue(soldDate.endsWith("Z"), "Sold date " + soldDate + " does not end with Z");
    }

    @Then("the list shows the sale of {string} with these values:")
    public void checkSaleInList(String plant, DataTable expected) {
        JsonObject sale = findInList(saleIds.get(plant));
        Check.isTrue(sale != null, "The list does not show sale " + saleIds.get(plant) + " of " + plant);
        checkSale(expected.asMaps().get(0), sale);
    }

    @Then("the list does not show the sale of {string}")
    public void checkSaleNotInList(String plant) {
        Check.isTrue(findInList(saleIds.get(plant)) == null,
                "The list shows sale " + saleIds.get(plant) + " of " + plant);
    }

    @Then("the list is empty")
    public void checkListIsEmpty() {
        Check.areEqual(0, SalesJson.content(context.response()).size(), "Number of sales in the list");
        Check.areEqual(0, SalesJson.data(context.response()).get("totalElements").getAsInt(), "Total number of sales found");
    }

    private void checkSale(Map<String, String> expected, JsonObject sale) {
        Check.areEqual(expected.get("plantName"), sale.get("plantName").getAsString(), "Plant");
        Check.areEqual(Integer.valueOf(expected.get("quantity")), sale.get("quantity").getAsInt(), "Quantity");
        checkAmount(expected.get("unitPrice"), sale.get("unitPrice").getAsBigDecimal(), "Unit price");
        checkAmount(expected.get("totalPrice"), sale.get("totalPrice").getAsBigDecimal(), "Total price");
        Check.areEqual(expected.get("customer"), sale.get("customer").getAsString(), "Customer");
    }

    /** Amounts are compared by value, so 12.5 and 12.50 are equal. */
    private void checkAmount(String expected, BigDecimal actual, String what) {
        Check.isTrue(new BigDecimal(expected).compareTo(actual) == 0,
                what + ": expected <" + expected + "> but was <" + actual + ">");
    }

    private JsonObject findInList(long saleId) {
        JsonArray sales = SalesJson.content(context.response());
        for (JsonElement sale : sales) {
            if (sale.getAsJsonObject().get("id").getAsLong() == saleId) {
                return sale.getAsJsonObject();
            }
        }
        return null;
    }
}
