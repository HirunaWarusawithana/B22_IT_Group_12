package com.qa_training_app.steps.api;

import com.qa_training_app.api.SaleApi;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.api.PlantApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** The Java code behind features/api/plants.feature (M2 - Plant Management). */
public class PlantApiSteps {

    private final TestContext context;
    private final Map<String, Long> categoryIds = new HashMap<>();
    private final Map<String, Long> plantIds = new HashMap<>();
    private APIResponse response;

    public PlantApiSteps(TestContext context) {
        this.context = context;
    }

    // Created on each use, because the login step replaces context.request
    private PlantApi plantApi() {
        return new PlantApi(context.request);
    }

    private CategoryApi categoryApi() {
        return new CategoryApi(context.request);
    }

    @Given("the sub-category {string} under {string} exists")
    public void subCategoryExists(String sub, String main) {
        for (JsonElement item : Json.body(categoryApi().subCategories()).getAsJsonArray("data")) {
            JsonObject category = item.getAsJsonObject();
            if (sub.equalsIgnoreCase(category.get("name").getAsString())
                    && main.equalsIgnoreCase(category.get("parentName").getAsString())) {
                categoryIds.put(sub, category.get("id").getAsLong());
                return;
            }
        }
        APIResponse created = categoryApi().create(sub, mainCategoryId(main));
        Check.areEqual(201, created.status(), "Creating the sub-category " + sub);
        categoryIds.put(sub, Json.body(created).getAsJsonObject("data").get("id").getAsLong());
    }

    private long mainCategoryId(String main) {
        for (JsonElement item : Json.body(categoryApi().mainCategories()).getAsJsonArray("data")) {
            JsonObject category = item.getAsJsonObject();
            if (main.equalsIgnoreCase(category.get("name").getAsString())) {
                return category.get("id").getAsLong();
            }
        }
        APIResponse created = categoryApi().create(main, null);
        Check.areEqual(201, created.status(), "Creating the main category " + main);
        return Json.body(created).getAsJsonObject("data").get("id").getAsLong();
    }

    @Given("no plant named {string} exists")
    public void noPlantNamed(String name) {
        JsonObject page = Json.body(plantApi().search(name)).getAsJsonObject("data");
        for (JsonElement item : page.getAsJsonArray("content")) {
            JsonObject plant = item.getAsJsonObject();
            if (name.equalsIgnoreCase(plant.get("name").getAsString())) {
                APIResponse deleted = plantApi().delete(plant.get("id").getAsLong());
                Check.areEqual(200, deleted.status(), "Removing the existing plant " + name);
            }
        }
    }

    @When("I create a plant named {string} in {string} with price {string} and quantity {string}")
    public void createPlant(String name, String category, String price, String quantity) {
        Check.isTrue(categoryIds.containsKey(category), "Set up the category first: " + category);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryIds.get(category));
        body.put("price", toJsonValue(price));
        body.put("quantity", toJsonValue(quantity));
        response = plantApi().create(body);
    }

    /** "12.5" is sent as a number and "abc" as text, so invalid values can be tested too. */
    private static Object toJsonValue(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return value;
        }
    }

    @Then("the plant request returns status {int}")
    public void checkStatus(int expected) {
        Check.areEqual(expected, response.status(), "Status code");
    }

    @Then("the plant response message is {string}")
    public void checkMessage(String expected) {
        Check.areEqual(expected, Json.body(response).get("message").getAsString(), "Message");
    }

    @Then("the saved plant has name {string}, category {string}, price {string} and quantity {int}")
    public void checkSavedPlant(String name, String category, String price, int quantity) {
        long id = Json.body(response).getAsJsonObject("data").get("id").getAsLong();
        APIResponse saved = plantApi().get(id);
        Check.areEqual(200, saved.status(), "Status of GET /api/admin/plants/" + id);

        JsonObject plant = Json.body(saved).getAsJsonObject("data");
        Check.areEqual(name, plant.get("name").getAsString(), "Name");
        Check.areEqual(category, plant.get("categoryName").getAsString(), "Category");
        Check.isTrue(new BigDecimal(price).compareTo(plant.get("price").getAsBigDecimal()) == 0,
                "Price: expected <" + price + "> but was <" + plant.get("price") + ">");
        Check.areEqual(quantity, plant.get("quantity").getAsInt(), "Quantity");
    }

        @Then("the plant response is marked as not successful")
    public void checkNotSuccessful() {
        Check.areEqual(false, Json.body(response).get("success").getAsBoolean(), "success");
    }

    @Then("the plant error for {string} is {string}")
    public void checkFieldError(String field, String expected) {
        JsonObject errors = Json.body(response).getAsJsonObject("errors");
        Check.isTrue(errors != null && errors.has(field),
                "No error was returned for " + field + ". Response: " + response.text());
        Check.areEqual(expected, errors.get(field).getAsString(), "Error for " + field);
    }

    @Then("no other plant field has an error")
    public void checkOnlyOneError() {
        JsonObject errors = Json.body(response).getAsJsonObject("errors");
        Check.isTrue(errors != null, "No errors were returned. Response: " + response.text());
        Check.areEqual(1, errors.size(), "Number of field errors " + errors);
    }

    @Then("no plant named {string} was saved")
    public void checkNotSaved(String name) {
        JsonObject page = Json.body(plantApi().search(name)).getAsJsonObject("data");
        for (JsonElement item : page.getAsJsonArray("content")) {
            String saved = item.getAsJsonObject().get("name").getAsString();
            Check.isTrue(!name.equalsIgnoreCase(saved),
                    "The plant was saved although the request should be rejected: " + name);
        }
    }
        @Given("the main category {string} exists")
    public void mainCategoryExists(String main) {
        categoryIds.put(main, mainCategoryId(main));
    }

    @When("I create a plant named {string} with category ID {long}, price {string} and quantity {string}")
    public void createPlantWithCategoryId(String name, long categoryId, String price, String quantity) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", toJsonValue(price));
        body.put("quantity", toJsonValue(quantity));
        response = plantApi().create(body);
    }

    @When("I create a plant with an empty request body")
    public void createPlantWithEmptyBody() {
        response = plantApi().create(new HashMap<>());
    }

    @Then("the saved plant is marked as low stock")
    public void checkLowStock() {
        JsonObject plant = Json.body(response).getAsJsonObject("data");
        Check.areEqual(true, plant.get("lowStock").getAsBoolean(), "lowStock");
    }

    @Then("the plant errors are:")
    public void checkAllErrors(Map<String, String> expected) {
        JsonObject errors = Json.body(response).getAsJsonObject("errors");
        Check.isTrue(errors != null, "No errors were returned. Response: " + response.text());
        for (Map.Entry<String, String> error : expected.entrySet()) {
            Check.isTrue(errors.has(error.getKey()), "No error was returned for " + error.getKey());
            Check.areEqual(error.getValue(), errors.get(error.getKey()).getAsString(),
                    "Error for " + error.getKey());
        }
        Check.areEqual(expected.size(), errors.size(), "Number of field errors " + errors);
    }

        /** Finds a plant by its exact name (any letter case). Returns null if there is none. */
    private JsonObject findPlant(String name) {
        JsonObject page = Json.body(plantApi().search(name)).getAsJsonObject("data");
        for (JsonElement item : page.getAsJsonArray("content")) {
            JsonObject plant = item.getAsJsonObject();
            if (name.equalsIgnoreCase(plant.get("name").getAsString())) {
                return plant;
            }
        }
        return null;
    }

    @Given("a plant named {string} exists in {string} under {string}")
    public void plantExists(String name, String sub, String main) {
        subCategoryExists(sub, main);
        long wantedCategory = categoryIds.get(sub);
        JsonObject existing = findPlant(name);
        if (existing != null) {
            long id = existing.get("id").getAsLong();
            plantIds.put(name, id);
            if (existing.get("categoryId").getAsLong() != wantedCategory) {
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("name", existing.get("name").getAsString());
                body.put("categoryId", wantedCategory);
                body.put("price", existing.get("price").getAsBigDecimal());
                body.put("quantity", existing.get("quantity").getAsInt());
                APIResponse moved = plantApi().update(id, body);
                Check.areEqual(200, moved.status(), "Moving " + name + " to " + sub + ". Response: " + moved.text());
            }
            return;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", wantedCategory);
        body.put("price", new BigDecimal("10.00"));
        body.put("quantity", 20);
        APIResponse created = plantApi().create(body);
        Check.areEqual(201, created.status(), "Creating the plant " + name);
        plantIds.put(name, Json.body(created).getAsJsonObject("data").get("id").getAsLong());
    }

    @Given("the plant {string} has been sold once")
    public void plantHasBeenSold(String name) {
        APIResponse sale = new SaleApi(context.request).create(plantIds.get(name), 1);
        Check.areEqual(201, sale.status(), "Selling one " + name + ". Response: " + sale.text());
    }

    @When("I update the plant {string} with name {string}, category {string}, price {string} and quantity {string}")
    public void updatePlant(String plant, String name, String category, String price, String quantity) {
        Check.isTrue(plantIds.containsKey(plant), "Set up the plant first: " + plant);
        Check.isTrue(categoryIds.containsKey(category), "Set up the category first: " + category);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryIds.get(category));
        body.put("price", toJsonValue(price));
        body.put("quantity", toJsonValue(quantity));
        response = plantApi().update(plantIds.get(plant), body);
    }

    @When("I delete the plant {string}")
    public void deletePlant(String name) {
        Check.isTrue(plantIds.containsKey(name), "Set up the plant first: " + name);
        response = plantApi().delete(plantIds.get(name));
    }

    @When("I list the plants of the main category {string}")
    public void listByMainCategory(String main) {
        Check.isTrue(categoryIds.containsKey(main), "Set up the category first: " + main);
        response = plantApi().listByCategory(categoryIds.get(main));
    }

    private List<JsonObject> listedPlants() {
        List<JsonObject> plants = new ArrayList<>();
        for (JsonElement item : Json.body(response).getAsJsonObject("data").getAsJsonArray("content")) {
            plants.add(item.getAsJsonObject());
        }
        return plants;
    }

    private List<String> listedNames() {
        List<String> names = new ArrayList<>();
        for (JsonObject plant : listedPlants()) {
            names.add(plant.get("name").getAsString());
        }
        return names;
    }

    @Then("every listed plant belongs to the main category {string}")
    public void checkAllInMainCategory(String main) {
        for (JsonObject plant : listedPlants()) {
            Check.areEqual(main, plant.get("parentCategoryName").getAsString(),
                    "Main category of " + plant.get("name").getAsString());
        }
    }

    @Then("the listed plants include {string}")
    public void checkListed(String name) {
        Check.isTrue(listedNames().contains(name), name + " is missing from " + listedNames());
    }

    @Then("the listed plants do not include {string}")
    public void checkNotListed(String name) {
        Check.isTrue(!listedNames().contains(name), name + " should not be in " + listedNames());
    }

    @Then("the listed plants are sorted by name")
    public void checkSortedByName() {
        List<String> names = listedNames();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        Check.areEqual(sorted, names, "Order of the plants");
    }

    @Then("the plant {string} still exists with the name {string}")
    public void checkStillExists(String plant, String name) {
        APIResponse saved = plantApi().get(plantIds.get(plant));
        Check.areEqual(200, saved.status(), "Status of GET for " + plant);
        Check.areEqual(name, Json.body(saved).getAsJsonObject("data").get("name").getAsString(), "Name");
    }

    @Then("the plant {string} is still in the category {string}")
    public void checkStillInCategory(String plant, String category) {
        APIResponse saved = plantApi().get(plantIds.get(plant));
        Check.areEqual(200, saved.status(), "Status of GET for " + plant);
        Check.areEqual(category,
                Json.body(saved).getAsJsonObject("data").get("categoryName").getAsString(), "Category");
    }

    @Given("the plant {string} has price {string} and quantity {string}")
    public void setPriceAndQuantity(String name, String price, String quantity) {
        Check.isTrue(plantIds.containsKey(name), "Set up the plant first: " + name);
        long id = plantIds.get(name);
        JsonObject plant = Json.body(plantApi().get(id)).getAsJsonObject("data");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", plant.get("name").getAsString());
        body.put("categoryId", plant.get("categoryId").getAsLong());
        body.put("price", toJsonValue(price));
        body.put("quantity", toJsonValue(quantity));
        APIResponse updated = plantApi().update(id, body);
        Check.areEqual(200, updated.status(), "Setting the price and quantity of " + name);
    }

    /** Adds "Page Check Plant NN" plants only if there are fewer than needed, so the list has a page 2. */
    @Given("at least {int} plants exist")
    public void atLeastPlantsExist(int needed) {
        int total = Json.body(plantApi().count()).getAsJsonObject("data").get("totalElements").getAsInt();
        if (total >= needed) {
            return;
        }
        subCategoryExists("Succulent", "Indoor");
        for (int i = 1; total < needed; i++) {
            String name = String.format("Page Check Plant %02d", i);
            if (findPlant(name) != null) {
                continue;
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("name", name);
            body.put("categoryId", categoryIds.get("Succulent"));
            body.put("price", new BigDecimal("5.00"));
            body.put("quantity", 10);
            APIResponse created = plantApi().create(body);
            Check.areEqual(201, created.status(), "Creating the plant " + name);
            total++;
        }
    }
}