package com.qa_training_app.steps.api;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.config.Config;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;

import java.util.Map;

/** Logs in as Admin before the Admin API tests. */
public class AdminLoginSteps {

    private final TestContext context;

    public AdminLoginSteps(TestContext context) {
        this.context = context;
    }

        @Given("the admin is logged in through the API")
    public void logInAsAdmin() {
        // UI scenarios have no API connection yet, so open one for the setup steps
        if (context.request == null) {
            context.request = context.playwright.request()
                    .newContext(new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
        }
        APIResponse response = new AdminAuthApi(context.request)
                .login(Config.adminUsername(), Config.adminPassword());
        Check.areEqual(200, response.status(), "Admin login status");
        String token = Json.body(response).getAsJsonObject("data").get("token").getAsString();

        // From now on, every request in this scenario sends the Admin token
        context.request = context.playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + token)));
    }
}