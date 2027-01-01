package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.qa_training_app.api.M1Api;
import com.qa_training_app.config.M1Config;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import com.microsoft.playwright.APIResponse;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The Java code behind api/categories.feature. */
public class CategoryApiSteps {

    private final TestContext context;
    private APIResponse response;
    private M1Api api;

    public CategoryApiSteps(TestContext context) {
        this.context = context;
    }

    @Given("the M1 admin is logged in through the API")
    public void logIn() {
        // UI scenarios already have Playwright from the shared hook, and API scenarios do too
        api = M1Api.logIn(context.playwright);
    }

    @Given("a main category named {string} is set up")
    public void setUpMain(String name) {
        create(name, null);
    }

    @Given("a sub-category named {string} is set up under {string}")
    public void setUpSub(String name, String parent) {
        create(name, stored(parent).get(0).get("id").getAsLong());
    }

    private void create(String name, Long parentId) {
        APIResponse created = api.create(name, parentId);
        Check.areEqual(201, created.status(), "Setting up the category " + name);
    }

    @Given("all sales, plants and categories are deleted")
    public void clearData() {
        Check.isTrue(Boolean.parseBoolean(M1Config.get("allow.data.reset")),
                "This scenario deletes data. Use a test database and run with -Dallow.data.reset=true");
        deleteAll("sales");
        deleteAll("plants");
        deleteAll("categories");
    }

    private void deleteAll(String resource) {
        while (true) {
            List<JsonObject> items = new ArrayList<>();
            APIResponse listed = api.list(resource);
            Check.areEqual(200, listed.status(), "Listing " + resource);
            body(listed).getAsJsonObject("data").getAsJsonArray("content")
                    .forEach(e -> items.add(e.getAsJsonObject()));
            if (items.isEmpty()) {
                return;
            }
            // A category with sub-categories cannot be deleted, so sub-categories go first
            items.sort(Comparator.comparing(i -> !i.has("parentId") || i.get("parentId").isJsonNull()));
            for (JsonObject item : items) {
                APIResponse deleted = api.delete(resource, item.get("id").getAsLong());
                Check.isTrue(deleted.ok(), "Could not delete from " + resource + ": " + deleted.text());
            }
        }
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
        Check.areEqual(stored(name).get(0).get("id").getAsLong(), read(path).getAsLong(), path);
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

    private List<JsonObject> stored(String name) {
        List<JsonObject> found = new ArrayList<>();
        body(api.list("categories")).getAsJsonObject("data").getAsJsonArray("content").forEach(e -> {
            if (e.getAsJsonObject().get("name").getAsString().equalsIgnoreCase(name)) {
                found.add(e.getAsJsonObject());
            }
        });
        return found;
    }

    /** Replaces {Indoor} with the real id of Indoor. */
    private String fillIds(String text) {
        Matcher matcher = Pattern.compile("\\{([A-Za-z]+)}").matcher(text);
        return matcher.replaceAll(m -> stored(m.group(1)).get(0).get("id").getAsString());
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
