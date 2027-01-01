package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.AuthApi;
import com.qa_training_app.config.Config;

import java.util.Map;

/** Creates API connections: without a token, as the Admin, or as a Client. */
public final class ApiSessions {

    private ApiSessions() {
    }

    public static APIRequestContext anonymous(Playwright playwright) {
        return newContext(playwright, Map.of());
    }

    public static APIRequestContext asAdmin(Playwright playwright) {
        APIResponse login = new AdminAuthApi(anonymous(playwright))
                .login(Config.adminUsername(), Config.adminPassword());
        return withToken(playwright, login, "the Admin");
    }

    public static APIRequestContext asClient(Playwright playwright, String username, String password) {
        APIResponse login = new AuthApi(anonymous(playwright)).login(username, password);
        return withToken(playwright, login, username);
    }

    private static APIRequestContext withToken(Playwright playwright, APIResponse login, String who) {
        Check.areEqual(200, login.status(), "Login status of " + who);
        String token = Json.body(login).getAsJsonObject("data").get("token").getAsString();
        return newContext(playwright, Map.of("Authorization", "Bearer " + token));
    }

    private static APIRequestContext newContext(Playwright playwright, Map<String, String> headers) {
        return playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(headers));
    }
}