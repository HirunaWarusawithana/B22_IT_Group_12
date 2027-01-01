package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AuthApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.HashMap;
import java.util.Map;

/** Step definitions for the registration and login endpoints. */
public class RegistrationApiSteps {

    private static final String VALID_PASSWORD = "Secret@123";

    // Unique per scenario, because Cucumber creates a new instance for each one
    private final String username = "api_" + System.currentTimeMillis();
    private final String email = username + "@example.com";

    private final TestContext context;

    public RegistrationApiSteps(TestContext context) {
        this.context = context;
    }

    @Given("a client is already registered")
    public void registerFirstClient() {
        APIResponse response = auth().register(validDetails());
        Check.areEqual(201, response.status(), "Status code of the first registration");
    }

    @When("I send a registration request with valid details")
    public void registerValid() {
        context.response = auth().register(validDetails());
    }

    @When("I send a registration request without the field {string}")
    public void registerWithout(String field) {
        Map<String, String> details = validDetails();
        details.remove(field);
        context.response = auth().register(details);
    }

    @When("I send a registration request with password {string} and confirmPassword {string}")
    public void registerWithPasswords(String password, String confirmPassword) {
        Map<String, String> details = validDetails();
        details.put("password", password);
        details.put("confirmPassword", confirmPassword);
        context.response = auth().register(details);
    }

    @When("I send a registration request with spaces around the full name and email")
    public void registerWithSpaces() {
        Map<String, String> details = validDetails();
        details.put("fullName", "  Jenny Perera  ");
        details.put("email", "  " + email + "  ");
        context.response = auth().register(details);
    }

    @When("I log in with the username and password I registered")
    public void logIn() {
        context.response = auth().login(username, VALID_PASSWORD);
    }

    @Then("the new account has the role {string} and the status {string}")
    public void checkAccount(String role, String status) {
        JsonObject account = Json.bodyOf(context.response).getAsJsonObject("data");
        Check.areEqual(username, Json.text(account, "username"), "Username");
        // The API returns these values in upper case
        Check.areEqual(role.toUpperCase(), Json.text(account, "role"), "Role");
        Check.areEqual(status.toUpperCase(), Json.text(account, "status"), "Status");
    }

    /** Registers again with the same username and email, which succeeds only if the rejected request saved nothing. */
    @Then("the refused request created no account")
    public void checkNoAccount() {
        APIResponse response = auth().register(validDetails());
        Check.areEqual(201, response.status(),
                "Could not register afterwards, so an account may have been created. Status code");
    }

    private AuthApi auth() {
        return new AuthApi(context.request);
    }

    private Map<String, String> validDetails() {
        Map<String, String> details = new HashMap<>();
        details.put("fullName", "John Perera");
        details.put("email", email);
        details.put("username", username);
        details.put("password", VALID_PASSWORD);
        details.put("confirmPassword", VALID_PASSWORD);
        return details;
    }
}
