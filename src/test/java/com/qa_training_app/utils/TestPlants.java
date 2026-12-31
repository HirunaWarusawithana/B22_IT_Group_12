package com.qa_training_app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.api.PlantApi;
import com.qa_training_app.config.Config;
import com.qa_training_app.api.SalesApi;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Prepares the plants of the M6 tests as Admin, without changing who the test is logged in as. */
public class TestPlants {

    private static final String MAIN_CATEGORY = "M6 Indoor";
    private static final String SUB_CATEGORY = "M6 Ferns";

    private final TestContext context;
    private final Map<String, Long> ids = new HashMap<>();
    private APIRequestContext adminRequest;

    public TestPlants(TestContext context) {
        this.context = context;
    }

    /** Creates the plant, or resets its price and stock if it already exists. */
    public void prepare(String name, String price, int stock) {
        PlantApi plantApi = new PlantApi(admin());
        Map<String, Object> plant = new LinkedHashMap<>();
        plant.put("name", name);
        plant.put("categoryId", subCategoryId());
        plant.put("price", new BigDecimal(price));
        plant.put("quantity", stock);

        Long existingId = findId(Json.body(plantApi.search(name))
                .getAsJsonObject("data").getAsJsonArray("content"), name);
        APIResponse saved = existingId == null
                ? plantApi.create(plant)
                : plantApi.update(existingId, plant);
        ids.put(name, savedId(saved, name));
    }

    /** The ID in this database. It is different on every computer. */
    public long idOf(String name) {
        Check.isTrue(ids.containsKey(name), "Prepare the plant first: " + name);
        return ids.get(name);
    }

    public int stockOf(String name) {
        return plant(name).get("quantity").getAsInt();
    }

    /** The price that the Admin sees now. */
    public BigDecimal priceOf(String name) {
        return plant(name).get("price").getAsBigDecimal();
    }

    private JsonObject plant(String name) {
        APIResponse plant = new PlantApi(admin()).get(idOf(name));
        Check.areEqual(200, plant.status(), "Plant status");
        return Json.body(plant).getAsJsonObject("data");
    }

    /** The number of sales in the Admin Sales list. */
    public int countSales() {
        APIResponse sales = new SalesApi(admin()).newestSales(1);
        Check.areEqual(200, sales.status(), "Sales list status");
        return Json.body(sales).getAsJsonObject("data").get("totalElements").getAsInt();
    }

    private long subCategoryId() {
        CategoryApi categoryApi = new CategoryApi(admin());
        Long id = findId(Json.body(categoryApi.subCategories()).getAsJsonArray("data"), SUB_CATEGORY);
        if (id != null) {
            return id;
        }
        Long mainId = findId(Json.body(categoryApi.mainCategories()).getAsJsonArray("data"), MAIN_CATEGORY);
        if (mainId == null) {
            mainId = savedId(categoryApi.create(MAIN_CATEGORY, null), MAIN_CATEGORY);
        }
        return savedId(categoryApi.create(SUB_CATEGORY, mainId), SUB_CATEGORY);
    }

    private static Long findId(Iterable<JsonElement> items, String name) {
        for (JsonElement item : items) {
            JsonObject object = item.getAsJsonObject();
            if (name.equalsIgnoreCase(object.get("name").getAsString())) {
                return object.get("id").getAsLong();
            }
        }
        return null;
    }

    private static long savedId(APIResponse response, String name) {
        Check.isTrue(response.ok(), "Could not prepare \"" + name + "\": " + response.text());
        return Json.body(response).getAsJsonObject("data").get("id").getAsLong();
    }

    /** Logs in as Admin the first time it is needed. */
    private APIRequestContext admin() {
        if (adminRequest == null) {
            APIRequestContext noToken = context.playwright.request()
                    .newContext(new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
            APIResponse login = new AdminAuthApi(noToken)
                    .login(Config.adminUsername(), Config.adminPassword());
            Check.areEqual(200, login.status(), "Admin login status");
            String token = Json.body(login).getAsJsonObject("data").get("token").getAsString();
            adminRequest = context.playwright.request().newContext(new APIRequest.NewContextOptions()
                    .setBaseURL(Config.baseUrl())
                    .setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + token)));
        }
        return adminRequest;
    }
}