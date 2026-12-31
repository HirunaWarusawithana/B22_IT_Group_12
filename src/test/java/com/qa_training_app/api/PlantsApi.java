package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.math.BigDecimal;
import java.util.Map;

/** The Admin requests for plants. */
public class PlantsApi {

    private static final int LARGEST_PAGE = 100;

    private final APIRequestContext request;

    public PlantsApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse searchPlants(String name) {
        return request.get("/api/admin/plants",
                RequestOptions.create().setQueryParam("search", name).setQueryParam("size", LARGEST_PAGE));
    }

    public APIResponse getPlant(long plantId) {
        return request.get("/api/admin/plants/" + plantId);
    }

    public APIResponse plantsInStock() {
        return request.get("/api/admin/plants/in-stock");
    }

    public APIResponse createPlant(String name, long categoryId, BigDecimal price, int quantity) {
        return request.post("/api/admin/plants",
                RequestOptions.create().setData(plantBody(name, categoryId, price, quantity)));
    }

    public APIResponse updatePlant(long plantId, String name, long categoryId, BigDecimal price, int quantity) {
        return request.put("/api/admin/plants/" + plantId,
                RequestOptions.create().setData(plantBody(name, categoryId, price, quantity)));
    }

    private Map<String, Object> plantBody(String name, long categoryId, BigDecimal price, int quantity) {
        return Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity);
    }
}
