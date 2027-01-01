package com.qa_training_app.steps.api;

import com.google.gson.JsonObject;
import com.qa_training_app.api.PublicPlantApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/** Step definitions for the public plant endpoints. */
public class PublicPlantApiSteps {

    private final TestContext context;

    public PublicPlantApiSteps(TestContext context) {
        this.context = context;
    }

    @When("I request the plant list with page {word} and size {word}")
    public void requestPlants(String page, String size) {
        context.response = new PublicPlantApi(context.request).getPlants(page, size);
    }

    @When("I search the public plants API for {string}")
    public void searchPlants(String text) {
        context.response = new PublicPlantApi(context.request).searchPlants(text);
    }

    @When("I request the plant list sorted by {string} in the direction {string}")
    public void requestSortedPlants(String sortBy, String sortDir) {
        context.response = new PublicPlantApi(context.request).getSortedPlants(sortBy, sortDir);
    }

    @When("I request the plant with the id {int}")
    public void requestPlantById(int id) {
        context.response = new PublicPlantApi(context.request).getPlant(String.valueOf(id));
    }

    @When("I request the plant named {string}")
    public void requestPlantByName(String name) {
        PublicPlantApi plants = new PublicPlantApi(context.request);
        String id = plants.findPlantId(name);
        Check.isTrue(id != null, "This plant must exist before the test: " + name);

        context.response = plants.getPlant(id);
        Check.areEqual(id, Json.text(plant(), "id"), "Plant id");
    }

    @Then("the plants returned include {string}")
    public void checkPlantsIncluded(String names) {
        List<String> returned = plantNames();
        for (String name : names.split(",")) {
            Check.isTrue(returned.contains(name.strip()), name.strip() + " was not returned. Returned: " + returned);
        }
    }

    @Then("every returned plant has {string} in its name")
    public void checkEveryName(String text) {
        for (String name : plantNames()) {
            Check.isTrue(name.toLowerCase().contains(text.toLowerCase()), name + " does not contain " + text);
        }
    }

    @Then("at least {int} plants are returned, with prices from highest to lowest")
    public void checkPricesDescending(int minimum) {
        List<BigDecimal> actual = plants().stream().map(plant -> plant.get("price").getAsBigDecimal()).toList();
        Check.isTrue(actual.size() >= minimum, "Only " + actual.size() + " plants were returned");

        List<BigDecimal> expected = actual.stream().sorted(Comparator.reverseOrder()).toList();
        Check.areEqual(expected, actual, "Order of the prices");
    }

    @Then("the plant has the fields {string}")
    public void checkFields(String fields) {
        for (String field : fields.split(",")) {
            Check.isTrue(plant().has(field.strip()), "The plant has no field called " + field.strip());
        }
    }

    @Then("the category path is the parent category, then {string}, then the sub-category")
    public void checkCategoryPath(String separator) {
        String expected = Json.text(plant(), "parentCategoryName") + separator + Json.text(plant(), "categoryName");
        Check.areEqual(expected, Json.text(plant(), "categoryPath"), "Category path");
    }

    @Then("the stock status is {string}")
    public void checkStockStatus(String expected) {
        Check.areEqual(expected, Json.text(plant(), "stockStatus"), "Stock status");
    }

    @Then("the plant cannot be bought")
    public void checkCannotBuy() {
        Check.areEqual("false", Json.text(plant(), "canBuy"), "Value of canBuy");
    }

    private List<JsonObject> plants() {
        return Json.findPlants(Json.bodyOf(context.response));
    }

    private List<String> plantNames() {
        return plants().stream().map(plant -> Json.text(plant, "name")).toList();
    }

    private JsonObject plant() {
        JsonObject body = Json.bodyOf(context.response);
        Check.isTrue(Json.hasData(body), "The response has no plant: " + context.response.text());
        return body.getAsJsonObject("data");
    }
}
