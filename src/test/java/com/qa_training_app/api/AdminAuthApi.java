package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Admin login endpoint. Used only to get a token for the other API tests. */
public class AdminAuthApi {

    private final APIRequestContext request;

    public AdminAuthApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse login(String username, String password) {
        return request.post("/api/admin/auth/login",
                RequestOptions.create().setData(Map.of("username", username, "password", password)));
    }
}