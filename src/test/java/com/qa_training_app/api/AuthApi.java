package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** Client for the public registration and login endpoints. */
public class AuthApi {

    private static final String PATH = "/api/client/public/auth";

    private final APIRequestContext request;

    public AuthApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse register(Map<String, String> details) {
        return request.post(PATH + "/register", RequestOptions.create().setData(details));
    }

    public APIResponse login(String username, String password) {
        return request.post(PATH + "/login", RequestOptions.create()
                .setData(Map.of("username", username, "password", password)));
    }
}
