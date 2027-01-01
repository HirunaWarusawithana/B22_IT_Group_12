package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Admin sales endpoint. Used to create a sale and to read the newest sales. */
public class SaleApi {

    private final APIRequestContext request;

    public SaleApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse create(long plantId, int quantity) {
        return request.post("/api/admin/sales",
                RequestOptions.create().setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    public APIResponse newestSales(int howMany) {
        return request.get("/api/admin/sales",
                RequestOptions.create().setQueryParam("size", howMany));
    }
}