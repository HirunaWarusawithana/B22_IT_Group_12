package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.api.ClientAuthApi;
import com.qa_training_app.api.ClientRegistrationApi;
import com.qa_training_app.config.Config;

import java.util.HashMap;
import java.util.Map;

/** Registers new Clients, so that a test can use Clients who have no earlier purchases. */
public class TestClients {

    private final TestContext context;
    private final Map<String, String> usernames = new HashMap<>();
    private final Map<String, String> tokens = new HashMap<>();
    private final Map<String, APIRequestContext> requests = new HashMap<>();

    public TestClients(TestContext context) {
        this.context = context;
    }

    /** Registers a Client with a username that is different on every run, and logs in. */
    public void create(String name) {
        String username = "m6_" + Long.toString(System.currentTimeMillis(), 36) + "_" + tokens.size();
        String password = Config.clientPassword();
        APIRequestContext noToken = open(context.playwright, Map.of());

        APIResponse registered = new ClientRegistrationApi(noToken)
                .register(name, username + "@example.com", username, password);
        Check.isTrue(registered.ok(), "Could not register \"" + name + "\": " + registered.text());

        APIResponse login = new ClientAuthApi(noToken).login(username, password);
        Check.areEqual(200, login.status(), "Login status of " + name);
        String token = Json.body(login).getAsJsonObject("data").get("token").getAsString();
        usernames.put(name, username);
        tokens.put(name, token);
        requests.put(name, open(context.playwright, authorization(token)));
    }

    /** The username to log in with. The password is the one in config.properties. */
    public String usernameOf(String name) {
        Check.isTrue(usernames.containsKey(name), "Create the Client first: " + name);
        return usernames.get(name);
    }

    /** Sends requests as this Client. */
    public APIRequestContext requestOf(String name) {
        Check.isTrue(requests.containsKey(name), "Create the Client first: " + name);
        return requests.get(name);
    }

    /** The same, but for another thread. Playwright objects cannot be shared between threads. */
    public APIRequestContext requestOf(String name, Playwright playwrightOfThread) {
        return open(playwrightOfThread, authorization(tokens.get(name)));
    }

    private static Map<String, String> authorization(String token) {
        return Map.of("Authorization", "Bearer " + token);
    }

    private static APIRequestContext open(Playwright playwright, Map<String, String> headers) {
        return playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(headers));
    }
}