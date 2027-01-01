package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.AdminTopBar;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.java.en.Then;

/** Steps for the top bar of the Admin App. */
public class AdminTopBarSteps {

    private final SalesContext context;
    private final AdminTopBar topBar;

    public AdminTopBarSteps(SalesContext context) {
        this.context = context;
        topBar = new AdminTopBar(context.page());
    }

    @Then("the top bar shows the application name {string}")
    public void checkApplicationName(String expected) {
        String shown = topBar.applicationName();
        context.log("The top bar shows: " + shown);
        Check.areEqual(expected, shown, "Application name in the top bar");
    }
}
