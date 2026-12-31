package com.qa_training_app.steps.ui;

import com.qa_training_app.config.SalesConfig;
import com.qa_training_app.pages.AdminLoginPage;
import com.qa_training_app.utils.SalesContext;
import io.cucumber.java.en.Given;

/** Steps that every Admin App test needs. */
public class AdminAppSteps {

    private final AdminLoginPage loginPage;

    public AdminAppSteps(SalesContext context) {
        loginPage = new AdminLoginPage(context.page());
    }

    @Given("the Admin is logged in to the Admin App")
    public void logIn() {
        loginPage.open();
        loginPage.logIn(SalesConfig.adminUsername(), SalesConfig.adminPassword());
    }
}
