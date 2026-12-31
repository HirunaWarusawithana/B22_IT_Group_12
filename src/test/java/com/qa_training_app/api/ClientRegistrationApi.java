package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Client registration endpoint. Used to create accounts for tests that need a new Client. */
public class ClientRegistrationApi {

    private final APIRequestContext request;

    public ClientRegistrationApi(APIRequestContext request) {
        this.request = request;
    }

    /**
     * Sends the same header as the registration page. Without it, a known bug (M5-BUG-002)
     * creates an account that cannot log in.
     */
    public APIResponse register(String fullName, String email, String username, String password) {
        return request.post("/api/client/public/auth/register", RequestOptions.create()
                .setHeader("X-Requested-With", "XMLHttpRequest")
                .setData(Map.of("fullName", fullName, "email", email, "username", username,
                        "password", password, "confirmPassword", password)));
    }
}