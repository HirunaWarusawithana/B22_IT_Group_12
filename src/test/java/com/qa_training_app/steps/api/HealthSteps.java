package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.HealthApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HealthSteps {

    private final TestContext context;
    private APIResponse response;

    public HealthSteps(TestContext context) {
        this.context = context;
    }

    @When("I request the health status without a token")
    public void requestHealth() {
        response = new HealthApi(context.request).getHealth();
    }

    @Then("the health response has status {int} and the message {string}")
    public void checkResponse(int status, String message) {
        Check.areEqual(status, response.status(), "Status code");
        Check.areEqual(true, body().get("success").getAsBoolean(), "Success");
        Check.areEqual(message, body().get("message").getAsString(), "Message");
    }

    @Then("the application status is {string} and the database status is {string}")
    public void checkStatuses(String application, String database) {
        JsonObject data = body().getAsJsonObject("data");
        Check.areEqual(application, data.get("status").getAsString(), "Application status");
        Check.areEqual(database, data.get("database").getAsString(), "Database status");
    }

    private JsonObject body() {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }
}