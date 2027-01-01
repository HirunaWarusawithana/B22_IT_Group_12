package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.qa_training_app.api.PlantsApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.List;

/** Steps for the list of plants in stock. */
public class PlantsApiSteps {

    private final SalesContext context;
    private final PlantsApi plantsApi;

    public PlantsApiSteps(SalesContext context) {
        this.context = context;
        this.plantsApi = new PlantsApi(context.adminRequest());
    }

    @When("the Admin asks for the plants in stock")
    public void askForPlantsInStock() {
        context.setResponse(plantsApi.plantsInStock());
    }

    /** The database can hold more plants than the test needs, so we look only at the expected ones. */
    @Then("the in-stock list shows these plants in this order:")
    public void checkPlantsInOrder(List<String> expected) {
        List<String> shown = new ArrayList<>(labels());
        shown.retainAll(expected);
        Check.areEqual(expected, shown, "Plants in stock");
    }

    @Then("the in-stock list does not show {string}")
    public void checkPlantNotShown(String plant) {
        for (JsonElement one : plants()) {
            String name = one.getAsJsonObject().get("name").getAsString();
            Check.isTrue(!name.equalsIgnoreCase(plant), "The list shows " + plant);
        }
    }

    @Then("every plant in the in-stock list has stock above 0")
    public void checkEveryPlantHasStock() {
        for (JsonElement plant : plants()) {
            JsonObject one = plant.getAsJsonObject();
            Check.isTrue(one.get("quantity").getAsInt() > 0, one.get("name").getAsString() + " is listed without stock");
        }
    }

    private List<String> labels() {
        List<String> labels = new ArrayList<>();
        for (JsonElement plant : plants()) {
            labels.add(plant.getAsJsonObject().get("label").getAsString());
        }
        return labels;
    }

    private JsonArray plants() {
        return Json.body(context.response()).getAsJsonArray("data");
    }
}
