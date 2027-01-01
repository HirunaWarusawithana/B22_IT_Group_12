package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.math.BigDecimal;
import java.util.Map;

/** The Admin requests for sales. */
public class SalesApi {

    private final APIRequestContext request;

    public SalesApi(APIRequestContext request) {
        this.request = request;
    }

    /** The quantity can have decimals, because one test sends 1.5. */
    public APIResponse createSale(long plantId, BigDecimal quantity) {
        return request.post("/api/admin/sales",
                RequestOptions.create().setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    public APIResponse searchSales(String text) {
        return request.get("/api/admin/sales",
                RequestOptions.create().setQueryParam("search", text));
    }

    public APIResponse salesBetween(String soldFrom, String soldTo) {
        return request.get("/api/admin/sales",
                RequestOptions.create().setQueryParam("soldFrom", soldFrom).setQueryParam("soldTo", soldTo));
    }

    public APIResponse newestSales(int howMany) {
        return request.get("/api/admin/sales",
                RequestOptions.create().setQueryParam("size", howMany));
    }

    public APIResponse deleteSale(long saleId) {
        return request.delete("/api/admin/sales/" + saleId);
    }

    public APIResponse list(int page) {
        return request.get("/api/admin/sales", RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", 100));
    }
}
