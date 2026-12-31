package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;

/** The logged-in Client's account endpoint. */
public class ClientAccountApi {

    private final APIRequestContext request;

    public ClientAccountApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse me() {
        return request.get("/api/client/me");
    }
}