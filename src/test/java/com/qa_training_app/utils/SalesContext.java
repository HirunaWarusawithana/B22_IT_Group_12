package com.qa_training_app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.qa_training_app.api.AuthApi;
import com.qa_training_app.api.ClientAccountsApi;
import com.qa_training_app.config.Config;
import com.qa_training_app.config.SalesConfig;
import com.qa_training_app.steps.api.AdminLoginSteps;
import io.cucumber.java.Scenario;

import java.util.Map;

/**
 * What the M3 sales hooks and steps of one scenario share. The browser and Playwright come from the
 * shared TestContext, so the shared Hooks class still opens and closes them.
 */
public class SalesContext {

    private final TestContext shared;
    private Scenario scenario;
    private APIRequestContext adminRequest;
    private APIRequestContext clientRequest;
    private APIResponse response;

    public SalesContext(TestContext shared) {
        this.shared = shared;
    }

    public void start(Scenario scenario) {
        this.scenario = scenario;
    }

    /** Writes a line in the test report. */
    public void log(String text) {
        scenario.log(text);
    }

    public Page page() {
        return shared.page;
    }

    /** API requests as the Admin. Uses the same login as the other Admin tests, at the first use. */
    public APIRequestContext adminRequest() {
        if (adminRequest == null) {
            new AdminLoginSteps(shared).logInAsAdmin(); // puts the Admin token on the shared request
            adminRequest = shared.request;
        }
        return adminRequest;
    }

    /** API requests as the Client. Logs in at the first use. */
    public APIRequestContext clientRequest() {
        if (clientRequest == null) {
            AuthApi auth = new AuthApi(newRequest(Map.of()));
            APIResponse login = auth.login(SalesConfig.clientUsername(), SalesConfig.clientPassword());
            // Other tests in the shared run may leave this account inactive.
            if (!login.ok() && activateClient(SalesConfig.clientUsername())) {
                login = auth.login(SalesConfig.clientUsername(), SalesConfig.clientPassword());
            }
            if (!login.ok()) {
                throw new IllegalStateException("The Client login failed: " + login.text()
                        + " Check client.password in local.properties.");
            }
            String token = SalesJson.data(login).get("token").getAsString();
            clientRequest = newRequest(Map.of("Authorization", "Bearer " + token));
        }
        return clientRequest;
    }

    /** Keeps the response of the request under test, so that the Then steps can check it. */
    public void setResponse(APIResponse response) {
        this.response = response;
        log("Status " + response.status() + ", body " + response.text());
    }

    public APIResponse response() {
        return response;
    }

    /** Switches the Client account back on. Returns false when it was not inactive. */
    private boolean activateClient(String username) {
        ClientAccountsApi accounts = new ClientAccountsApi(adminRequest());
        for (JsonElement item : SalesJson.content(accounts.inactiveClients(username))) {
            JsonObject account = item.getAsJsonObject();
            if (account.get("username").getAsString().equals(username)) {
                APIResponse activation = accounts.activate(account.get("id").getAsLong());
                if (!activation.ok()) {
                    throw new IllegalStateException("The Client could not be activated: " + activation.text());
                }
                log("The Client " + username + " was inactive and has been activated.");
                return true;
            }
        }
        return false;
    }

    private APIRequestContext newRequest(Map<String, String> headers) {
        return shared.playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(headers));
    }
}
