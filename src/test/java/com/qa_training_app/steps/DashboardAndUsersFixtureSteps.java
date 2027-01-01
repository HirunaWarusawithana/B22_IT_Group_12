package com.qa_training_app.steps;

import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.DashboardAndUsersFixture;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;

import java.util.Map;

/** Connects Cucumber scenarios to the shared M4 test data. */
public class DashboardAndUsersFixtureSteps {

    private final DashboardAndUsersFixture fixture;

    public DashboardAndUsersFixtureSteps(DashboardAndUsersFixture fixture) {
        this.fixture = fixture;
    }

    // Run cleanup before the shared hook closes the API connection.
    @After(value = "@M4", order = 20000)
    public void removeFixtureInventoryAndSales() {
        fixture.cleanUp();
    }

    @Given("M4 has a registered shopper")
    public void registerShopper() {
        fixture.registerShopper();
    }

    @Given("M4 has three Clients with different registration times and mixed statuses")
    public void seedClients() {
        fixture.seedClients();
    }

    @Given("M4 has eight more recently registered Clients")
    public void seedPaginationClients() {
        fixture.addPaginationClients();
    }

    @Given("M4 has the seeded inventory and two sales")
    public void seedInventory() {
        fixture.seedInventoryAndSales();
        Map<String, Long> stock = Map.of("Aloe Vera", 20L, "Jade Plant", 3L, "Boston Fern", 0L,
                "Basil", 5L, "Mint", 4L);
        for (Map.Entry<String, Long> plant : stock.entrySet()) {
            Check.areEqual(plant.getValue(), fixture.stock(plant.getKey()), "Current fixture stock for " + plant.getKey());
        }
    }

    @Given("M4 has a premium plant priced at 1250.00")
    public void seedPremiumPlant() {
        fixture.seedPremiumPlant();
    }

    @Given("the M4 shopper is inactive with earlier Aloe Vera and Mint purchases")
    public void seedInactiveClientPurchases() {
        fixture.seedPurchasesForInactiveClient();
    }
}
