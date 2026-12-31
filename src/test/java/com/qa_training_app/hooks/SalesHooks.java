package com.qa_training_app.hooks;

import com.qa_training_app.utils.SalesContext;
import com.qa_training_app.utils.ShopData;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/**
 * Removes the sales an M3 scenario made. It runs only for the tag @M3, so it never touches the data
 * of another module's tests.
 */
public class SalesHooks {

    // The shared Hooks use the default order, 10000. With a higher order, this Before hook runs
    // after them (Playwright is open) and this After hook runs before them (Playwright is still open).
    private static final int ORDER = 20000;

    private final SalesContext context;
    private final ShopData shop;

    public SalesHooks(SalesContext context, ShopData shop) {
        this.context = context;
        this.shop = shop;
    }

    @Before(value = "@M3", order = ORDER)
    public void rememberSales(Scenario scenario) {
        context.start(scenario);
        shop.rememberSales();
    }

    @After(value = "@M3", order = ORDER)
    public void removeSalesOfThisScenario() {
        shop.deleteSalesOfThisTest();
    }
}
