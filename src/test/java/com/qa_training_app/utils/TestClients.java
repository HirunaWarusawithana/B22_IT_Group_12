package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.api.AuthApi;
import com.qa_training_app.config.Config;

import java.util.HashMap;
import java.util.Map;

/** Registers new Clients, so that a test can use Clients who have no earlier purchases. */
public class TestClients {

    private final TestContext context;
    private final Map<String, String> usernames = new HashMap<>();
    private final Map<String, APIRequestContext> requests = new HashMap<>();

    public TestClients(TestContext context) {
        this.context = context;
    }

    /** Registers a Client with a username that is different on every run, and logs in. */
    public void create(String name) {
        String username = "m6_" + Long.toString(System.currentTimeMillis(), 36) + "_" + usernames.size();
        String password = Config.clientPassword();

        APIResponse registered = new AuthApi(ApiSessions.anonymous(context.playwright))
                .registerLikeTheBrowser(name, username + "@example.com", username, password);
        Check.isTrue(registered.ok(), "Could not register \"" + name + "\": " + registered.text());

        usernames.put(name, username);
        requests.put(name, ApiSessions.asClient(context.playwright, username, password));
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

    /** Logs in again for another thread, because Playwright objects cannot be shared between threads. */
    public APIRequestContext requestOf(String name, Playwright playwrightOfThread) {
        return ApiSessions.asClient(playwrightOfThread, usernameOf(name), Config.clientPassword());
    }
}