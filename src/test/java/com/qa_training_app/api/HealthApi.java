package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;

/** Requests to the health endpoint. */
public class HealthApi {

    private final APIRequestContext request;

    public HealthApi(APIRequestContext request) {
        this.request = request;
    }

    /** Sends no token, because this endpoint is public. */
    public APIResponse getHealth() {
        return request.get("/api/health");
    }
}