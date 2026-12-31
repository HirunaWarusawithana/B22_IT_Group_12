package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.PurchaseApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** The Java code behind access_rules.feature. */
public class AccessRulesSteps {

    private final TestContext context;
    private APIResponse response;
    private int purchasesBefore;

    public AccessRulesSteps(TestContext context) {
        this.context = context;
    }

    @When("I request the Client purchase list without a token")
    public void listPurchasesWithoutToken() {
        response = new PurchaseApi(context.request).list();
    }

    @Then("the access response has status {int} and the message {string}")
    public void checkRejected(int status, String message) {
        Check.areEqual(status, response.status(), "Status code");
        Check.areEqual(false, body().get("success").getAsBoolean(), "Success");
        Check.areEqual(message, body().get("message").getAsString(), "Message");
    }

    @Then("the access response contains no data")
    public void checkNoData() {
        boolean hasData = body().has("data") && !body().get("data").isJsonNull();
        Check.isTrue(!hasData, "The rejected request returned data: " + response.text());
    }

    @When("I send a DELETE request to the Client purchase endpoint")
    public void sendDelete() {
        response = new PurchaseApi(context.request).deleteAll();
    }

    @When("I send the purchase {string} as plain text")
    public void sendPlainText(String text) {
        purchasesBefore = countPurchases();
        response = new PurchaseApi(context.request).createAsPlainText(text);
    }

    @Then("the number of purchases has not changed")
    public void checkNoPurchaseCreated() {
        Check.areEqual(purchasesBefore, countPurchases(), "Number of purchases");
    }

    private int countPurchases() {
        APIResponse list = new PurchaseApi(context.request).list();
        Check.areEqual(200, list.status(), "Purchase list status");
        return JsonParser.parseString(list.text()).getAsJsonObject()
                .getAsJsonObject("data").get("totalElements").getAsInt();
    }

    private JsonObject body() {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }
}