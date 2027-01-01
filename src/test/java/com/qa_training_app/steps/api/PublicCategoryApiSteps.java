package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.qa_training_app.api.PublicCategoryApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Step definitions for the public category endpoints. */
public class PublicCategoryApiSteps {

    private final TestContext context;

    public PublicCategoryApiSteps(TestContext context) {
        this.context = context;
    }

    @When("I request the categories without a token")
    public void requestCategories() {
        context.response = new PublicCategoryApi(context.request).getCategories();
    }

    @When("I request the categories with the invalid token {string}")
    public void requestCategoriesWithToken(String token) {
        context.response = new PublicCategoryApi(context.request).getCategoriesWithToken(token);
    }

    @Then("every main category has an id, a name and a list of sub-categories")
    public void checkCategories() {
        int subCategories = 0;
        for (JsonElement item : categories()) {
            JsonObject category = item.getAsJsonObject();
            checkIdAndName(category);
            Check.isTrue(category.has("subCategories") && category.get("subCategories").isJsonArray(),
                    "No list of sub-categories in " + category);
            for (JsonElement subCategory : category.getAsJsonArray("subCategories")) {
                checkIdAndName(subCategory.getAsJsonObject());
                subCategories++;
            }
        }
        Check.isTrue(subCategories > 0, "At least one main category must have a sub-category");
    }

    private void checkIdAndName(JsonObject category) {
        Check.isTrue(Json.text(category, "id") != null, "No id in " + category);
        Check.isTrue(Json.text(category, "name") != null, "No name in " + category);
    }

    private JsonArray categories() {
        JsonObject body = Json.bodyOf(context.response);
        Check.isTrue(body.has("data") && body.get("data").isJsonArray(),
                "The response has no category list: " + context.response.text());
        return body.getAsJsonArray("data");
    }
}
