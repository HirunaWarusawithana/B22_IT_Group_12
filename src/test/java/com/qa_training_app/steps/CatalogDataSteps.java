package com.qa_training_app.steps;

import com.qa_training_app.utils.TestCategories;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;

import java.util.Map;

/** Preconditions for the M5 tests. Each scenario sets up the plants and categories that it reads. */
public class CatalogDataSteps {

    private static final int MANY_PLANTS = 25; // more than two catalog pages of 12

    private final TestPlants plants;
    private final TestCategories categories;

    public CatalogDataSteps(TestPlants plants, TestCategories categories) {
        this.plants = plants;
        this.categories = categories;
    }

    @Given("these plants are in the catalog:")
    public void preparePlants(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            plants.prepare(row.get("plant"), row.get("price"), Integer.parseInt(row.get("quantity")));
        }
    }

    @Given("the catalog has at least 25 plants")
    public void prepareManyPlants() {
        for (int i = 1; i <= MANY_PLANTS; i++) {
            // A different price for each plant, so that sorting by price can be checked
            plants.prepare(String.format("M5 Filler %02d", i), i + ".00", 10);
        }
    }

    @Given("the empty main category {string} is in the catalog")
    public void prepareEmptyCategory(String name) {
        categories.prepareMain(name);
    }

    @Given("the category {string} is in the catalog with its sub-category {string}")
    public void prepareCategory(String main, String sub) {
        categories.prepareSub(main, sub);
    }
}
