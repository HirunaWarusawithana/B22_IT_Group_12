package com.qa_training_app.api;

import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import com.qa_training_app.config.Config;

import java.util.HashMap;
import java.util.Map;

/** Admin login and category API requests for the M1 tests. */
public class M1Api {

    private static final String CATEGORIES = "/api/admin/categories";

    private final APIRequestContext request;

    private M1Api(APIRequestContext request) {
        this.request = request;
    }

    /** Logs in as Admin. Every request made with the returned object sends the token. */
    public static M1Api logIn(Playwright playwright) {
        APIRequestContext anonymous = playwright.request()
                .newContext(new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
        APIResponse login = new AdminAuthApi(anonymous).login(Config.adminUsername(), Config.adminPassword());
        if (login.status() != 200) {
            throw new IllegalStateException("Admin login failed: " + login.text());
        }
        String token = JsonParser.parseString(login.text()).getAsJsonObject()
                .getAsJsonObject("data").get("token").getAsString();
        return new M1Api(playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + token))));
    }

    public APIResponse listCategories(int page, int size) {
        return request.get(CATEGORIES, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", size));
    }

    public APIResponse deleteCategory(long id) {
        return request.delete(CATEGORIES + "/" + id);
    }

    /** parentId is null for a main category. */
    public APIResponse create(String name, Long parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return request.post(CATEGORIES, RequestOptions.create().setData(body));
    }

    /** path is everything after /api/admin/categories, for example "/5" or "?search=FERN". */
    public APIResponse send(String method, String path, String body) {
        RequestOptions options = RequestOptions.create().setMethod(method);
        if (body != null) {
            options.setHeader("Content-Type", "application/json").setData(body);
        }
        return request.fetch(CATEGORIES + path, options);
    }
}
