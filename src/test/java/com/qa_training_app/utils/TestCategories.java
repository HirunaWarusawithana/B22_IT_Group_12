package com.qa_training_app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.config.Config;

import java.util.Map;

/** Prepares the categories of the M5 tests as Admin, so that the tests themselves still run as a guest. */
public class TestCategories {

    private final TestContext context;
    private CategoryApi categoryApi;

    public TestCategories(TestContext context) {
        this.context = context;
    }

    /**
     * Creates the main category if it is missing.
     *
     * @return its id in this database
     */
    public long prepareMain(String name) {
        for (JsonElement item : Json.body(categoryApi().mainCategories()).getAsJsonArray("data")) {
            JsonObject category = item.getAsJsonObject();
            if (name.equalsIgnoreCase(Json.text(category, "name"))) {
                return category.get("id").getAsLong();
            }
        }
        return create(name, null);
    }

    /** Creates the sub-category, and its main category, if they are missing. */
    public void prepareSub(String main, String sub) {
        for (JsonElement item : Json.body(categoryApi().subCategories()).getAsJsonArray("data")) {
            JsonObject category = item.getAsJsonObject();
            // The same name may be used under different parents (SRS 6.3.2)
            if (sub.equalsIgnoreCase(Json.text(category, "name"))
                    && main.equalsIgnoreCase(Json.text(category, "parentName"))) {
                return;
            }
        }
        create(sub, prepareMain(main));
    }

    private long create(String name, Long parentId) {
        APIResponse response = categoryApi().create(name, parentId);
        Check.areEqual(201, response.status(), "Status code when creating the category " + name);
        return Json.body(response).getAsJsonObject("data").get("id").getAsLong();
    }

    /** Logs in as Admin the first time it is needed. */
    private CategoryApi categoryApi() {
        if (categoryApi == null) {
            APIResponse login = new AdminAuthApi(newRequest(Map.of()))
                    .login(Config.adminUsername(), Config.adminPassword());
            Check.areEqual(200, login.status(), "Status code of the Admin login");
            String token = Json.body(login).getAsJsonObject("data").get("token").getAsString();
            categoryApi = new CategoryApi(newRequest(Map.of("Authorization", "Bearer " + token)));
        }
        return categoryApi;
    }

    private APIRequestContext newRequest(Map<String, String> headers) {
        return context.playwright.request().newContext(new APIRequest.NewContextOptions()
                .setBaseURL(Config.baseUrl())
                .setExtraHTTPHeaders(headers));
    }
}
