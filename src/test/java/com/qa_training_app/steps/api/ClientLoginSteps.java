package com.qa_training_app.steps.api;

import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.ClientAuthApi;
import com.qa_training_app.config.Config;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;

import java.util.Map;

/** Logs in as a Client before the Client API tests. */
public class ClientLoginSteps {

    private final TestContext context;

    public ClientLoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the client is logged in through the API")
    public void logInAsClient() {
        APIResponse response = new ClientAuthApi(context.request)
                .login(Config.clientUsername(), Config.clientPassword());
        Check.areEqual(200, response.status(), "Client login status");
        String token = JsonParser.parseString(response.text()).getAsJsonObject()
                .getAsJsonObject("data").get("token").getAsString();

        // From now on, every request in this scenario sends the Client token
        context.request = context.playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + token)));
    }
}