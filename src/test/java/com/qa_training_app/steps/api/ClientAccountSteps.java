package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.ClientAccountApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.Map;

/** The Java code behind client_account.feature. */
public class ClientAccountSteps {

    private final TestContext context;
    private APIResponse response;

    public ClientAccountSteps(TestContext context) {
        this.context = context;
    }

    @When("I request my account details")
    public void requestAccount() {
        response = new ClientAccountApi(context.request).me();
    }

    @Then("the account response has status {int}")
    public void checkStatus(int status) {
        Check.areEqual(status, response.status(), "Status code");
        Check.areEqual(true, body().get("success").getAsBoolean(), "Success");
    }

    @Then("the account details are:")
    public void checkDetails(Map<String, String> expected) {
        JsonObject data = body().getAsJsonObject("data");
        for (Map.Entry<String, String> field : expected.entrySet()) {
            Check.isTrue(data.has(field.getKey()), "Missing field: " + field.getKey());
            Check.areEqual(field.getValue(), data.get(field.getKey()).getAsString(), field.getKey());
        }
    }

    @Then("the account response contains no password data")
    public void checkNoPassword() {
        for (String field : body().getAsJsonObject("data").keySet()) {
            Check.isTrue(!field.toLowerCase().contains("password"), "Password field returned: " + field);
        }
        // Spring usually stores passwords as BCrypt hashes, which start with $2
        Check.isTrue(!response.text().contains("$2"), "The response contains a password hash");
    }

    private JsonObject body() {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }
}