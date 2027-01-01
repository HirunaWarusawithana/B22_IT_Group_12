package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.HashMap;
import java.util.Map;

/** The Admin category endpoints ({@code /api/admin/categories}): one method per request. */
public class CategoryApi {

    private static final String PATH = "/api/admin/categories";

    private final APIRequestContext request;

    /** @param request requests that already carry the Admin token, for example from ApiSessions.asAdmin */
    public CategoryApi(APIRequestContext request) {
        this.request = request;
    }

    /** One page of all categories, main and sub, in ID order. */
    public APIResponse list(int page, int size) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", size));
    }

    public APIResponse mainCategories() {
        return request.get(PATH + "/main");
    }

    public APIResponse subCategories() {
        return request.get(PATH + "/sub");
    }

    /** @param parentId null for a main category, or the ID of its main category */
    public APIResponse create(String name, Long parentId) {
        Map<String, Object> body = new HashMap<>(); // HashMap, because Map.of does not allow a null parentId
        body.put("name", name);
        body.put("parentId", parentId);
        return request.post(PATH, RequestOptions.create().setData(body));
    }

    public APIResponse delete(long id) {
        return request.delete(PATH + "/" + id);
    }

    /**
     * Sends a request exactly as the test wrote it, for tests that need full control of the
     * method, path or body (for example invalid JSON). Prefer the methods above.
     *
     * @param path everything after /api/admin/categories, for example "/5" or "?search=FERN"
     * @param body the JSON text, or null for no body
     */
    public APIResponse send(String method, String path, String body) {
        RequestOptions options = RequestOptions.create().setMethod(method);
        if (body != null) {
            options.setHeader("Content-Type", "application/json").setData(body);
        }
        return request.fetch(PATH + path, options);
    }
}