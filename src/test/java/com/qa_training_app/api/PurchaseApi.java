package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import java.util.Map;

/** The Client purchase endpoints: one method per request. */
public class PurchaseApi {

    private static final String PATH = "/api/client/purchases";

    private final APIRequestContext request;
    
    /** @param request requests that already carry the Client token, for example from ApiSessions.asClient */
    public PurchaseApi(APIRequestContext request) {
        this.request = request;
    }

    /** What the Buy Plant page shows for one plant. */
    public APIResponse buyInfo(long plantId) {
        return request.get("/api/client/plants/" + plantId + "/buy-info");
    }

    public APIResponse list() {
        return request.get(PATH);
    }

    public APIResponse buy(long plantId, int quantity) {
        return request.post(PATH, RequestOptions.create()
                .setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    public APIResponse buyWithoutQuantity(long plantId) {
        return request.post(PATH, RequestOptions.create().setData(Map.of("plantId", plantId)));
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