package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.utils.ApiSessions;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Java code behind api/categories.feature and M1 test-data setup. */
public class CategoryApiSteps {

    private final TestContext context;
    private APIResponse response;
    private CategoryApi api;

    public CategoryApiSteps(TestContext context) {
        this.context = context;
    }

    @Given("the M1 admin is logged in through the API")
    public void logIn() {
        api = new CategoryApi(ApiSessions.asAdmin(context.playwright));
    }

    @Given("a main category named {string} exists")
    public void mainExists(String name) {
        ensureMain(name);
    }

    @Given("a sub-category named {string} exists under {string}")
    public void subExists(String name, String parent) {
        ensureSub(name, parent);
    }

    @Given("no category named {string} exists")
    public void noCategoryNamed(String name) {
        removeCategoryIfExists(name);
    }

    @Given("a main category named {string} with only sub-category {string} exists")
    public void mainWithOnlySub(String mainName, String subName) {
        removeCategoryIfExists(mainName);
        removeCategoryIfExists(subName);
        long parentId = create(mainName, null);
        create(subName, parentId);
    }

    @Given("at least {int} categories exist")
    public void atLeastCategoriesExist(int minimum) {
        List<JsonObject> all = allCategories();
        int number = 6;
        while (all.size() < minimum) {
            String candidate = String.format("Cat%02d", number++);
            boolean exists = all.stream()
                    .anyMatch(c -> c.get("name").getAsString().equalsIgnoreCase(candidate));
            if (!exists) {
                create(candidate, null);
                all = allCategories();
            }
        }
    }

    private long ensureMain(String name) {
        for (JsonObject category : allCategories()) {
            boolean isMain = !category.has("parentId") || category.get("parentId").isJsonNull();
            if (isMain && category.get("name").getAsString().equalsIgnoreCase(name)) {
                return category.get("id").getAsLong();
            }
        }
        return create(name, null);
    }

    private long ensureSub(String name, String parentName) {
        long parentId = ensureMain(parentName);
        for (JsonObject category : allCategories()) {
            boolean sameParent = category.has("parentId")
                    && !category.get("parentId").isJsonNull()
                    && category.get("parentId").getAsLong() == parentId;
            if (sameParent && category.get("name").getAsString().equalsIgnoreCase(name)) {
                return category.get("id").getAsLong();
            }
        }
        return create(name, parentId);
    }

    private void removeCategoryIfExists(String name) {
        List<JsonObject> all = allCategories();
        List<JsonObject> matches = all.stream()
                .filter(c -> c.get("name").getAsString().equalsIgnoreCase(name))
                .toList();
        for (JsonObject match : matches) {
            long id = match.get("id").getAsLong();
            // Delete any sub-categories of this category first
            for (JsonObject child : all) {
                if (child.has("parentId") && !child.get("parentId").isJsonNull()
                        && child.get("parentId").getAsLong() == id) {
                    APIResponse deletedChild = api.delete(child.get("id").getAsLong());
                    Check.isTrue(deletedChild.ok(), "Could not delete sub-category: " + deletedChild.text());
                }
            }
            APIResponse deleted = api.delete(id);
            Check.isTrue(deleted.ok(), "Could not delete category " + name + ": " + deleted.text());
        }
    }

    private long create(String name, Long parentId) {
        APIResponse created = api.create(name, parentId);
        Check.areEqual(201, created.status(), "Setting up the category " + name + " (" + created.text() + ")");
        return body(created).getAsJsonObject("data").get("id").getAsLong();
    }

    @When("the admin sends {word} to {string}")
    public void send(String method, String path) {
        response = api.send(method, fillIds(path), null);
    }

    @When("the admin sends {word} to {string} with body")
    public void sendBody(String method, String path, String body) {
        response = api.send(method, fillIds(path), fillIds(body));
    }

    @Then("the category response status is {int}")
    public void status(int expected) {
        Check.areEqual(expected, response.status(), "Status code (body " + response.text() + ")");
    }

    @Then("the category response field {string} is {string}")
    public void field(String path, String expected) {
        JsonElement value = read(path);
        Check.areEqual(expected, value == null || value.isJsonNull() ? null : value.getAsString(), path);
    }

    @Then("the category response field {string} is null")
    public void fieldIsNull(String path) {
        JsonElement value = read(path);
        Check.isTrue(value != null && value.isJsonNull(), path + " should be null");
    }

    @Then("the category response field {string} is the id of {string}")
    public void fieldIsId(String path, String name) {
        Check.areEqual(idOf(name), read(path).getAsLong(), path);
    }

    @Then("the category response has no data field")
    public void noData() {
        Check.isTrue(!body(response).has("data"), "The response should have no data field");
    }

    @Then("the returned categories include {string}")
    public void includes(String name) {
        Check.isTrue(returnedNames().contains(name), "Not returned: " + name);
    }

    @Then("the returned categories exclude {string}")
    public void excludes(String name) {
        Check.isTrue(!returnedNames().contains(name), "Should not be returned: " + name);
    }

    @Then("the number of stored categories named {string} is {int}")
    public void storedCount(String name, int expected) {
        Check.areEqual(expected, stored(name).size(), "Categories named " + name);
    }

    @Then("the category {string} has no parent in the API")
    public void hasNoParent(String name) {
        Check.isTrue(stored(name).get(0).get("parentId").isJsonNull(), name + " should have no parent");
    }

    /** Used by UI steps to resolve a category's ID without scanning paginated tables. */
    public long idOf(String name) {
        List<JsonObject> matches = stored(name);
        Check.isTrue(!matches.isEmpty(), "Category not found in API: " + name);
        return matches.get(0).get("id").getAsLong();
    }

    /** Returns the category names on a given 1-based page (size 10, default ID ascending order). */
    public List<String> pageNames(int page) {
        APIResponse listed = api.list(page, 10);
        Check.areEqual(200, listed.status(), "Listing category page " + page);
        List<String> names = new ArrayList<>();
        body(listed).getAsJsonObject("data").getAsJsonArray("content")
                .forEach(e -> names.add(e.getAsJsonObject().get("name").getAsString()));
        return names;
    }

    /** Returns the total number of categories currently stored in the database. */
    public int totalCategoryCount() {
        APIResponse listed = api.list(1, 1);
        Check.areEqual(200, listed.status(), "Counting categories");
        return body(listed).getAsJsonObject("data").get("totalElements").getAsInt();
    }

    private List<JsonObject> allCategories() {
        List<JsonObject> all = new ArrayList<>();
        int page = 1;
        while (true) {
            APIResponse listed = api.list(page, 100);
            Check.areEqual(200, listed.status(), "Listing categories page " + page);
            JsonObject data = body(listed).getAsJsonObject("data");
            data.getAsJsonArray("content").forEach(e -> all.add(e.getAsJsonObject()));
            if (data.get("last").getAsBoolean()) {
                return all;
            }
            page++;
        }
    }

    private List<JsonObject> stored(String name) {
        return allCategories().stream()
                .filter(c -> c.get("name").getAsString().equalsIgnoreCase(name))
                .toList();
    }

    /** Replaces {Indoor} with the real id of Indoor. */
    private String fillIds(String text) {
        Matcher matcher = Pattern.compile("\\{([A-Za-z]+)}").matcher(text);
        return matcher.replaceAll(m -> String.valueOf(idOf(m.group(1))));
    }

    private static JsonObject body(APIResponse from) {
        return JsonParser.parseString(from.text()).getAsJsonObject();
    }

    private JsonElement read(String path) {
        JsonElement current = body(response);
        for (String part : path.split("\\.")) {
            if (current == null) {
                return null;
            }
            current = current.getAsJsonObject().get(part);
        }
        return current;
    }

    private List<String> returnedNames() {
        JsonElement data = body(response).get("data");
        JsonArray array = data.isJsonArray() ? data.getAsJsonArray() : data.getAsJsonObject().getAsJsonArray("content");
        List<String> names = new ArrayList<>();
        array.forEach(e -> names.add(e.getAsJsonObject().get("name").getAsString()));
        return names;
    }
}
