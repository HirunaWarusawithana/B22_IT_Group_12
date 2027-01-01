package com.qa_training_app.steps;

import com.qa_training_app.utils.AppServer;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.M4Fixture;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;

import java.sql.SQLException;
import java.util.Map;

/** Connects Cucumber scenarios to the shared M4 test data. */
public class M4FixtureSteps {

    private final M4Fixture fixture;

    public M4FixtureSteps(M4Fixture fixture) {
        this.fixture = fixture;
    }

    @Before(value = "@M4 and not @M4-UI-01", order = 0)
    public void resetDedicatedSchema() throws SQLException {
        if (!AppServer.startedByTests()) {
            throw new IllegalStateException("M4 fixture tests need Maven to start the app on a free port.");
        }
        fixture.open();
    }

    @After(value = "@M4", order = 0)
    public void releaseSchema() throws SQLException {
        fixture.close();
    }

    @Given("M4 has three Clients with distinct registration dates and mixed statuses")
    public void seedClients() throws SQLException {
        fixture.seedClients();
    }

    @Given("M4 has eight more recently registered Clients")
    public void seedPaginationClients() throws SQLException {
        fixture.addPaginationClients();
    }

    @Given("M4 has the seeded inventory and two sales")
    public void seedInventory() throws SQLException {
        fixture.seedInventoryAndSales();
        Map<String, Long> stock = Map.of("Aloe Vera", 20L, "Jade Plant", 3L, "Boston Fern", 0L,
                "Basil", 5L, "Mint", 4L);
        for (Map.Entry<String, Long> plant : stock.entrySet()) {
            Check.areEqual(plant.getValue(), fixture.stock(plant.getKey()), "Current fixture stock for " + plant.getKey());
        }
    }

    @Given("M4 has a premium plant priced at 1250.00")
    public void seedPremiumPlant() throws SQLException {
        fixture.seedPremiumPlant();
    }

    @Given("the default M4 Client is inactive with earlier Aloe Vera and Mint purchases")
    public void seedInactiveClientPurchases() throws SQLException {
        fixture.seedPurchasesForInactiveClient();
    }
}
