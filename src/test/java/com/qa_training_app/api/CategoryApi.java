package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.HashMap;
import java.util.Map;

/** Category endpoints that the plant tests need for their setup. */
public class CategoryApi {

    private static final String PATH = "/api/admin/categories";

    private final APIRequestContext request;

    public CategoryApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse mainCategories() {
        return request.get(PATH + "/main");
    }

    public APIResponse subCategories() {
        return request.get(PATH + "/sub");
    }

    /** parentId is null for a main category. */
    public APIResponse create(String name, Long parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return request.post(PATH, RequestOptions.create().setData(body));
    }

    public APIResponse delete(long id) {
        return request.delete(PATH + "/" + id);
    }
}