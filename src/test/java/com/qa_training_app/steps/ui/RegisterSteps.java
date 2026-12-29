package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.LoginPage;
import com.qa_training_app.pages.RegisterPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** The Java code behind register.feature. */
public class RegisterSteps {

    private final TestContext context;
    private RegisterPage registerPage;
    private LoginPage loginPage;

    public RegisterSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the register page")
    public void openRegisterPage() {
        registerPage = new RegisterPage(context.page);
        registerPage.open();
    }

    @Then("all registration fields are shown and both passwords are masked")
    public void checkFields() {
        Check.isTrue(registerPage.showsAllFields(), "A registration field is missing");
        Check.isTrue(registerPage.masksBothPasswords(), "A password field does not hide its text");
    }

    @When("I register as {string} with a new username and password {string}")
    public void register(String fullName, String password) {
        String username = "john_" + System.currentTimeMillis(); // different on every run
        registerPage.register(fullName, username + "@example.com", username, password, password);
        loginPage = new LoginPage(context.page);
    }

    @Then("I am sent to {string}")
    public void checkPath(String expected) {
        Check.areEqual(expected, loginPage.getCurrentPath(), "Page address");
    }

    @Then("I see the message {string}")
    public void checkMessage(String expected) {
        Check.isTrue(loginPage.showsMessage(expected), "Message not shown: " + expected);
    }

    @Then("the header still shows {string} and {string}")
    public void checkHeader(String first, String second) {
        Check.isTrue(loginPage.headerShows(first), "Not in the header: " + first);
        Check.isTrue(loginPage.headerShows(second), "Not in the header: " + second);
    }
}
