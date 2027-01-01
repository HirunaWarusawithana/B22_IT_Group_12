package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Client login endpoint. Used to get a token for the purchase requests. */
public class ClientAuthApi {

    private final APIRequestContext request;

    public ClientAuthApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse login(String username, String password) {
        return request.post("/api/client/public/auth/login",
                RequestOptions.create().setData(Map.of("username", username, "password", password)));
    }
}
