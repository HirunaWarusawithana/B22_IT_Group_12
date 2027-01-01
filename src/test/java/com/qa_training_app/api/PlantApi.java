package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Admin plant endpoints: one method per request. */
public class PlantApi {

    private static final String PATH = "/api/admin/plants";

    private final APIRequestContext request;

    public PlantApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse create(Map<String, Object> body) {
        return request.post(PATH, RequestOptions.create().setData(body));
    }

    public APIResponse get(long id) {
        return request.get(PATH + "/" + id);
    }

    public APIResponse search(String name) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("search", name)
                .setQueryParam("size", 100));
    }

    public APIResponse delete(long id) {
        return request.delete(PATH + "/" + id);
    }

        public APIResponse update(long id, Map<String, Object> body) {
        return request.put(PATH + "/" + id, RequestOptions.create().setData(body));
    }

    public APIResponse listByCategory(long categoryId) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("categoryId", (int) categoryId)
                .setQueryParam("size", 100));
    }

    /** How many plants exist, read from totalElements. */
    public APIResponse count() {
        return request.get(PATH, RequestOptions.create().setQueryParam("size", 1));
    }

    public APIResponse list(int page) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", 100));
    }
}