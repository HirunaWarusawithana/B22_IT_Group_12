package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;

/** Assertions on the common response format (SRS 4.5), shared by all API features. */
public class ApiResponseSteps {

    private final TestContext context;

    public ApiResponseSteps(TestContext context) {
        this.context = context;
    }

    @Then("the request succeeds with status {int}")
    public void checkSuccess(int status) {
        checkStatus(status, "true");
    }

    @Then("the request is refused with status {int}")
    public void checkRefused(int status) {
        checkStatus(status, "false");
    }

    @Then("the response message is {string}")
    public void checkMessage(String expected) {
        Check.areEqual(expected, Json.text(body(), "message"), "Response message");
    }

    @Then("the response has an error message")
    public void checkHasMessage() {
        String message = Json.text(body(), "message");
        Check.isTrue(message != null && !message.isBlank(), "The response has no message");
    }

    @Then("the error for the field {string} is {string}")
    public void checkFieldError(String field, String expected) {
        Check.isTrue(body().has("errors"), "The response has no field errors: " + context.response.text());
        Check.areEqual(expected, Json.text(body().getAsJsonObject("errors"), field), "Error for " + field);
    }

    @Then("the response contains no data")
    public void checkNoData() {
        Check.isTrue(!Json.hasData(body()), "The response contains data: " + context.response.text());
    }

    @Then("the response contains a token")
    public void checkToken() {
        Check.isTrue(Json.hasToken(body()), "The response has no token");
    }

    @Then("the response contains no token")
    public void checkNoToken() {
        Check.isTrue(!Json.hasToken(body()), "The response contains a token");
    }

    private void checkStatus(int status, String success) {
        Check.areEqual(status, context.response.status(), "Status code of " + context.response.text());
        Check.areEqual(success, Json.text(body(), "success"), "Value of success");
    }

    private JsonObject body() {
        return Json.bodyOf(context.response);
    }
}
