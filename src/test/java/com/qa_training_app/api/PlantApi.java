package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.math.BigDecimal;
import java.util.Map;

/** The Admin plant endpoints ({@code /api/admin/plants}): one method per request. */
public class PlantApi {

    private static final String PATH = "/api/admin/plants";

    /** The largest page the API allows (SRS 4.8), so that one request returns the whole list. */
    private static final int LARGEST_PAGE = 100;

    private final APIRequestContext request;

    /** @param request requests that already carry the Admin token, for example from ApiSessions.asAdmin */
    public PlantApi(APIRequestContext request) {
        this.request = request;
    }

    /** Sends the body as it is, so that tests can also send invalid values such as "abc" for the price. */
    public APIResponse create(Map<String, Object> body) {
        return request.post(PATH, RequestOptions.create().setData(body));
    }

    public APIResponse create(String name, long categoryId, BigDecimal price, int quantity) {
        return create(body(name, categoryId, price, quantity));
    }

    public APIResponse get(long id) {
        return request.get(PATH + "/" + id);
    }

    public APIResponse search(String name) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("search", name)
                .setQueryParam("size", LARGEST_PAGE));
    }

    /** Sends the body as it is, so that tests can also send invalid values. */
    public APIResponse update(long id, Map<String, Object> body) {
        return request.put(PATH + "/" + id, RequestOptions.create().setData(body));
    }

    public APIResponse update(long id, String name, long categoryId, BigDecimal price, int quantity) {
        return update(id, body(name, categoryId, price, quantity));
    }

    public APIResponse delete(long id) {
        return request.delete(PATH + "/" + id);
    }

    /** The plants of a main category (all its sub-categories) or of one sub-category. */
    public APIResponse listByCategory(long categoryId) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("categoryId", String.valueOf(categoryId))
                .setQueryParam("size", LARGEST_PAGE));
    }

    /** One page of the plant list, with the largest page size. */
    public APIResponse list(int page) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", LARGEST_PAGE));
    }

    /** How many plants exist: read {@code totalElements} from the response. */
    public APIResponse count() {
        return request.get(PATH, RequestOptions.create().setQueryParam("size", 1));
    }

    /** The plants with stock above 0, as the Sell Plant page lists them. */
    public APIResponse inStock() {
        return request.get(PATH + "/in-stock");
    }

    private static Map<String, Object> body(String name, long categoryId, BigDecimal price, int quantity) {
        return Map.of("name", name, "categoryId", categoryId, "price", price, "quantity", quantity);
    }
}