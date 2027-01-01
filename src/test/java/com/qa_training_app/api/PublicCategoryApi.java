package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

/** Client for the public category endpoints. */
public class PublicCategoryApi {

    private static final String PATH = "/api/client/public/categories";

    private final APIRequestContext request;

    public PublicCategoryApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse getCategories() {
        return request.get(PATH);
    }

    public APIResponse getCategoriesWithToken(String token) {
        return request.get(PATH, RequestOptions.create().setHeader("Authorization", "Bearer " + token));
    }
}
