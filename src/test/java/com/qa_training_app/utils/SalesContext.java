package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.ClientAuthApi;
import com.qa_training_app.config.Config;
import com.qa_training_app.config.SalesConfig;
import io.cucumber.java.Scenario;

import java.util.Map;
import java.util.function.Function;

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

    /** API requests as the Admin. Logs in at the first use. */
    public APIRequestContext adminRequest() {
        if (adminRequest == null) {
            adminRequest = loggedIn(guest -> new AdminAuthApi(guest)
                    .login(SalesConfig.adminUsername(), SalesConfig.adminPassword()));
        }
        return adminRequest;
    }

    /** API requests as the Client. Logs in at the first use. */
    public APIRequestContext clientRequest() {
        if (clientRequest == null) {
            clientRequest = loggedIn(guest -> new ClientAuthApi(guest)
                    .login(SalesConfig.clientUsername(), SalesConfig.clientPassword()));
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

    private APIRequestContext loggedIn(Function<APIRequestContext, APIResponse> login) {
        APIRequestContext guest = newRequest(Map.of());
        APIResponse answer = login.apply(guest);
        if (!answer.ok()) {
            throw new IllegalStateException("The login failed: " + answer.text()
                    + " Check the usernames and the passwords in your settings files.");
        }
        String token = SalesJson.data(answer).get("token").getAsString();
        guest.dispose();
        return newRequest(Map.of("Authorization", "Bearer " + token));
    }

    private APIRequestContext newRequest(Map<String, String> headers) {
        return shared.playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(headers));
    }
}
