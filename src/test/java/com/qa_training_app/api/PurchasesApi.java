package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Client requests for buying plants. */
public class PurchasesApi {

    private final APIRequestContext request;

    public PurchasesApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse buyPlant(long plantId, int quantity) {
        return request.post("/api/client/purchases",
                RequestOptions.create().setData(Map.of("plantId", plantId, "quantity", quantity)));
    }
}
