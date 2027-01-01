package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** The Admin requests for categories. The tests need a sub-category to put new plants in. */
public class CategoriesApi {

    private final APIRequestContext request;

    public CategoriesApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse subCategories() {
        return request.get("/api/admin/categories/sub");
    }

    public APIResponse createMainCategory(String name) {
        return request.post("/api/admin/categories",
                RequestOptions.create().setData(Map.of("name", name)));
    }

    public APIResponse createSubCategory(String name, long parentId) {
        return request.post("/api/admin/categories",
                RequestOptions.create().setData(Map.of("name", name, "parentId", parentId)));
    }
}
