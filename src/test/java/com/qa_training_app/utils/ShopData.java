package com.qa_training_app.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.CategoriesApi;
import com.qa_training_app.api.PlantsApi;
import com.qa_training_app.api.SalesApi;

import java.math.BigDecimal;

/**
 * Prepares the plants a test needs and removes the sales it made. Plants are found by name,
 * because the same plant can have another ID in another database.
 */
public class ShopData {

    private static final int LARGEST_PAGE = 100;

    private final PlantsApi plantsApi;
    private final CategoriesApi categoriesApi;
    private final SalesApi salesApi;

    private long newestSaleAtStart;
    private int numberOfSalesAtStart;

    public ShopData(SalesContext context) {
        plantsApi = new PlantsApi(context.adminRequest());
        categoriesApi = new CategoriesApi(context.adminRequest());
        salesApi = new SalesApi(context.adminRequest());
    }

    /** Remembers which sales exist before the test, so that only the sales of the test are removed. */
    public void rememberSales() {
        newestSaleAtStart = newestSaleId();
        numberOfSalesAtStart = numberOfSales();
    }

    public void deleteSalesOfThisTest() {
        for (JsonElement sale : SalesJson.content(ok(salesApi.newestSales(LARGEST_PAGE)))) {
            long saleId = sale.getAsJsonObject().get("id").getAsLong();
            if (saleId > newestSaleAtStart) {
                ok(salesApi.deleteSale(saleId));
            }
        }
    }

    public int numberOfSalesAtStart() {
        return numberOfSalesAtStart;
    }

    public int numberOfSales() {
        return SalesJson.data(ok(salesApi.newestSales(1))).get("totalElements").getAsInt();
    }

    /** Creates the plant, or gives the existing plant this price and quantity. */
    public void setPlant(String name, BigDecimal price, int quantity) {
        JsonObject plant = findPlant(name);
        if (plant == null) {
            ok(plantsApi.createPlant(name, anySubCategory(), price, quantity));
        } else {
            ok(plantsApi.updatePlant(plant.get("id").getAsLong(), name,
                    plant.get("categoryId").getAsLong(), price, quantity));
        }
    }

    public void changePrice(String name, BigDecimal newPrice) {
        setPlant(name, newPrice, plant(name).get("quantity").getAsInt());
    }

    public long plantId(String name) {
        return plant(name).get("id").getAsLong();
    }

    /** The plant as the server knows it now. */
    public JsonObject plant(String name) {
        JsonObject plant = findPlant(name);
        if (plant == null) {
            throw new IllegalStateException("The plant \"" + name + "\" does not exist");
        }
        return SalesJson.data(ok(plantsApi.getPlant(plant.get("id").getAsLong())));
    }

    private JsonObject findPlant(String name) {
        for (JsonElement element : SalesJson.content(ok(plantsApi.searchPlants(name)))) {
            JsonObject plant = element.getAsJsonObject();
            if (plant.get("name").getAsString().equalsIgnoreCase(name)) {
                return plant;
            }
        }
        return null;
    }

    private long anySubCategory() {
        JsonArray subCategories = Json.body(ok(categoriesApi.subCategories())).getAsJsonArray("data");
        if (!subCategories.isEmpty()) {
            return subCategories.get(0).getAsJsonObject().get("id").getAsLong();
        }
        long mainCategory = idOf(categoriesApi.createMainCategory("Indoor"));
        return idOf(categoriesApi.createSubCategory("Herbs", mainCategory));
    }

    private long newestSaleId() {
        JsonArray newest = SalesJson.content(ok(salesApi.newestSales(1)));
        return newest.isEmpty() ? 0 : newest.get(0).getAsJsonObject().get("id").getAsLong();
    }

    private long idOf(APIResponse response) {
        return SalesJson.data(ok(response)).get("id").getAsLong();
    }

    /** Stops the test early when its data could not be prepared. */
    private APIResponse ok(APIResponse response) {
        if (!response.ok()) {
            throw new IllegalStateException("The test data could not be prepared: " + response.url()
                    + " returned " + response.status() + " " + response.text());
        }
        return response;
    }
}
