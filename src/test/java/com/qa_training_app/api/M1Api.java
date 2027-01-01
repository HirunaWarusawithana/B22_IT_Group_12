package com.qa_training_app.api;

import com.google.gson.JsonParser;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.RequestOptions;
import com.qa_training_app.config.Config;
import com.qa_training_app.config.M1Config;

import java.util.HashMap;
import java.util.Map;

/** Admin login, category requests and data clean-up for the M1 tests. */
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
        APIResponse login = anonymous.post("/api/admin/auth/login", RequestOptions.create().setData(Map.of(
                "username", M1Config.get("admin.username"), "password", M1Config.get("admin.password"))));
        if (login.status() != 200) {
            throw new IllegalStateException("Admin login failed: " + login.text());
        }
        String token = JsonParser.parseString(login.text()).getAsJsonObject()
                .getAsJsonObject("data").get("token").getAsString();
        return new M1Api(playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + token))));
    }

    /** resource is "sales", "plants" or "categories". */
    public APIResponse list(String resource) {
        return request.get("/api/admin/" + resource, RequestOptions.create().setQueryParam("size", 100));
    }

    public APIResponse delete(String resource, long id) {
        return request.delete("/api/admin/" + resource + "/" + id);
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
