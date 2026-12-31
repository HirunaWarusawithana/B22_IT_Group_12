package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

/** The Client purchase endpoints: one method per request. */
public class PurchaseApi {

    private static final String PATH = "/api/client/purchases";

    private final APIRequestContext request;

    public PurchaseApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse list() {
        return request.get(PATH);
    }

    /** DELETE is not supported here. Used to test the 405 response. */
    public APIResponse deleteAll() {
        return request.delete(PATH);
    }

    /** Sends the purchase as plain text instead of JSON. Used to test the 415 response. */
    public APIResponse createAsPlainText(String body) {
        return request.post(PATH, RequestOptions.create()
                .setHeader("Content-Type", "text/plain")
                .setData(body));
    }
}